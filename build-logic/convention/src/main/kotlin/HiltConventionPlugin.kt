import com.google.devtools.ksp.gradle.KspExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import ua.bodikquri.kurs.buildlogic.libs

/**
 * Hilt with KSP. Apply after `kurs.android.application` or `kurs.android.library`.
 */
class HiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.google.devtools.ksp")
            pluginManager.apply("com.google.dagger.hilt.android")

            extensions.configure<KspExtension> {
                // Validate every @Module on its own, not only the bindings the app
                // happens to request, so a broken module fails in its own module.
                arg("dagger.fullBindingGraphValidation", "ERROR")
            }

            dependencies {
                add("implementation", libs.findLibrary("hilt-android").get())
                add("ksp", libs.findLibrary("hilt-compiler").get())
                add("ksp", libs.findLibrary("kotlin-metadata-jvm").get())
            }
        }
    }
}
