plugins {
    alias(libs.plugins.wateri.android.feature)
}

dependencies {
    // FileProvider for sharing the rendered badge image.
    implementation(libs.androidx.core.ktx)
}
