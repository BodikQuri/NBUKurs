plugins {
    alias(libs.plugins.kurs.android.application)
    alias(libs.plugins.kurs.android.compose)
    alias(libs.plugins.kurs.hilt)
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
    implementation(projects.core.data)
    implementation(projects.core.designsystem)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    testImplementation(libs.junit)
}
