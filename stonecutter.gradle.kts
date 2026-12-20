plugins {
    id("dev.kikugie.stonecutter")
    id("dev.kikugie.loom-back-compat") apply false
    id("architectury-plugin") version "3.5.170" apply false
    id("com.gradleup.shadow") version "9.+" apply false
    id("com.hypherionmc.modutils.modpublisher") version "2.+" apply false
}

stonecutter active file("versions/currentVersion")

// Runs currentVersion versions for each loader
for (it in stonecutter.tree.nodes) {
    if (it.metadata != stonecutter.active || it.branch.id.isEmpty()) continue
    val types = listOf("Client", "Server")
    val loader = it.branch.id.upperCaseFirst()
    for (type in types) tasks.register("runActive$type$loader") {
        group = "project"
        dependsOn("${it.hierarchy}run$type")
    }
}
