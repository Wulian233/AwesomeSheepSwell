plugins {
    id("dev.kikugie.loom-back-compat")
    id("architectury-plugin")
    id("com.gradleup.shadow")
    id("com.hypherionmc.modutils.modpublisher")
}

val loader = prop("loom.platform")!!
val minecraft: String = stonecutter.current.version
val usesSharedPackMetadata = stonecutter.current.parsed >= "26.3"
val common: Project = requireNotNull(stonecutter.node.sibling("common")?.project) {
    "No common project for $project"
}

// Stonecutter nodes share their Minecraft version as project name; give each branch distinct coordinates.
group = "${mod.group}.neoforge"
version = "${mod.version}+mc$minecraft"
base.archivesName.set("${mod.id}-$loader")

architectury {
    if (loomx.isUnobfuscated) compileOnly()
    platformSetupLoomIde()
    neoForge()
}

val commonBundle = configurations.create("commonBundle") {
    isCanBeConsumed = false
    isCanBeResolved = true
}

val shadowBundle = configurations.create("shadowBundle") {
    isCanBeConsumed = false
    isCanBeResolved = true
}

configurations {
    compileClasspath.get().extendsFrom(commonBundle)
    runtimeClasspath.get().extendsFrom(commonBundle)
    findByName("developmentNeoForge")?.extendsFrom(commonBundle)
}

loom {
    if (loomx.isUnobfuscated) {
        mods {
            named("main") {
                sourceSet("main", common.path)
            }
        }
    }

    decompilers {
        get("vineflower").apply { // Adds names to lambdas - useful for mixins
            options.put("mark-corresponding-synthetics", "1")
        }
    }

    runConfigs.all {
        generateRunConfig.set(true)
        runDirectory.set(file("../../../run"))
        jvmArguments.add("-Dmixin.debug.export=true")
        if (stonecutter.current.parsed >= "26.3") {
            // Match Mojang's launch arguments: ShaderC native calls need more stack headroom.
            jvmArguments.add("-XX:StackShadowPages=32")
        }
    }
}

repositories {
    maven("https://maven.neoforged.net/releases/")
    maven("https://jitpack.io")
    maven("https://maven.shedaniel.me/")
    maven("https://maven.terraformersmc.com/releases/")
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraft")
    loomx.applyMojangMappings()
    modImplementation("me.shedaniel.cloth:cloth-config-neoforge:${common.mod.dep("cloth_config")}")
    "neoForge"("net.neoforged:neoforge:${common.mod.dep("neoforge_loader")}")

    commonBundle(project(common.path, "namedElements")) { isTransitive = false }
    shadowBundle(project(common.path, "transformProductionNeoForge")) { isTransitive = false }
}

java {
    withSourcesJar()

    val requiredJava = when {
        stonecutter.current.parsed >= "26.1" -> JavaVersion.VERSION_25
        stonecutter.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
        else -> JavaVersion.VERSION_17
    }

    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava
}

tasks.shadowJar {
    configurations = listOf(shadowBundle)
    archiveClassifier = if (loomx.isUnobfuscated) null else "dev-shadow"
    exclude("fabric.mod.json", "architectury.common.json")
}

if (!loomx.isUnobfuscated) {
    loomx.modJar.configure {
        setProperty("inputFile", tasks.shadowJar.get().archiveFile)
        archiveClassifier = null
        dependsOn(tasks.shadowJar)
    }
}

val outputJar = if (loomx.isUnobfuscated) tasks.shadowJar else loomx.modJar
val outputSourcesJar = loomx.modSourcesJar

expandModMetadata(
    listOf("META-INF/neoforge.mods.toml", "META-INF/mods.toml") +
        if (usesSharedPackMetadata) emptyList() else listOf("pack.mcmeta"),
    "id" to mod.id,
    "name" to mod.name,
    "version" to project.version.toString(),
    "minecraft" to common.mod.requireProp("mod.mc_dep_forgelike"),
    "packFormatMetadata" to when {
        stonecutter.current.parsed >= "26.1" -> "\"min_format\": [84, 0], \"max_format\": [84, 0]"
        stonecutter.current.parsed >= "1.21.11" -> "\"min_format\": [75, 0], \"max_format\": [75, 0]"
        stonecutter.current.parsed >= "1.21.1" -> "\"pack_format\": 34"
        stonecutter.current.parsed >= "1.20.6" -> "\"pack_format\": 32"
        stonecutter.current.parsed >= "1.20.4" -> "\"pack_format\": 22"
        else -> "\"pack_format\": 15"
    }
)

tasks.register<Copy>("buildAndCollect") {
    from(outputJar.get().archiveFile, outputSourcesJar.get().archiveFile)
    into(rootProject.layout.buildDirectory.file("libs/${mod.version}/$loader"))
    dependsOn(tasks.build)
}

publisher {
    apiKeys {
        modrinth(System.getenv("MODRINTH_TOKEN"))
        curseforge(System.getenv("CURSEFORGE_TOKEN"))
    }

    curseID = common.mod.publish("curseforge")
    modrinthID = common.mod.publish("modrinth")
    versionType = common.mod.publish("version_type")
    changelog = rootProject.file("CHANGELOG.md").readText(Charsets.UTF_8)
    projectVersion = "$loader-${project.version}"
    displayName = "[${loader.upperCaseFirst()}]${project.version}"
    gameVersions = common.mod.requireProp("mod.mc_targets").split(',').map { it.trim() }
    loaders = listOf(loader)
    curseEnvironment = common.mod.publish("mod_side")
    artifact = outputJar.get()
    addAdditionalFile(outputSourcesJar.get())
}

if (usesSharedPackMetadata) {
    sourceSets.main { resources.exclude("pack.mcmeta") }
}

tasks.processResources {
    if (stonecutter.current.parsed >= "1.20.6") exclude("META-INF/mods.toml")
    else exclude("META-INF/neoforge.mods.toml")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.named<Jar>("sourcesJar") {
    val commonSources = common.tasks.named<Jar>("sourcesJar")
    dependsOn(commonSources)
    from(commonSources.flatMap { it.archiveFile }.map { zipTree(it) })
}
