plugins {
    alias(libs.plugins.wateri.android.feature)
    alias(libs.plugins.wateri.android.robolectric)
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)
    implementation(libs.androidx.work.runtime.ktx)

    testImplementation(libs.androidx.glance.appwidget.testing)
}
