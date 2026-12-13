# Flutter Todo: внутрішня навігація + міст Kotlin ↔ Dart (Pigeon)

Дата: 2026-12-13. Статус: чернетка на погодження.

## Навіщо

Навчальна мета: побачити, як **повноцінний багатоекранний Flutter-модуль** живе
всередині нативного Android-застосунку «Курс» і як дві частини **обмінюються
даними в обидва боки**. Зараз `flutter_todo` — один екран (`TodoPage`) + bottom
sheet з деталями; єдиний зв'язок із хостом — `SystemNavigator.pop()`.

Успіх: користувач ходить між кількома Flutter-екранами, «Назад» поводиться
природно (спершу Flutter-стек, потім NavController), а налаштування у Flutter
змінюють нативну частину (тема, обрані валюти, оновлення курсів) і навпаки.

## Цілі

0. **Сплеш при відкритті Todo.** Поки рушій Flutter не готовий і Flutter не
   намалював перший кадр — поверх екрана Todo показується сплеш (іконка
   `KursIcons.Checklist` + `CircularProgressIndicator` + «Завантажуємо список
   справ…», en/uk), потім плавно зникає. Плюс **заміри часу** запуску (див. нижче),
   щоб рішення про оптимізації спиралися на цифри.
1. Навігація у Flutter через **go_router**, екрани:
   - `/` — список (поточний `TodoPage`);
   - `/todo/:id` — деталі справи як повна сторінка (**замінює** bottom sheet);
   - `/stats` — статистика: усього / виконано / активні, розбивка за пріоритетом
     і за категорією;
   - `/categories` — список категорій, додавання (назва + колір з фіксованої
     палітри), видалення;
   - `/settings` — налаштування (див. нижче).
2. Міст **Kotlin ↔ Dart через Pigeon** (типізовані згенеровані API), три сценарії:
   - **Тема в обидва боки.** Єдине джерело правди — нативний DataStore
     (`UserDataRepository.themeConfig`). Зміна у Flutter → змінюється тема
     всього застосунку. Зміна в нативних налаштуваннях → відкритий Flutter
     підхоплює наживо.
   - **Обрані валюти.** Flutter отримує живий список валют (код, назва, курс,
     прапорець «обрана») з Room/DataStore; перемикання зірочки у Flutter →
     `setCurrencyFavorite` → нативний екран курсів оновлюється.
   - **«Оновити курси зараз».** Flutter викликає асинхронний метод хоста →
     `ExchangeRatesRepository.refresh()`; успіх/помилка повертаються в Dart і
     показуються SnackBar-ом.
3. **Kotlin → Flutter навігація:** з нативної частини відкрити конкретний
   Flutter-екран (`/stats`).
4. **Аналітика Flutter-екранів.** Кожен перехід у go_router логується як окремий
   `screen_view` через Pigeon `logScreenView(name)` → `AnalyticsHelper`
   (рішення користувача: рахувати окремо, а не одним «Todo»).

## Не цілі

- Синхронізація кольорової схеми / seed-кольору (лише light/dark/system).
- Зміни схеми Drift (категорії вже є у v3; лише нові запити insert/delete).
- Перевірка в CI, що згенеровані Pigeon-файли актуальні.
- iOS-частина Pigeon.
- Перенесення todo-даних у нативну БД (Drift → Room). Обговорено: виграш у
  швидкості запуску очікується малим, а обсяг роботи великим; повернутися,
  якщо з'явиться нативне використання справ або заміри покажуть, що Drift —
  вузьке місце.

## Анти-цілі (провал, навіть якщо «працює»)

- Дві незалежні теми, які розходяться (Flutter у темній, хост у світлій).
- Окремий запуск `flutter run` ламається через відсутність хоста.
- Бізнес-логіка в composable або у віджетах (CLAUDE.md, README Flutter-модуля).
- Будь-який `:feature:*` залежить від іншого `:feature:*`.

## Обмеження

- Flutter споживається як AAR (`flutter build aar`); після змін у Dart — перезбірка.
- Хост: AGP 9.5 / Kotlin 2.5 / Hilt; лише стабільні AndroidX API.
- Один кешований `FlutterEngine` (`TodoFlutterEngine`, ID `kurs_todo`),
  точка входу `embeddedMain`; живе весь процес.
- `:feature:todo` — єдиний нативний модуль, що знає про Flutter і Pigeon.
- Тести: кожен новий ViewModel/репозиторій/міст у Kotlin — unit-тести (Turbine,
  coroutines-test, фейки). У Dart — тести на нові провайдери/репозиторії/сторінки;
  `flutter analyze` чистий.
- Малі коміти, після кожного кроку `./gradlew build test` + `flutter test`.

