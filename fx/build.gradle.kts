plugins {
    id("io.gusset.jvm-conventions")
    id("io.gusset.quality-conventions")
    id("io.gusset.publish-conventions")
    id("io.gusset.javafx-conventions")
}

base {
    archivesName = "gusset-fx"
}

dependencies {
    api(project(":core"))
}

gussetJavaFx {
    modules.set(listOf("javafx.base"))
    exported.set(true) // javafx types leak into public signatures
}
