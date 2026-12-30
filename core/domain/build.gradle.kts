plugins {
    alias(libs.plugins.wateri.jvm.library)
}

dependencies {
    api(projects.core.model)
    implementation(libs.javax.inject)
    implementation(libs.kotlinx.coroutines.core)
}
