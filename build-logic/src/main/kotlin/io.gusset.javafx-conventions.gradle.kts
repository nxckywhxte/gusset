import io.gusset.javafx.GussetJavaFxExtension
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

val gussetJavaFx = extensions.create<GussetJavaFxExtension>("gussetJavaFx")

gussetJavaFx.modules.convention(emptyList())
gussetJavaFx.exported.convention(false)

afterEvaluate {
    val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
    val fxVersion = libs.findVersion("javafx")
        .orElseThrow { IllegalStateException("Version 'javafx' is missing in the version catalog") }
        .requiredVersion

    val os = System.getProperty("os.name").lowercase()
    val arch = System.getProperty("os.arch").lowercase()
    val classifier = when {
        os.contains("win") -> "win"
        os.contains("mac") && arch.contains("aarch64") -> "mac-aarch64"
        os.contains("mac") -> "mac"
        else -> "linux"
    }

    // JavaFX publishes each module twice: a platform jar and an unclassified stub.
    // Both carry module-info, so transitive resolution puts duplicates on the
    // module path. We close the module graph ourselves and pull every artifact
    // explicitly, non-transitively.
    val graph = mapOf(
        "javafx.base" to listOf("javafx.base"),
        "javafx.graphics" to listOf("javafx.graphics", "javafx.base"),
        "javafx.controls" to listOf("javafx.controls", "javafx.graphics", "javafx.base"),
        "javafx.fxml" to listOf("javafx.fxml", "javafx.graphics", "javafx.base"),
        "javafx.media" to listOf("javafx.media", "javafx.graphics", "javafx.base"),
        "javafx.swing" to listOf("javafx.swing", "javafx.graphics", "javafx.base"),
        "javafx.web" to listOf("javafx.web", "javafx.controls", "javafx.graphics", "javafx.base", "javafx.media"),
    )

    val configurationName = if (gussetJavaFx.exported.get()) "api" else "implementation"
    val artifacts = LinkedHashSet<String>()
    gussetJavaFx.modules.get().forEach { module ->
        val closed = graph[module]
            ?: error("Unknown JavaFX module '$module' — extend the graph in the javafx-conventions plugin")
        artifacts += closed
    }

    artifacts.forEach { module ->
        // module name "javafx.base" -> Maven artifactId "javafx-base"
        val artifactId = module.replace('.', '-')
        dependencies.add(configurationName, "org.openjfx:$artifactId:$fxVersion:$classifier") {
            isTransitive = false
        }
    }

}
