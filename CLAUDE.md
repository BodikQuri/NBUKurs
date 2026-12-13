# Kurs — NBU exchange rates (Android)

## Stack
Kotlin, Jetpack Compose (Material 3), Navigation Compose (type-safe routes),
Hilt, Retrofit + kotlinx.serialization, Room, DataStore, WorkManager,
Coroutines/Flow. Gradle Kotlin DSL, version catalog, convention plugins in :build-logic.
Flutter add-to-app: the todo screen is a Flutter module (flutter_todo/, Riverpod + Drift).

## Architecture
- MVVM + Clean Architecture: UI -> ViewModel -> UseCase -> Repository.
- Offline-first: Room is the single source of truth. Network only writes into Room.
- ViewModels expose a single `StateFlow<UiState>`; one-off events via Channel.
- Modules: :app, :core:{model,network,database,datastore,data,designsystem,analytics},
  :feature:{rates,details,settings,todo}. Features never depend on each other.

## Flutter module (flutter_todo/)
- Copied from the standalone some_testes project; changes here don't affect the original.
- Consumed as prebuilt AARs (`flutter build aar --no-profile`), not as Gradle source:
  the host's AGP/Kotlin versions stay independent from Flutter's Gradle plugin.
  Rebuild the AARs after every Dart change, before running Gradle.
- :feature:todo is the only module that knows about Flutter. It shows a FlutterFragment
  (AndroidFragment composable) on one cached FlutterEngine that runs the Dart entry
  point `embeddedMain` (lib/main.dart). MainActivity is therefore a FragmentActivity.
- TodoViewModel warms the engine up asynchronously (FlutterLoader off the main thread)
  while TodoSplash covers the screen until Flutter's first frame. TodoFlutterFragment
  starts the engine synchronously in onAttach, so restore after process death can't
  crash. Startup timings: logcat tag `KursTodoStartup` (Kotlin and Dart).
- Dart code follows its own README (Clean Architecture, Riverpod, Drift migrations);
  run `flutter analyze` and `flutter test` in flutter_todo/ after Dart changes.

## Rules
- Use stable, current AndroidX APIs only. If unsure an API exists, say so.
- No business logic in composables.
- Every ViewModel and repository gets unit tests (Turbine, kotlinx-coroutines-test, fakes over mocks).
- Small commits with clear messages, one step at a time.
- After each step, explain what was done and why, so I can review it.

## Analytics
- Feature modules depend only on the AnalyticsHelper interface from :core:analytics.
- Firebase implementation lives in :core:analytics; tests use TestAnalyticsHelper.
- Screen views are logged manually on NavController destination changes.
- Analytics collection is disabled in debug builds (app/src/debug/AndroidManifest.xml).

## CI/CD
- Never commit google-services.json, keystores or service account keys.
- The google-services plugin needs app/google-services.json to build; locally it's
  a git-ignored file, in CI it must be written from a secret before Gradle runs.
- Signing config and versionCode come from environment variables (see .github/workflows/android.yml):
  KURS_KEYSTORE_PATH, KURS_KEYSTORE_PASSWORD, KURS_KEY_ALIAS, KURS_KEY_PASSWORD,
  KURS_VERSION_CODE, KURS_VERSION_NAME. Unset locally -> unsigned release, versionCode 1.
- CI: build + lint + unit tests on every push/PR. On tags v*: signed AAB + APK, and the
  APK goes to Firebase App Distribution (groups from the FIREBASE_TESTER_GROUPS variable).
  Secrets: GOOGLE_SERVICES_JSON_BASE64, KEYSTORE_BASE64, KEYSTORE_PASSWORD, KEY_ALIAS,
  KEY_PASSWORD, FIREBASE_SERVICE_ACCOUNT_BASE64.
- CI installs Flutter (FLUTTER_VERSION in the workflow) and builds the module AARs
  before Gradle.
- After each step run `./gradlew build test` and fix errors.
