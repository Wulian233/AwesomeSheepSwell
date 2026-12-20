import org.gradle.api.Project
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.Sync
import org.gradle.api.tasks.bundling.Jar
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register
import org.gradle.language.jvm.tasks.ProcessResources

val Project.mod: ModData get() = ModData(this)
fun Project.prop(key: String): String? = findProperty(key)?.toString()
fun String.upperCaseFirst() = replaceFirstChar { if (it.isLowerCase()) it.uppercaseChar() else it }

fun Project.expandModMetadata(files: List<String>, vararg properties: Pair<String, Any>) {
    val templates = requireNotNull(parent).layout.projectDirectory.dir("src/main/resources")
    val tokens = properties.toMap()
    extensions.getByType<SourceSetContainer>().named("main") {
        resources.exclude(files)
    }
    // Keep template filtering outside processResources so IDEA can import its copy rules.
    val expandedMetadata = tasks.register<Sync>("expandModMetadata") {
        from(templates) {
            include(files)
            expand(tokens)
        }
        into(layout.buildDirectory.dir("generated/modMetadata"))
        filteringCharset = "UTF-8"
        inputs.properties(tokens)
    }
    tasks.named<ProcessResources>("processResources") {
        from(expandedMetadata)
    }
    tasks.named<Jar>("sourcesJar") {
        from(templates) { include(files) }
    }
}

@JvmInline
value class ModData(private val project: Project) {
    val id: String get() = requireProp("mod.id")
    val name: String get() = requireProp("mod.name")
    val version: String get() = requireProp("mod.version")
    val group: String get() = requireProp("mod.group")

    fun requireProp(key: String) = requireNotNull(project.prop(key)) { "Missing '$key'" }
    fun dep(key: String) = requireProp("deps.$key")
    fun publish(key: String) = requireProp("publish.$key")
}
