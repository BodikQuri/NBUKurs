plugins {
    alias(libs.plugins.kurs.android.application)
    alias(libs.plugins.kurs.android.compose)
    alias(libs.plugins.kurs.hilt)
    // Reads app/google-services.json (not in git; CI writes it from a secret).
    alias(libs.plugins.google.services)
}

android {
    namespace = "ua.bodikquri.kurs"

    defaultConfig {
        applicationId = "ua.bodikquri.kurs"
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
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

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.hilt.work)
}
