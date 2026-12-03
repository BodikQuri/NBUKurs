package ua.bodikquri.kurs.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

internal object KursSdk {
    const val COMPILE = 37

    /** Compose 1.13+ needs the 37.1 minor SDK (Android 17 QPR). */
    const val COMPILE_MINOR = 1
    const val TARGET = 37

    /** 26 gives java.time without core library desugaring. */
    const val MIN = 26
}

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

/**
 * Settings shared by application and library modules.
 *
 * Kotlin is compiled by AGP's built-in Kotlin support (AGP 9+), so there is no
 * `org.jetbrains.kotlin.android` plugin. The Kotlin jvmTarget defaults to
 * `compileOptions.targetCompatibility`, so it doesn't need to be set separately.
 */
internal fun Project.configureKotlinAndroid(commonExtension: CommonExtension) {
    commonExtension.apply {
        compileSdk {
            version = release(KursSdk.COMPILE) {
                minorApiLevel = KursSdk.COMPILE_MINOR
            }
        }
        defaultConfig.apply {
            minSdk {
                version = release(KursSdk.MIN)
            }
            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
        compileOptions.apply {
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }
    }
}

/** JUnit 4 + coroutines-test + Turbine for every module's unit tests. */
internal fun Project.addUnitTestDependencies() {
    dependencies {
        add("testImplementation", libs.findLibrary("junit").get())
        add("testImplementation", libs.findLibrary("kotlinx-coroutines-test").get())
        add("testImplementation", libs.findLibrary("turbine").get())
    }
}
