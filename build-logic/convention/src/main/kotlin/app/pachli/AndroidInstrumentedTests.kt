/*
 * Copyright 2023 The Android Open Source Project
 *
 *   Licensed under the Apache License, Version 2.0 (the "License");
 *   you may not use this file except in compliance with the License.
 *   You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *   Unless required by applicable law or agreed to in writing, software
 *   distributed under the License is distributed on an "AS IS" BASIS,
 *   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *   See the License for the specific language governing permissions and
 *   limitations under the License.
 */

package app.pachli

import com.android.build.api.variant.LibraryAndroidComponentsExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.support.uppercaseFirstChar

/**
 * Disable unnecessary Android instrumented tests for the [project] if there is no `androidTest`
 * directory.
 *
 * Otherwise, these projects would be compiled, packaged, installed and ran only to end-up with
 * the following message:
 *
 * > Starting 0 tests on AVD
 */
internal fun LibraryAndroidComponentsExtension.disableUnnecessaryAndroidTests(
    project: Project,
) = beforeVariants { variantBuilder ->
    // "OrangeGoogle", "BlueFdroid", etc.
    val variantDirSuffix = variantBuilder.productFlavors.joinToString("") { it.second.uppercaseFirstChar() }

    val androidTestDirExists = project.projectDir.resolve("src/androidTest").exists() ||
        project.projectDir.resolve("src/androidTest$variantDirSuffix").exists()

    if (!androidTestDirExists) {
        project.configurations.named("androidTestImplementation").configure {
            dependencies.clear()
        }
    }

    variantBuilder.enableAndroidTest = variantBuilder.enableAndroidTest && androidTestDirExists
}
