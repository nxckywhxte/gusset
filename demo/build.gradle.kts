plugins {
    application
    id("io.gusset.jvm-conventions")
    id("io.gusset.quality-conventions")
    id("io.gusset.javafx-conventions")
}

base {
    archivesName = "gusset-demo"
}

dependencies {
    implementation(project(":core"))
    implementation(project(":mvc"))
    implementation(project(":mvvm"))
    implementation(project(":fx"))
}

gussetJavaFx {
    modules.set(listOf("javafx.controls"))
}

application {
    mainModule = "io.gusset.demo"
    mainClass = "io.gusset.demo.GussetApp"
}
