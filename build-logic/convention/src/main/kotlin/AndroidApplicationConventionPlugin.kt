import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import ua.bodikquri.kurs.buildlogic.KursSdk
import ua.bodikquri.kurs.buildlogic.addUnitTestDependencies
import ua.bodikquri.kurs.buildlogic.configureKotlinAndroid

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")

            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid(this)
                defaultConfig.apply {
                    targetSdk {
                        version = release(KursSdk.TARGET)
                    }
                }
            }
            addUnitTestDependencies()
        }
    }
}
