plugins {
    alias(libs.plugins.wateri.android.library.compose)
    alias(libs.plugins.wateri.android.robolectric)
}

dependencies {
    api(projects.core.model)
    implementation(projects.core.common)
    implementation(libs.lottie.compose)
}
