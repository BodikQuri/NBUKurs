import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project
import ua.bodikquri.kurs.buildlogic.libs

/**
 * A screen-level feature module: Android library + Compose + Hilt + type-safe
 * navigation, with access to the data layer and design system.
 *
 * Feature modules must never depend on each other; the app module wires
 * navigation between them.
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("kurs.android.library")
            pluginManager.apply("kurs.android.compose")
            pluginManager.apply("kurs.hilt")
            // Navigation routes are @Serializable classes.
            pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")

            dependencies {
                // Features see only the AnalyticsHelper interface (and TestAnalyticsHelper in tests).
                add("implementation", project(":core:analytics"))
                add("implementation", project(":core:data"))
                add("implementation", project(":core:designsystem"))

                add("implementation", libs.findLibrary("androidx-hilt-lifecycle-viewmodel-compose").get())
                add("implementation", libs.findLibrary("androidx-lifecycle-runtime-compose").get())
                add("implementation", libs.findLibrary("androidx-lifecycle-viewmodel-compose").get())
                add("implementation", libs.findLibrary("androidx-navigation-compose").get())
                add("implementation", libs.findLibrary("kotlinx-serialization-json").get())
            }
        }
    }
}
