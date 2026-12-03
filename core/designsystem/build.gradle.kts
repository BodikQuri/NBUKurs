plugins {
    alias(libs.plugins.kurs.android.library)
    alias(libs.plugins.kurs.android.compose)
}

android {
    namespace = "ua.bodikquri.kurs.core.designsystem"
}

dependencies {
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.ui)
}
