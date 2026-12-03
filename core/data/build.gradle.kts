plugins {
    alias(libs.plugins.kurs.android.library)
    alias(libs.plugins.kurs.hilt)
}

android {
    namespace = "ua.bodikquri.kurs.core.data"
}

dependencies {
    api(projects.core.model)

    implementation(projects.core.network)
    implementation(projects.core.database)
    implementation(projects.core.datastore)
    implementation(libs.kotlinx.coroutines.core)
}
