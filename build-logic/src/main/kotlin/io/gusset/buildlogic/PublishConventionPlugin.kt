package io.gusset.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.create

/**
 * Maven publication of the `java` component (jar + sources + javadoc)
 * with a fully populated POM.
 */
class PublishConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("maven-publish")

            configure<PublishingExtension> {
                publications {
                    create<MavenPublication>("maven") {
                        from(components.getByName("java"))

                        pom {
                            name.set(project.name)
                            description.set("Gusset — strict MVC / MVVM framework for Java 21 with a JavaFX bridge")
                            url.set("https://github.com/nxckywhxte/gusset")
                            licenses {
                                license {
                                    name.set("Apache-2.0")
                                    url.set("https://www.apache.org/licenses/LICENSE-2.0")
                                }
                            }
                            developers {
                                developer {
                                    id.set("nxckywhxte")
                                    name.set("Nikita Belonogov")
                                    email.set("crcku.mark00@gmail.com")
                                }
                            }
                            scm {
                                connection.set("scm:git:git://github.com/nxckywhxte/gusset.git")
                                developerConnection.set("scm:git:ssh://github.com/nxckywhxte/gusset.git")
                                url.set("https://github.com/nxckywhxte/gusset")
                            }
                        }
                    }
                }
            }
        }
    }
}
