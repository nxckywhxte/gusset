import org.openjfx.gradle.JavaFXOptions

plugins {
    application
    id("io.gusset.jvm-conventions")
    id("io.gusset.quality-conventions")
    alias(libs.plugins.javafx)
}

base {
    archivesName = "gusset-demo"
}

configure<JavaFXOptions> {
    version = libs.versions.javafx.get()
    modules = listOf("javafx.controls")
}

application {
    mainModule = "io.gusset.demo"
    mainClass = "io.gusset.demo.GussetApp"
}

dependencies {
    implementation(project(":core"))
    implementation(project(":mvc"))
    implementation(project(":mvvm"))
    implementation(project(":fx"))
}
