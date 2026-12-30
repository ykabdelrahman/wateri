plugins {
    alias(libs.plugins.wateri.android.feature)
    alias(libs.plugins.wateri.android.robolectric)
}

dependencies {
    implementation(projects.core.notifications)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
}
