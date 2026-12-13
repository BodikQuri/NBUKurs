pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()

        // Flutter add-to-app (:feature:todo). The module and its plugins are built
        // locally by `flutter build aar` (see flutter_todo/); the Flutter engine
        // itself comes from Google's Flutter artifact storage.
        maven {
            url = settingsDir.resolve("flutter_todo/build/host/outputs/repo").toURI()
            content {
                includeGroup("ua.bodikquri.kurs.todo")
                includeGroupByRegex("io\\.flutter\\.plugins.*")
                includeGroupByRegex("com\\.github\\.dart_lang.*")
            }
        }
        maven {
            url = uri("https://storage.googleapis.com/download.flutter.io")
            content { includeGroup("io.flutter") }
        }
    }
}

rootProject.name = "NBUKurs"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":app")
include(":core:analytics")
include(":core:data")
include(":core:database")
include(":core:datastore")
include(":core:designsystem")
include(":core:model")
include(":core:network")
include(":feature:details")
include(":feature:rates")
include(":feature:settings")
include(":feature:todo")
