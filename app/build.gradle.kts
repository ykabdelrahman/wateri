import java.util.Properties

plugins {
    alias(libs.plugins.wateri.android.application)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.androidx.baselineprofile)
}

val fdroidBuild = providers.gradleProperty("wateri.fdroid").map(String::toBooleanStrict).orElse(false).get()

android {
    namespace = "com.wateri"
    defaultConfig {
        // Keep the application ID stable for upgrades and reminder delivery on XOS.
        applicationId = "com.wateri.alarm"
        versionCode = providers.gradleProperty("wateri.versionCode").get().toInt()
        versionName = providers.gradleProperty("wateri.versionName").get()
        buildConfigField("boolean", "IN_APP_UPDATES", "true")
    }
    // Languages the app ships; keep in step with res/xml/locales_config.xml (docs/LOCALIZATION.md).
    androidResources {
        localeFilters += listOf("en", "ar")
    }
    // The in-app language picker needs every language on the device, so bundles must not split by language.
    bundle {
        language {
            enableSplit = false
        }
    }
    // Release signing comes from keystore.properties (gitignored; create it with tools/release/make-keystore.sh).
    // Without that file the release build falls back to the debug key, so it still installs for local testing,
    // but such an APK must never be distributed.
    val keystoreFile = rootProject.file("keystore.properties")
    val releaseSigning = if (fdroidBuild) {
        null
    } else if (keystoreFile.exists()) {
        val props = Properties().apply { keystoreFile.inputStream().use(::load) }
        signingConfigs.create("release") {
            storeFile = rootProject.file(props.getProperty("storeFile"))
            storePassword = props.getProperty("storePassword")
            keyAlias = props.getProperty("keyAlias")
            keyPassword = props.getProperty("keyPassword")
        }
    } else {
        signingConfigs.getByName("debug")
    }
    if (fdroidBuild) {
        sourceSets.getByName("release").manifest.srcFile("src/fdroid/AndroidManifest.xml")
    }
    buildTypes {
        release {
            signingConfig = releaseSigning
            buildConfigField("boolean", "IN_APP_UPDATES", (!fdroidBuild).toString())
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

// The on-device Room migration test reads the exported schemas as assets.
androidComponents {
    onVariants { variant ->
        variant.androidTest?.sources?.assets?.addStaticSourceDirectory(rootProject.file("core/data/schemas").path)
    }
}

// The profile in src/release/generated is checked in, so a release build never needs a device.
// Regenerate it after changing startup or a tab: ./gradlew :app:generateBaselineProfile (docs/RELEASE.md).
baselineProfile {
    automaticGenerationDuringBuild = false
    dexLayoutOptimization = true
}

dependencies {
    baselineProfile(projects.baselineprofile)
    implementation(libs.androidx.profileinstaller)
    implementation(projects.core.common)
    implementation(projects.core.model)
    implementation(projects.core.designsystem)
    implementation(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.core.notifications)
    implementation(projects.feature.onboarding)
    implementation(projects.feature.home)
    implementation(projects.feature.log)
    implementation(projects.feature.history)
    implementation(projects.feature.achievements)
    implementation(projects.feature.settings)
    implementation(projects.feature.widgets)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.serialization.json)

    // Compose's transitive Espresso still calls the removed InputManager.getInstance on API 37.
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.room.testing)
}

// LocalizationParityTest reads every module's string resources; make them test inputs so edits re-run it.
tasks.withType<Test>().configureEach {
    inputs.files(
        rootProject.fileTree(rootDir) {
            include("*/src/main/res/values*/*.xml", "*/*/src/main/res/values*/*.xml")
        },
    ).withPropertyName("stringResources").withPathSensitivity(PathSensitivity.RELATIVE)
}
