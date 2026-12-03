plugins {
    alias(libs.plugins.kurs.android.library)
    alias(libs.plugins.kurs.hilt)
}

android {
    namespace = "ua.bodikquri.kurs.core.datastore"
}

dependencies {
    api(projects.core.model)
    api(libs.androidx.dataStore.preferences)
}
