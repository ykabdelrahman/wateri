import com.android.build.api.dsl.LibraryExtension
import com.wateri.buildlogic.configureKotlinAndroid
import com.wateri.buildlogic.configureKtlint
import com.wateri.buildlogic.configureUnitTesting
import com.wateri.buildlogic.derivedNamespace
import com.wateri.buildlogic.intVersion
import com.wateri.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.library")
        extensions.configure<LibraryExtension> {
            configureKotlinAndroid(this)
            namespace = derivedNamespace
            testOptions.targetSdk = libs.intVersion("targetSdk")
            lint.targetSdk = libs.intVersion("targetSdk")
        }
        configureUnitTesting()
        configureKtlint()
    }
}
