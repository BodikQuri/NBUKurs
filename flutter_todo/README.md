# Riverpod Todo (навчальний)

> **Flutter-модуль для Kurs (add-to-app).** Копія проєкту `some_testes`, перетворена
> на `flutter create -t module`. Відмінності від оригіналу:
> - немає `android/` та `ios/`: нативні проєкти генеруються в `.android/`, `.ios/` (не в git);
> - `pubspec.yaml` має секцію `module:` (`androidPackage: ua.bodikquri.kurs.todo`);
> - друга точка входу `embeddedMain()` у `main.dart` для запуску з Android-хоста;
> - `isEmbeddedProvider`: у хості в AppBar є кнопка «Назад» (`SystemNavigator.pop()`).
>
> Збірка для хоста: `flutter build aar --no-profile`. Окремо як раніше: `flutter run`.

Todo на **Riverpod 3** (без кодогенерації) + **Drift** (SQLite, зі схемними міграціями) +
**Clean Architecture**. SharedPreferences лишився лише для теми та для одноразового
імпорту старих даних.
У коді багато коментарів з позначкою `🎯 ФІЧА` — шукай їх по проєкту.

```
lib/
├── main.dart / app.dart
├── core/
│   ├── database/              # Drift: таблиці, AppDatabase, МІГРАЦІЇ (+ згенеровані steps)
│   └── ...                    # помилки, observer, годинник, snackbar-шина
└── features/
    ├── todos/
    │   ├── domain/            # чистий Dart: entities, контракт репозиторію, use cases
    │   ├── data/              # datasource (Drift-запити), mappers, repo impl, legacy-імпорт
    │   └── presentation/      # providers, pages, widgets
    └── settings/              # те саме, але для теми (мінімально)
```

Залежності йдуть лише всередину: `presentation → domain ← data`.
Domain не імпортує ні Flutter, ні Riverpod, ні Drift, ні SharedPreferences.

## Карта фіч Riverpod

| Фіча | Де дивитись |
|---|---|
| `Provider` як DI (замість get_it) | `todo_di.dart` |
| `ProviderScope` + `overrideWithValue` (async-ініціалізація) | `shared_preferences_provider.dart` |
| `ProviderContainer` + `UncontrolledProviderScope` (async-init ДО `runApp`) | `main.dart` |
| `ref.onDispose` для закриття ресурсів (БД) | `database_provider.dart` |
| `StreamProvider` поверх Drift `.watch()` | `categoriesProvider` у `todo_view_providers.dart` |
| `FutureProvider` як одноразова ініціалізація | `legacyImportProvider` у `todo_di.dart` |
| `AsyncNotifierProvider` | `todo_list_notifier.dart` |
| Оптимістичні оновлення + відкат через `ref.invalidateSelf()` | `TodoListNotifier._mutate` |
| `ref.mounted` після `await` (Riverpod 3) | `TodoListNotifier._mutate` |
| `NotifierProvider` (sync, заміна `StateProvider`) | `todo_view_providers.dart`, `theme_mode_notifier.dart` |
| Derived `Provider` з кількох `ref.watch` | `filteredTodosProvider`, `todoStatsProvider` |
| `AsyncValue.whenData` / `.when` / `.value` | `filteredTodosProvider`, `todo_list_view.dart` |
| `Provider.autoDispose.family` + `select` (в т.ч. nullable-аргумент) | `todoByIdProvider`, `categoryByIdProvider` |
| Scoped provider (override у піддереві) | `currentTodoProvider`, `todo_list_view.dart`, `todo_tile.dart` |
| `StreamProvider.autoDispose` | `clock_provider.dart` |
| `FutureProvider.autoDispose` + `ref.onDispose` | `idea_provider.dart` |
| `ref.listen` (side-effect-и) + `listen` з `select` | `todo_page.dart` |
| Провайдер як шина подій UI | `core/ui/ui_message.dart` |
| `ref.read` у колбеку vs `ref.watch` у `build` | `todo_di.dart` (datasource), `add_todo_field.dart` |
| `ref.invalidate` / `ref.refresh(.future)` | `todo_list_view.dart`, `add_todo_field.dart` |
| `ConsumerWidget` / `ConsumerStatefulWidget` / "острівець" | `filter_bar.dart` / `add_todo_field.dart` / `_RelativeTime` у `todo_tile.dart` |
| `ProviderObserver` | `app_provider_observer.dart` (дивись консоль!) |
| Value-equality (`==`) як умова ефективних `select`/`watch` | `Todo`, `TodoStats` |
| Тести: `ProviderContainer`, in-memory Drift, фейкові репозиторії через `override`, `listen` для паузованих провайдерів | `test/` |

