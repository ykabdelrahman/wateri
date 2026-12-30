package com.wateri.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** Default unit-test stack for every module: JUnit4 + Truth + Turbine + MockK + coroutines-test. */
internal fun Project.configureUnitTesting() {
    dependencies {
        add("testImplementation", libs.lib("junit"))
        add("testImplementation", libs.lib("truth"))
        add("testImplementation", libs.lib("turbine"))
        add("testImplementation", libs.lib("mockk"))
        add("testImplementation", libs.lib("kotlinx-coroutines-test"))
    }
}

/**
 * On-device tests (`connectedDebugAndroidTest`): AndroidJUnitRunner under the test orchestrator with
 * `clearPackageData`, so every test starts from a fresh install state (it wipes the app's data on the device).
 * The Compose BOM for `androidTest` comes from [configureAndroidCompose].
 */
internal fun Project.configureInstrumentedTesting(extension: ApplicationExtension) {
    extension.defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    extension.defaultConfig.testInstrumentationRunnerArguments["clearPackageData"] = "true"
    extension.testOptions.execution = "ANDROIDX_TEST_ORCHESTRATOR"
    dependencies {
        add("androidTestImplementation", libs.lib("androidx-test-runner"))
        add("androidTestImplementation", libs.lib("androidx-test-ext-junit"))
        add("androidTestImplementation", libs.lib("truth"))
        add("androidTestImplementation", libs.lib("androidx-compose-ui-test-junit4"))
        add("androidTestUtil", libs.lib("androidx-test-orchestrator"))
    }
}
