import 'package:drift/drift.dart';
import 'package:drift_flutter/drift_flutter.dart';

import 'app_database.steps.dart';

part 'app_database.g.dart';

// ═══════════════════════════════════════════════════════════════════════════
//  ІСТОРІЯ СХЕМИ
//   v1  todos(id, title, is_done, created_at)
//   v2  + todos.priority            (addColumn + міграція ДАНИХ)
//   v3  + categories                (createTable)
//       + todos.category_id → FK    (addColumn з посиланням)
//
//  Як додати v4 — дивись README (розділ «Міграції Drift»).
// ═══════════════════════════════════════════════════════════════════════════

@DataClassName('TodoRow')
class Todos extends Table {
  TextColumn get id => text()();
  TextColumn get title => text()();
  BoolColumn get isDone => boolean().withDefault(const Constant(false))();
  DateTimeColumn get createdAt => dateTime()();

  /// v2: 0 = low, 1 = normal, 2 = high (див. domain `Priority`).
  IntColumn get priority => integer().withDefault(const Constant(1))();

  /// v3: nullable FK. Видалили категорію → у тудушок стає NULL.
  IntColumn get categoryId => integer().nullable().references(
    Categories,
    #id,
    onDelete: KeyAction.setNull,
  )();

  @override
  Set<Column> get primaryKey => {id};
}

/// v3
@DataClassName('CategoryRow')
class Categories extends Table {
  IntColumn get id => integer().autoIncrement()();
  TextColumn get name => text().withLength(min: 1, max: 40).unique()();
  IntColumn get colorValue => integer()();
}

@DriftDatabase(tables: [Todos, Categories])
class AppDatabase extends _$AppDatabase {
  AppDatabase([QueryExecutor? executor])
    : super(executor ?? driftDatabase(name: 'todo_app'));

  @override
  int get schemaVersion => 3;

  @override
  MigrationStrategy get migration => MigrationStrategy(
    // Свіжа установка: одразу створюємо ОСТАННЮ схему, кроки не виконуються.
    onCreate: (m) async {
      await m.createAll();
      await _seedCategories();
    },

    // Оновлення зі старої версії: `stepByStep` викликає лише потрібні кроки
    // по черзі (1→2, 2→3). Користувач з v1 пройде обидва.
    // Кожен крок працює зі СВОЇМ знімком схеми (`schema`), а не з поточним
    // кодом — тому старі міграції не ламаються, коли таблиці змінюються далі.
    onUpgrade: stepByStep(
      from1To2: (m, schema) async {
        await m.addColumn(schema.todos, schema.todos.priority);
        // Міграція ДАНИХ, а не лише структури: раніше «важливість» писали
        // в тексті, тож тудушки зі «!» стають високим пріоритетом.
        await customStatement(
          "UPDATE todos SET priority = 2 WHERE title LIKE '%!%'",
        );
      },
      from2To3: (m, schema) async {
        await m.createTable(schema.categories);
        await m.addColumn(schema.todos, schema.todos.categoryId);
        await _seedCategories();
      },
    ),

    beforeOpen: (details) async {
      // SQLite за замовчуванням ІГНОРУЄ foreign keys — вмикаємо на кожному відкритті.
      await customStatement('PRAGMA foreign_keys = ON');
    },
  );

  /// Початкові категорії. Через raw SQL, бо викликається і з міграції
  /// (де «поточних» таблиць може не бути в потрібній формі).
  Future<void> _seedCategories() async {
    const defaults = [
      ('Робота', 0xFF1E88E5),
      ('Дім', 0xFF43A047),
      ('Навчання', 0xFF8E24AA),
    ];
    for (final (name, color) in defaults) {
      await customStatement(
        'INSERT OR IGNORE INTO categories (name, color_value) VALUES (?, ?)',
        [name, color],
      );
    }
  }
}
