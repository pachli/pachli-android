/*
 * Copyright 2023 Pachli Association
 *
 * This file is a part of Pachli.
 *
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 3 of the
 * License, or (at your option) any later version.
 *
 * Pachli is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even
 * the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General
 * Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with Pachli; if not,
 * see <http://www.gnu.org/licenses>.
 */

import app.pachli.libs
import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import com.android.build.gradle.tasks.LegacyReportingTestSuiteTestTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.invoke
import org.gradle.kotlin.dsl.withType

class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("org.jetbrains.kotlin.plugin.compose")
            }

            // Add general dependencies for Compose.
            //
            // `androidTest` dependencies are different for the app and
            // libraries.
            dependencies {
                val composeBom = platform(libs.findLibrary("androidx.compose.bom").get())
                add("implementation", composeBom)
                add("androidTestImplementation", composeBom)
                add("testImplementation", composeBom)

                // UI previews (@Preview, etc), https://developer.android.com/develop/ui/compose/tooling/previews
                add("debugImplementation", libs.findLibrary("androidx.compose.ui.tooling").get())
                add("implementation", libs.findLibrary("androidx.compose.ui.tooling.preview").get())

                // Dependencies for testing: https://developer.android.com/develop/ui/compose/testing
                // See the configurations for the application and library for more.
                add("debugImplementation", libs.findLibrary("androidx.compose.ui.test.manifest").get())
                add("debugImplementation", libs.findLibrary("androidx.runtime.tracing").get())
            }

            when {
                pluginManager.hasPlugin("com.android.application") -> {
                    configure<ApplicationExtension> {
                        buildFeatures.apply {
                            compose = true
                        }
                        composeOptions {
                            kotlinCompilerExtensionVersion = "1.5.15"
                        }

                        testOptions {
                            screenshotTests.create("screenshotTest") {
                                engineVersion = libs.findVersion("compose-screenshot").get().toString()
                                targetVariants.add("orangeGoogleDebug")

                                dependencies {
                                    implementation(libs.findLibrary("androidx.compose.ui.tooling").get())
                                    implementation(libs.findLibrary("screenshot-validation-api").get())
                                }
                            }
                        }
                    }

                    dependencies {
                        // Dependencies for testing: https://developer.android.com/develop/ui/compose/testing
                        //
                        // The app can use `androidTestImplementation` because
                        // the app tests enable all variants so variant
                        // selection works properly.
                        add("androidTestImplementation", libs.findLibrary("androidx.compose.ui.test.junit4").get())
                        add("androidTestImplementation", libs.findLibrary("espresso.core").get())
                        add("androidTestImplementation", libs.findLibrary("androidx.test.junit").get())
                        add("androidTestImplementation", libs.findLibrary("truth").get())
                    }
                }

                pluginManager.hasPlugin("com.android.library") -> {
                    configure<LibraryExtension> {
                        buildFeatures {
                            compose = true
                        }

                        testOptions {
                            screenshotTests.create("screenshotTest") {
                                engineVersion = libs.findVersion("compose-screenshot").get().toString()
                                targetVariants.add("orangeGoogleDebug")

                                dependencies {
                                    implementation(libs.findLibrary("androidx.compose.ui.tooling").get())
                                    implementation(libs.findLibrary("screenshot-validation-api").get())
                                }
                            }
                        }
                    }

                    dependencies {
                        // Dependencies for testing: https://developer.android.com/develop/ui/compose/testing
                        //
                        // Libraries are normally fixed to the `debug` variant,
                        // and `androidTestImplementation` dependencies aren't
                        // visible. So these dependencies, where the test source
                        // is in `src/androidTestOrangeGoogle`, need to
                        // explicitly be `androidTestOrangeImplementation`.
                        add("androidTestOrangeImplementation", libs.findLibrary("androidx.compose.ui.test.junit4").get())
                        add("androidTestOrangeImplementation", libs.findLibrary("espresso.core").get())
                        add("androidTestOrangeImplementation", libs.findLibrary("androidx.test.junit").get())
                        add("androidTestOrangeImplementation", libs.findLibrary("truth").get())
                    }
                }
            }

            if ("precommit" in tasks.names) {
                tasks.named("precommit") {
                    dependsOn("updateOrangeGoogleDebugScreenshotTestDefaultTestSuite")
                }
            } else {
                tasks.register("precommit") {
                    group = "Verification"
                    description = "Update screenshots"
                    dependsOn("updateOrangeGoogleDebugScreenshotTestDefaultTestSuite")
                }
            }

            /**
             * Provider for whether the checked out working copy supports LFS.
             *
             * Provides empty string if the working copy supports LFS, otherwise
             * a non-empty string with the reason.
             */
            val hasLfs: Provider<String> = providers.provider {
                // Jujutsu doesn't support LFS, https://github.com/jj-vcs/jj/issues/80
                val isJujutsuRepo = project.isolated.rootProject.projectDirectory.dir(".jj").asFile.exists()
                if (isJujutsuRepo) {
                    return@provider "Jujutsu repository, no LFS support"
                }

                // LFS must be installed...
                val gitLfsVersionResult = providers.exec {
                    commandLine("git", "lfs", "version")
                    isIgnoreExitValue = true
                }.result.get()
                if (gitLfsVersionResult.exitValue != 0) {
                    return@provider "'git lfs version' returned non-zero: ${gitLfsVersionResult.exitValue}"
                }

                // ... along with the LFS smudge filters.
                val gitConfigResult = providers.exec {
                    commandLine("git", "config", "filter.lfs.smudge")
                    isIgnoreExitValue = true
                }.result.get()

                if (gitConfigResult.exitValue != 0) {
                    return@provider "'git config filter.lfs.smudge' did not include LFS filters"
                }

                return@provider ""
            }

            // Hack: Disable updating screenshots if the checked-out repository
            // does not have LFS support. There's no point, as the screenshots
            // don't exist and can't be updated, it just causes the tests to fail
            // locally.
            tasks.withType<LegacyReportingTestSuiteTestTask>().configureEach {
                if (name == "updateOrangeGoogleDebugScreenshotTestDefaultTestSuite") {
                    onlyIf("Repository does not have LFS") {
                        val reason = hasLfs.get()
                        if (reason.isEmpty()) {
                            true
                        } else {
                            logger.warn(reason)
                            false
                        }
                    }
                }
            }
        }
    }
}
