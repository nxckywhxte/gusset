plugins {
    id("io.gusset.jvm-conventions")
    id("io.gusset.quality-conventions")
    id("io.gusset.publish-conventions")
}

base {
    archivesName = "gusset-fx"
}

dependencies {
    api(project(":core"))
    // fx exposes JavaFX types in its public API (Property, ButtonBase,
    // Labeled, Node) — therefore api, not implementation.
    api(libs.javafx.controls)
}