## Підходи до обміну даними (вибрано: Pigeon)

| Підхід | Плюси | Мінуси |
|---|---|---|
| «Голі» `MethodChannel` + `EventChannel` | механізм видно повністю, без кодогенерації | рядкові назви методів, ручний розбір `Map`, помилки лише в runtime |
| **Pigeon** (вибрано) | типізовані API з обох боків, помилки ловить компілятор; так роблять у продакшні; згенерований код читабельний і показує ті самі канали | крок генерації; згенерований `.kt` лежить у `:feature:todo` і оновлюється разом з AAR |
| Спільне сховище (файл/БД) | — | ненадійна синхронізація, обміну як такого не видно — відкинуто |

Користувач обрав **Pigeon**.

## Рішення

### Сплеш і прогрів (етап 0)

- Не окремий маршрут навігації, а **шар поверх `TodoRoute`**: окремий маршрут
  дав би дві анімації переходу, прибирання сплешу зі стеку і не закрив би
  проміжок до першого кадру Flutter. «Назад» під час завантаження просто
  повертає на курси.
- Важку частину запуску — у фон: `FlutterInjector.instance().flutterLoader()`
  `.startInitialization(ctx)` + `ensureInitializationCompleteAsync(...)`; лише
  потім `FlutterEngine(...)` на головному потоці (вже швидко) і
  `executeDartEntrypoint`. Зараз усе це синхронне й блокує UI.
- `TodoViewModel` (Hilt) зі станом `Loading` / `Ready`; прогрів — через
  інтерфейс (умовно `FlutterEngineWarmer`, `suspend fun warmUp()`), щоб
  ViewModel тестувався з фейком.
- `TodoScreen` = `Box`: `AndroidFragment` (коли `Ready`) + `TodoSplash` поверх,
  доки не прийшов `FlutterUiDisplayListener.onFlutterUiDisplayed()`
  (`engine.renderer.addIsDisplayingFlutterUiListener`); зникає з fade-out.
  Якщо engine уже теплий — сплеш теж показується до першого кадру (коротко).
- **Заміри:** логи з мітками часу (тег `KursTodoStartup`) для: старту прогріву,
  завершення `FlutterLoader`, створення engine, початку `embeddedMain`,
  відкриття Drift / завершення імпорту, `runApp`, першого кадру. З боку Dart
  — `debugPrint` зі `Stopwatch`/часом від старту. Результати замірів (debug і
  release) — у поясненні після етапу; на їх основі вирішуємо про подальші
  оптимізації (прогрів у простої, не чекати імпорт перед `runApp`, Drift → Room).

### Pigeon

- `pigeon` — `dev_dependency` у `flutter_todo`.
- Опис API: `flutter_todo/pigeons/host_api.dart` (не потрапляє в lib/AAR).
- Вихід Dart: `flutter_todo/lib/core/host/host_api.g.dart`.
- Вихід Kotlin: `feature/todo/src/main/kotlin/ua/bodikquri/kurs/feature/todo/bridge/HostApi.g.kt`,
  пакет `ua.bodikquri.kurs.feature.todo.bridge`.
- Згенеровані файли комітяться. Команда генерації документується в README/CLAUDE.md.
- API (форма; назви — на розсуд будівника):
  - `@HostApi` (Dart → Kotlin): `setThemeMode(mode)`, `setCurrencyFavorite(code, favorite)`,
    `@async refreshRates()` (кидає помилку → `PlatformException` у Dart).
  - Потік Kotlin → Dart зі станом хоста: тема + список валют. Бажано
    `@EventChannelApi` (Pigeon event channels); якщо для Kotlin це виявиться
    незручним — `@FlutterApi` з колбеком `onHostStateChanged(state)` плюс
    `@HostApi getHostState()` для початкового значення.
  - `@FlutterApi` (Kotlin → Dart): `openRoute(String location)`.
  - `@HostApi` (Dart → Kotlin): `logScreenView(String screenName)` — викликається
    з observer-а go_router; назви екранів стабільні, без параметрів (`TodoDetails`,
    а не `/todo/42`), як `screenNameOf` у хості.

### Kotlin (`:feature:todo`)

- Реалізація HostApi — окремий клас (умовно `TodoHostBridge`), `@Singleton` у Hilt,
  отримує `UserDataRepository`, `ExchangeRatesRepository` і `AnalyticsHelper`
  (тести — з `TestAnalyticsHelper`), має власний
  `CoroutineScope` рівня застосунку. Логіка (маппінг ThemeConfig ↔ Pigeon-enum,
  об'єднання курсів з обраними) — у класі моста, не в composable. Unit-тести з
  фейковими репозиторіями.
- Об'єднання «курси + обрані» дублюється в `:feature:todo` (не можна брати
  `GetRatesFeedUseCase` з `:feature:rates`). Мале дублювання прийнятне.