## Міграції Drift

Історія схеми (коментар зверху [app_database.dart](lib/core/database/app_database.dart)):

| Версія | Зміна | Тип міграції |
|---|---|---|
| v1 | `todos(id, title, is_done, created_at)` | — |
| v2 | `todos.priority` | `addColumn` **+ міграція даних** (`UPDATE … WHERE title LIKE '%!%'`) |
| v3 | таблиця `categories`, `todos.category_id` (FK) | `createTable` + `addColumn` + засів даних |

**Як це влаштовано**

- `onCreate` — чиста установка: одразу створює ОСТАННЮ схему (`createAll`), кроки не виконуються.
- `onUpgrade: stepByStep(from1To2, from2To3)` — оновлення: виконуються лише потрібні кроки по черзі.
  Користувач з v1 пройде обидва.
- Кожен крок отримує `schema` — знімок схеми САМЕ тієї версії
  ([app_database.steps.dart](lib/core/database/app_database.steps.dart), генерується).
  Тому старі міграції не ламаються, коли таблиці змінюються далі.
- `drift_schemas/` — JSON-знімки кожної версії. **Комітити в git**: за ними генеруються кроки й тести.
- `beforeOpen` вмикає `PRAGMA foreign_keys` (SQLite за замовчуванням їх ігнорує).
- Окрема історія: **перенос зі SharedPreferences у Drift**
  ([legacy_prefs_importer.dart](lib/features/todos/data/legacy/legacy_prefs_importer.dart)).
  Це НЕ схемна міграція, а одноразове переселення даних між сховищами.

**Як додати v4** (приклад: колонка `note` у `todos`)

1. Змінити таблицю в `app_database.dart`: `TextColumn get note => text().nullable()();`
2. Підняти `schemaVersion` до `4`.
3. `dart run build_runner build` — оновить `.g.dart`.
4. `dart run drift_dev make-migrations` — зніме `drift_schema_v4.json`, додасть `from3To4` у steps і згенерує схему для тестів.
5. Дописати `from3To4: (m, schema) async { await m.addColumn(schema.todos, schema.todos.note); }` у `stepByStep`.
6. `flutter test test/drift` — структурні тести згенеровані самі; тест на ДАНІ допиши за зразком
   [migration_data_test.dart](test/drift/app_database/migration_data_test.dart).

> Підступ, на якому легко спіткнутись: «стару» БД у тесті відкривай згенерованим `DatabaseAtV1`,
> а не `AppDatabase` — інакше `AppDatabase` на першому ж запиті сам домігрує файл до нової версії
> ще ДО того, як ти вставиш старі дані.

## Що спробувати руками

1. Додай кілька тудушок, відміть, змахни вліво — з'явиться «Скасувати» (undo).
2. Натисни 🐞 (збій запису) і додай тудушку: вона з'явиться й зникне (оптимістичне оновлення → відкат).
3. Довге натискання на тудушку — шит через `todoByIdProvider(id)`; клацай там перемикач і дивись на список.
4. Закрий і запусти застосунок знову — дані й тема збереглись (тепер у SQLite).
   Обери пріоритет/категорію при додаванні, потім довге натискання → змінюй їх у шиті й дивись на список.
5. Тримай відкритою консоль: `ProviderObserver` друкує `add / update / dispose / fail` для кожного провайдера.

## Запуск

```
flutter pub get
dart run build_runner build   # перегенерує *.g.dart для Drift (після зміни таблиць)
flutter run
flutter test
```
