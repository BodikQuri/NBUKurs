# Kurs — курси валют НБУ

[![Android CI](https://github.com/BodikQuri/NBUKurs/actions/workflows/android.yml/badge.svg)](https://github.com/BodikQuri/NBUKurs/actions/workflows/android.yml)

> **Пет-проєкт.** Створений для навчання й практики сучасної Android-розробки:
> багатомодульної архітектури, offline-first підходу, тестування та CI/CD.
> Не є офіційним застосунком Національного банку України; курси мають довідковий характер.

Android-застосунок, який показує офіційні курси валют Національного банку України
([bank.gov.ua](https://bank.gov.ua)) і працює навіть без інтернету.

## Можливості

- **Список курсів** усіх валют на поточну дату, з обраними валютами зверху (USD та EUR за замовчуванням).
- **Обрані валюти** — позначаються зірочкою й зберігаються між запусками.
- **Деталі валюти** — графік курсу за тиждень, місяць або 3 місяці, мінімум/максимум і зміна за період.
- **Офлайн-режим** — усі дані кешуються локально; без мережі показуються останні збережені курси.
- **Фонове оновлення** курсів раз на кілька годин.
- **Тема** — системна, світла або темна; Material You (динамічні кольори) на Android 12+.
- **Локалізація** — українська та англійська.
- **Список справ на Flutter** — окремий екран, вбудований у нативний застосунок (add-to-app).

## Технології

| Область | Що використано |
|---|---|
| Мова | Kotlin, Coroutines, Flow |
| UI | Jetpack Compose, Material 3, Navigation Compose (type-safe маршрути) |
| Архітектура | MVVM + Clean Architecture, багатомодульний проєкт |
| DI | Hilt (KSP) |
| Мережа | Retrofit, OkHttp, kotlinx.serialization |
| Збереження | Room (кеш курсів), DataStore (налаштування) |
| Фонова робота | WorkManager |
| Аналітика | Firebase Analytics |
| Тести | JUnit 4, kotlinx-coroutines-test, Turbine, MockWebServer, фейки замість моків |
| Збірка | Gradle Kotlin DSL, version catalog, convention plugins (`build-logic`), AGP 9 |
| CI/CD | GitHub Actions, Firebase App Distribution |
| Flutter (add-to-app) | Flutter-модуль як AAR, FlutterFragment у Compose; всередині Riverpod + Drift |

## Архітектура

Room — єдине джерело правди: UI завжди читає дані з локальної бази, а мережа лише
оновлює її. Завдяки цьому застосунок миттєво показує збережені дані й коректно
працює без інтернету.

```
UI (Compose) → ViewModel → UseCase → Repository → Room / DataStore
                                          ↑
                                  Retrofit (API НБУ)
```

Кожна ViewModel надає один `StateFlow<UiState>`, а одноразові події (наприклад,
помилка оновлення) передаються через `Channel`.

### Модулі

```
:app                  точка входу, навігація між фічами, тема
:feature:rates        список курсів і обрані валюти
:feature:details      графік і історія курсу
:feature:settings     налаштування теми
:feature:todo         хост для Flutter-екрана списку справ
:core:data            репозиторії (offline-first), фонова синхронізація
:core:network         API НБУ
:core:database        Room
:core:datastore       налаштування користувача
:core:model           доменні моделі (чистий Kotlin)
:core:designsystem    тема й іконки
:core:analytics       інтерфейс аналітики та реалізація на Firebase
build-logic/          спільні налаштування збірки (convention plugins)
flutter_todo/         Flutter-модуль: список справ (Riverpod, Drift, власні тести)
```

Фічі не залежать одна від одної — переходи між екранами налаштовує модуль `:app`.

### Flutter add-to-app

Екран списку справ написаний на Flutter і вбудований у нативний застосунок:

```
RatesScreen ──навігація──▶ TodoRoute (:feature:todo)
                              ├─ AndroidFragment<TodoFlutterFragment>
                              │     └─ кешований FlutterEngine → Dart `embeddedMain()`
                              └─ TodoSplash (поверх, до першого кадру Flutter)
```

- Flutter-модуль збирається в AAR (`flutter build aar`) і підключається як звичайна
  Maven-залежність. Тому версії AGP/Kotlin хоста не залежать від Flutter Gradle plugin.
- `FlutterEngine` прогрівається при першому відкритті екрана: важка частина (FlutterLoader) — у фоні,
  а користувач тим часом бачить сплеш. Потім рушій лишається в кеші: наступні
  відкриття швидкі, а стан UI зберігається.
- Заміри часу запуску (Kotlin і Dart):
  `adb logcat -s KursTodoStartup flutter | grep KursTodoStartup`.
- «Назад» (жест або стрілка у Flutter-AppBar) спершу закриває Flutter-діалоги,
  а потім повертає на нативний екран через `OnBackPressedDispatcher`.

## Що зроблено

- Багатомодульна структура з convention plugins і version catalog.
- Offline-first шар даних: щоденні курси та історія валюти одним запитом до API НБУ.
- Три екрани на Compose: список курсів, деталі з графіком, налаштування.
- Фонова синхронізація через WorkManager з повторами при помилках.
- Аналітика переглядів екранів і ключових дій через незалежний від Firebase інтерфейс.
- Понад 50 unit-тестів для ViewModel, use case, репозиторіїв і мережевого шару.
- Flutter-екран у нативному застосунку (add-to-app) з окремою точкою входу Dart.
- CI: збірка, lint і тести на кожен push/PR; на тег `v*` — підписаний реліз
  та розсилка тестувальникам через Firebase App Distribution.

## Запуск

1. Клонуйте репозиторій і відкрийте його в Android Studio.
2. Додайте власний `app/google-services.json` з Firebase-проєкту, де зареєстровано
   застосунок з package name `ua.bodikquri.kurs`. Файл не зберігається в репозиторії.
3. Зберіть Flutter-модуль (потрібен Flutter SDK; повторюйте після змін у Dart-коді):

```bash
(cd flutter_todo && flutter build aar --no-profile)
```

4. Запустіть конфігурацію `app` або виконайте:

```bash
./gradlew build test   # збірка, lint і unit-тести
./gradlew installDebug # встановлення на пристрій або емулятор
```

Вимоги: Android Studio з підтримкою AGP 9, Flutter 3.47, Android 8.0 (API 26) і новіше на пристрої.

## Джерело даних

Відкритий API Національного банку України:

- `NBUStatService/v1/statdirectory/exchange?json` — курси всіх валют на дату;
- `NBU_Exchange/exchange_site?json` — історія курсу однієї валюти за період.