- `TodoFlutterEngine` реєструє міст (`setUp(binaryMessenger, …)`) **до**
  `executeDartEntrypoint`. Оскільки engine створюється не з Hilt, міст
  дістається через Hilt `@EntryPoint` (або engine-holder стає Hilt-синглтоном —
  на розсуд будівника).
- Тема хоста вже реагує на `UserDataRepository` (MainActivity) — змін не треба.

### Dart (`flutter_todo`)

- `MaterialApp.router` + `GoRouter`; `todo_tile` → `context.push('/todo/$id')`.
  AppBar списку: іконки «статистика», «категорії», «налаштування»; тема,
  «симуляція збоїв» і «видалити виконані» переїжджають у `/settings`.
- Шар доступу до хоста — через абстракції в domain, Riverpod-override у
  `embeddedMain`:
  - `SettingsRepository` для теми: у вбудованому режимі — реалізація на Pigeon
    (стрім від хоста + `setThemeMode`); в окремому — поточна на
    `shared_preferences`. `ThemeModeNotifier` стає реактивним (тема може
    змінитися ззовні).
  - Новий `HostCurrenciesRepository` (стрім валют, toggle, refresh) — лише у
    вбудованому режимі; в окремому розділи «Валюти» і «Оновити курси» в
    налаштуваннях **приховані**.
- `/settings`: тема (3 варіанти), «Обрані валюти» (список зі зірочками),
  кнопка «Оновити курси зараз» (з індикатором і SnackBar результату),
  «Симулювати збої запису», «Видалити виконані».
- `CategoryRepository`: `addCategory(name, colorValue)`, `deleteCategory(id)`;
  дубль назви (`unique`) → зрозуміле повідомлення через `UiMessage`.
- `openRoute` від хоста → `router.go(location)`.

### Навігація хоста і «Назад»

- `FlutterFragment` уже з `shouldAutomaticallyHandleOnBackPressed(true)`:
  поки у Flutter є куди повертатися — «Назад» обробляє Flutter, на корені —
  NavController. Перевірити на емуляторі з кількома Flutter-екранами.
- `TodoRoute` отримує необов'язковий параметр `flutterRoute: String?`.
  `TodoScreen` при вході з непорожнім `flutterRoute` викликає `openRoute`.
- Нативна точка входу для `/stats`: пункт «Статистика справ» на нативному
  екрані налаштувань (`:feature:settings` отримує колбек; `:app` зв'язує його з
  `navigateToTodo(flutterRoute = "/stats")`). *Рішення асистента, можна змінити.*
- Маршрути GoRouter **вкладені під `/`** (`/stats`, `/categories`, `/settings`,
  `/todo/:id` — діти кореня). Тож `go('/stats')` дає стек [список, статистика]:
  «Назад» → список → нативний екран. Embedded-кнопка `SystemNavigator.pop()`
  лишається тільки на корені (`TodoPage`); вкладені сторінки мають звичайну
  стрілку go_router. *Рішення асистента.*
- Стек Flutter між відкриттями **зберігається** (так поводиться кешований engine;
  наочно показує кешування). При відкритті з `flutterRoute` — `go(location)`
  замінює стек. *Рішення асистента.*
- Щоб не було «блимання» теми на першому кадрі, `embeddedMain` чекає
  початковий стан хоста перед `runApp`. Виклик `openRoute`, що прийшов до
  створення роутера, буферизується й виконується, щойно роутер готовий.
  *Рішення асистента.*

## Етапи (кожен — окремі коміти, з поясненням після кожного)

0. **Сплеш + асинхронний прогрів + заміри** (лише Kotlin, `:feature:todo`).
1. **Лише Flutter:** go_router, сторінки деталей / статистики / категорій /
   налаштувань (поки без хоста), тести, AAR, перевірка на емуляторі.
2. **Міст Pigeon:** визначення API, генерація, Kotlin-міст + тести, Dart-реалізації
   репозиторіїв + тести; тема, валюти, оновлення, аналітика екранів.
3. **Kotlin → Flutter:** `openRoute`, `TodoRoute(flutterRoute)`, пункт у нативних
   налаштуваннях.
4. Документація: CLAUDE.md, README (корінь і flutter_todo), команда генерації Pigeon.

## Залишено будівнику

- Точні назви класів/методів Pigeon, EventChannel vs FlutterApi-колбек.
- Отримання моста в engine: `@EntryPoint` чи Hilt-синглтон-holder.
- Палітра кольорів категорій, вигляд екрана статистики.
- Версії `go_router` і `pigeon` (останні стабільні, сумісні з Flutter 3.47).
