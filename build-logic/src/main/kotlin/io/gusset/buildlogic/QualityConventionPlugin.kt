package io.gusset.buildlogic

import com.diffplug.gradle.spotless.SpotlessExtension
import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.errorprone
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.quality.CheckstyleExtension
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.withType
import org.gradle.testing.jacoco.tasks.JacocoCoverageVerification
import org.gradle.testing.jacoco.tasks.JacocoReport
import java.math.BigDecimal
import org.gradle.kotlin.dsl.dependencies


/**
 * Spotless (google-java-format), Checkstyle, ErrorProne + NullAway for
 * production code, JaCoCo coverage verification.
 */
class QualityConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.diffplug.spotless")
            pluginManager.apply("checkstyle")
            pluginManager.apply("net.ltgt.errorprone")
            pluginManager.apply("jacoco")

            configure<SpotlessExtension> {
                java {
                    googleJavaFormat(catalog().findVersion("gjf").get().displayName)
                    removeUnusedImports()
                    trimTrailingWhitespace()
                    endWithNewline()
                }
            }

            configure<CheckstyleExtension> {
                toolVersion = catalog().findVersion("checkstyle").get().displayName
                configFile = rootProject.file("config/checkstyle/checkstyle.xml")
            }

            val libs = catalog()
            dependencies {
                add("errorprone", libs.findLibrary("errorprone-core").get())
                add("errorprone", libs.findLibrary("nullaway").get())
            }

            tasks.withType<JavaCompile>().configureEach {
                options.errorprone {
                    disableWarningsInGeneratedCode.set(true)
                    excludedPaths.set(".*/build/generated/.*")
                    check("NullAway", CheckSeverity.OFF)
                }
            }

            tasks.named<JavaCompile>("compileJava") {
                options.errorprone {
                    check("NullAway", CheckSeverity.ERROR)
                    errorproneArgs.add("-XepOpt:NullAway:AnnotatedPackages=io.gusset")
                    errorproneArgs.add("-XepOpt:NullAway:JSpecifyMode=true")
                }
            }

            tasks.named("check") {
                dependsOn(tasks.named("jacocoTestCoverageVerification"))
            }
            tasks.named<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
                violationRules {
                    rule {
                        limit {
                            counter = "LINE"
                            value = "COVEREDRATIO"
                            minimum = BigDecimal("0.80")
                        }
                    }
                    rule {
                        limit {
                            counter = "BRANCH"
                            value = "COVEREDRATIO"
                            minimum = BigDecimal("0.70")
                        }
                    }
                }
            }
            tasks.named<JacocoReport>("jacocoTestReport") {
                dependsOn(tasks.named("test"))
            }
        }
    }
}
