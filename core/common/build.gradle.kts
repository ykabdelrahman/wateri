plugins {
    alias(libs.plugins.wateri.android.library)
    alias(libs.plugins.wateri.hilt)
    alias(libs.plugins.wateri.android.robolectric)
}

dependencies {
    api(projects.core.model)
    api(libs.kotlinx.coroutines.android)
    api(libs.androidx.appcompat)
}
