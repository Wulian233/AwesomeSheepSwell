plugins {
    id("dev.kikugie.loom-back-compat")
    id("architectury-plugin")
}

architectury.common(
    listOfNotNull(
        if (stonecutter.node.sibling("fabric") != null) "fabric" else null,
        if (stonecutter.node.sibling("forge") != null) "forge" else null,
        if (stonecutter.node.sibling("neoforge") != null) "neoforge" else null
    )
)

val minecraft: String = stonecutter.current.version
val requiredJava = when {
    stonecutter.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    stonecutter.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    else -> JavaVersion.VERSION_17
}

// Stonecutter nodes share their Minecraft version as project name; give each branch distinct coordinates.
group = "${mod.group}.common"
version = "${mod.version}+mc$minecraft"
base.archivesName.set("${mod.id}-common")

loom {
    decompilers {
        get("vineflower").apply { // Adds names to lambdas - useful for mixins
            options.put("mark-corresponding-synthetics", "1")
        }
    }
}

repositories {
    maven("https://jitpack.io")
    maven("https://maven.shedaniel.me/")
    maven("https://maven.terraformersmc.com/releases/")
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraft")
    loomx.applyMojangMappings()
    modImplementation("me.shedaniel.cloth:cloth-config:${mod.dep("cloth_config")}")
    modImplementation("net.fabricmc:fabric-loader:${mod.dep("fabric_loader")}")
}

java {
    withSourcesJar()

    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava
}

expandModMetadata(
    listOf("awesomesheepswell.mixins.json"),
    "javaCompatibility" to "JAVA_${requiredJava.majorVersion}",
    "entityRenderersMixin" to when {
        stonecutter.current.parsed >= "26.4" -> ", \"client.SheepRendererMixin\", \"client.SheepRenderStateMixin\""
        stonecutter.current.parsed >= "1.21.11" -> ", \"client.EntityRenderersMixin\""
        else -> ""
    }
)

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

val usesLootCondition = stonecutter.current.parsed >= "26.3"
val advancementTemplate = if (usesLootCondition) "26.3-plus" else "through-26.1.x"
// Minecraft 1.21 renamed the datapack directory in snapshot 24w21a.
val advancementDirectory = if (stonecutter.current.parsed >= "1.21") "advancement" else "advancements"
val shearSheepDirectory = "data/minecraft/$advancementDirectory/husbandry"
val shearSheepFile = "shear_sheep.json"
val minecraft262Overlay = "overlay_26_2"
val advancementTemplates = rootProject.file("common/src/main/advancements")

tasks.processResources {
    inputs.property("shearSheepMinecraftVersion", minecraft)
    from(advancementTemplates.resolve("$advancementTemplate/$shearSheepFile")) {
        into(shearSheepDirectory)
        if (!usesLootCondition) {
            val usesItemStackId = stonecutter.current.parsed >= "1.20.6"
            filter { line: String ->
                val updated = line.replace("\"item\": \"minecraft:shears\"", "\"items\": [\"minecraft:shears\"]")
                if (usesItemStackId) updated.replace("\"item\": \"minecraft:white_wool\"", "\"id\": \"minecraft:white_wool\"")
                else updated
            }
        }
    }
    if (usesLootCondition) {
        from(advancementTemplates.resolve("pack.mcmeta")) {
            if (stonecutter.current.parsed >= "26.4") {
                filter { line: String -> line.replace("\"max_format\": [121, 0]", "\"max_format\": [129, 0]") }
            }
        }
        from(advancementTemplates.resolve("26.2-overlay/$shearSheepFile")) {
            into("$minecraft262Overlay/$shearSheepDirectory")
        }
    }
}

tasks.named<Jar>("sourcesJar") {
    from(tasks.processResources) {
        include("$shearSheepDirectory/$shearSheepFile")
        if (usesLootCondition) {
            include("pack.mcmeta", "$minecraft262Overlay/$shearSheepDirectory/$shearSheepFile")
        }
    }
}
