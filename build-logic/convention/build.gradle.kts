plugins {
    `kotlin-dsl`
}

group = "com.wateri.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.hilt.gradlePlugin)
    compileOnly(libs.ktlint.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "wateri.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "wateri.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidLibraryCompose") {
            id = "wateri.android.library.compose"
            implementationClass = "AndroidLibraryComposeConventionPlugin"
        }
        register("androidFeature") {
            id = "wateri.android.feature"
            implementationClass = "AndroidFeatureConventionPlugin"
        }
        register("jvmLibrary") {
            id = "wateri.jvm.library"
            implementationClass = "JvmLibraryConventionPlugin"
        }
        register("androidRobolectric") {
            id = "wateri.android.robolectric"
            implementationClass = "AndroidRobolectricConventionPlugin"
        }
        register("hilt") {
            id = "wateri.hilt"
            implementationClass = "HiltConventionPlugin"
        }
    }
}
