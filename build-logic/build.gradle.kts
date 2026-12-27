plugins {
    `kotlin-dsl`
}

group = "io.gusset.buildlogic"

dependencies {
    implementation(libs.spotless.gradlePlugin)
    implementation(libs.errorprone.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("jvmConventions") {
            id = "io.gusset.jvm-conventions"
            implementationClass = "io.gusset.buildlogic.JvmConventionPlugin"
        }
        register("qualityConventions") {
            id = "io.gusset.quality-conventions"
            implementationClass = "io.gusset.buildlogic.QualityConventionPlugin"
        }
        register("publishConventions") {
            id = "io.gusset.publish-conventions"
            implementationClass = "io.gusset.buildlogic.PublishConventionPlugin"
        }
    }
}
