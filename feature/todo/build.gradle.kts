plugins {
    alias(libs.plugins.kurs.android.feature)
}

android {
    namespace = "ua.bodikquri.kurs.feature.todo"
}

// The Flutter module is consumed as prebuilt AARs, so the Flutter SDK is needed
// only to build them, never by this Gradle build. Fail early with a hint
// instead of an obscure "could not resolve ua.bodikquri.kurs.todo:flutter_debug".
val flutterRepo = rootDir.resolve("flutter_todo/build/host/outputs/repo")
if (!flutterRepo.isDirectory) {
    logger.warn(
        "w: Flutter module AARs not found in $flutterRepo.\n" +
            "   Build them first: (cd flutter_todo && flutter build aar --no-profile)",
    )
}

dependencies {
    implementation(libs.androidx.fragment.compose)

    // flutter_debug runs in JIT mode (hot reload, assertions); flutter_release is AOT.
    debugImplementation(libs.flutter.todo.debug)
    releaseImplementation(libs.flutter.todo.release)
}
