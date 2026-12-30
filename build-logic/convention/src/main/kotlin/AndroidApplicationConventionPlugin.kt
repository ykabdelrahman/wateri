import com.android.build.api.dsl.ApplicationExtension
import com.wateri.buildlogic.configureAndroidCompose
import com.wateri.buildlogic.configureInstrumentedTesting
import com.wateri.buildlogic.configureKotlinAndroid
import com.wateri.buildlogic.configureKtlint
import com.wateri.buildlogic.configureUnitTesting
import com.wateri.buildlogic.intVersion
import com.wateri.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        with(pluginManager) {
            apply("com.android.application")
            apply("org.jetbrains.kotlin.plugin.compose")
            apply("wateri.hilt")
        }
        extensions.configure<ApplicationExtension> {
            configureKotlinAndroid(this)
            configureAndroidCompose(this)
            defaultConfig.targetSdk = libs.intVersion("targetSdk")
            buildFeatures.buildConfig = true
            configureInstrumentedTesting(this)
        }
        configureUnitTesting()
        configureKtlint()
    }
}
