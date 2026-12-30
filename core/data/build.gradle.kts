import com.android.build.api.variant.HostTestBuilder

plugins {
    alias(libs.plugins.wateri.android.library)
    alias(libs.plugins.wateri.hilt)
    alias(libs.plugins.wateri.android.robolectric)
    alias(libs.plugins.room)
    alias(libs.plugins.kotlin.serialization)
}

room {
    schemaDirectory("$projectDir/schemas")
}

// MigrationTestHelper reads the exported schemas as assets; Robolectric tests need them too, not only androidTest.
androidComponents {
    onVariants { variant ->
        variant.hostTests[HostTestBuilder.UNIT_TEST_TYPE]?.sources?.assets
            ?.addStaticSourceDirectory("$projectDir/schemas")
    }
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.model)
    implementation(projects.core.common)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.androidx.room.testing)
}
