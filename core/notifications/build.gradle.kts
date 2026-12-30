plugins {
    alias(libs.plugins.wateri.android.library)
    alias(libs.plugins.wateri.hilt)
    alias(libs.plugins.wateri.android.robolectric)
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.model)
    implementation(projects.core.common)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.startup.runtime)
    implementation(libs.kotlinx.coroutines.android)
}
