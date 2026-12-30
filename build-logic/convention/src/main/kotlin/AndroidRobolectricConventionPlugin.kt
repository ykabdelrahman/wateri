import com.android.build.api.dsl.LibraryExtension
import com.wateri.buildlogic.lib
import com.wateri.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType

/**
 * Opt-in Robolectric for a library's JVM unit tests (Android framework classes, resources, shadows). Apply after
 * a `wateri.android.*` plugin. The emulated SDK is pinned in the module's `src/test/resources/robolectric.properties`
 * (`sdk=34`), because Robolectric does not emulate our targetSdk yet. In a Compose module it also adds
 * `createComposeRule()` (ui-test-junit4) and the test-manifest activity it hosts content in.
 */
class AndroidRobolectricConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        extensions.configure<LibraryExtension> {
            testOptions.unitTests.isIncludeAndroidResources = true
        }
        dependencies {
            add("testImplementation", libs.lib("robolectric"))
            add("testImplementation", libs.lib("androidx-test-core"))
            add("testImplementation", libs.lib("androidx-test-ext-junit"))
        }
        pluginManager.withPlugin("org.jetbrains.kotlin.plugin.compose") {
            dependencies {
                add("testImplementation", platform(libs.lib("androidx-compose-bom")))
                add("testImplementation", libs.lib("androidx-compose-ui-test-junit4"))
                add("debugImplementation", libs.lib("androidx-compose-ui-test-manifest"))
            }
        }
        // Robolectric loads a whole android-all jar per SDK; the 512 MB default heap is too tight.
        tasks.withType<Test>().configureEach { maxHeapSize = "1g" }
    }
}
