plugins {
    id("io.gusset.jvm-conventions")
    id("io.gusset.quality-conventions")
    id("io.gusset.publish-conventions")
}

base {
    archivesName = "gusset-fx"
}

val fxClassifier: String = run {
    val os = System.getProperty("os.name").lowercase()
    when {
        os.contains("win") -> "win"
        os.contains("mac") || os.contains("darwin") -> "mac"
        else -> "linux"
    }
}

dependencies {
    api(project(":core"))
    api(libs.javafx.base)
    runtimeOnly(variantOf(libs.javafx.graphics) { classifier(fxClassifier) })
}
