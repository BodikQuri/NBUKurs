plugins {
    alias(libs.plugins.kurs.android.library)
    alias(libs.plugins.kurs.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "ua.bodikquri.kurs.core.network"
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)

    testImplementation(libs.okhttp.mockwebserver)
}
