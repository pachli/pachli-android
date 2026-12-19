/*
 * Copyright 2024 Pachli Association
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

import com.android.build.gradle.internal.tasks.factory.dependsOn

plugins {
    alias(libs.plugins.pachli.android.library)
    alias(libs.plugins.pachli.android.compose)
    alias(libs.plugins.pachli.android.hilt)
    alias(libs.plugins.aboutlibraries)
}

android {
    namespace = "app.pachli.feature.about"

    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        testInstrumentationRunnerArguments["disableAnalytics"] = "true"
    }
}

aboutLibraries {
    collect {
        configPath = file("../../licenses")
        includePlatform = false
    }
    export {
        prettyPrint = true
    }
    library {
        duplicationMode = com.mikepenz.aboutlibraries.plugin.DuplicateMode.MERGE
    }
}

val privacyPolicySpec = copySpec { from("../../PRIVACY.md") }

val copyPrivacyPolicy =
    tasks.register<Copy>("copyPrivacyPolicy") {
        description = "Copies the privacy policy into assets"
        into("src/main/assets")
        with(privacyPolicySpec)
    }

afterEvaluate { tasks.named("preBuild").dependsOn(copyPrivacyPolicy) }

tasks.clean { delete("src/main/assets/PRIVACY.md") }

// Fixes error: "Duplicate class org.intellij.lang.annotations.Language"
configurations {
    androidTestImplementation {
        exclude(group = "org.jetbrains", module = "annotations")
    }
}

dependencies {
    implementation(projects.core.activity)
    implementation(projects.core.common)
    implementation(projects.core.data)
    implementation(projects.core.designsystem)
    implementation(projects.core.domain)
    implementation(projects.core.model)
    implementation(projects.core.navigation)
    implementation(projects.core.ui)
    implementation(projects.core.worker)

    // TODO: These three dependencies are required by BottomSheetActivity,
    // make this part of the projects.core.activity API?
    implementation(projects.core.network)
    implementation(libs.bundles.androidx)

    implementation(libs.bundles.aboutlibraries)

    // For FixedSizeDrawable
    implementation(libs.glide.core)

    implementation(libs.bundles.multiplatform.markdown.renderer)
        ?.because("Markdown support to display the privacy policy")

    implementation(libs.bundles.room3)
        ?.because("DatabaseFragmentViewModel needs RoomDatabase type.")
}
