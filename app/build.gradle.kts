plugins {
    alias(libs.plugins.kurs.android.application)
    alias(libs.plugins.kurs.android.compose)
    alias(libs.plugins.kurs.hilt)
    // Reads app/google-services.json (not in git; CI writes it from a secret).
    alias(libs.plugins.google.services)
}

// Release signing and versioning come from the environment (CI secrets), never
// from files in git. Locally none of these are set: release builds are unsigned
// and keep the default version, which is fine for development.
// See .github/workflows/android.yml.
fun env(name: String) = providers.environmentVariable(name)

val releaseKeystorePath = env("KURS_KEYSTORE_PATH")

android {
    namespace = "ua.bodikquri.kurs"

    defaultConfig {
        applicationId = "ua.bodikquri.kurs"
        versionCode = env("KURS_VERSION_CODE").map(String::toInt).getOrElse(1)
        versionName = env("KURS_VERSION_NAME").getOrElse("1.0")
    }

    signingConfigs {
        if (releaseKeystorePath.isPresent) {
            create("release") {
                storeFile = file(releaseKeystorePath.get())
                storePassword = env("KURS_KEYSTORE_PASSWORD").get()
                keyAlias = env("KURS_KEY_ALIAS").get()
                keyPassword = env("KURS_KEY_PASSWORD").get()
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            optimization {
                enable = false
            }
        }
    }
}

dependencies {
    implementation(projects.core.analytics)
    implementation(projects.core.data)
    implementation(projects.core.designsystem)
    implementation(projects.feature.details)
    implementation(projects.feature.rates)
    implementation(projects.feature.settings)
    implementation(projects.feature.todo)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    // MainActivity is a FragmentActivity: :feature:todo hosts a FlutterFragment.
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.hilt.work)
}
