plugins {
    id("io.gusset.jvm-conventions")
    id("io.gusset.quality-conventions")
    id("io.gusset.publish-conventions")
}

base {
    archivesName = "gusset-mvc"
}

dependencies {
    api(project(":core"))
}
