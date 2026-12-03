plugins {
    alias(libs.plugins.kurs.android.library)
    alias(libs.plugins.kurs.android.room)
    alias(libs.plugins.kurs.hilt)
}

android {
    namespace = "ua.bodikquri.kurs.core.database"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}
