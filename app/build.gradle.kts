plugins {
    alias(libs.plugins.kurs.android.application)
    alias(libs.plugins.kurs.android.compose)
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
    implementation(projects.core.designsystem)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    testImplementation(libs.junit)
}
