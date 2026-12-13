import 'package:drift/drift.dart' hide isNull, isNotNull;
import 'package:drift/native.dart';
import 'package:drift_dev/api/migrations_native.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:kurs_todo/core/database/app_database.dart';

import 'generated/schema.dart';
import 'generated/schema_v1.dart' as v1;
import 'generated/schema_v2.dart' as v2;

/// Перевірка ДАНИХ при міграції: структура може бути правильною, а дані — зіпсовані.
///
/// Схема: `verifier.schemaAt(N)` створює БД рівно такою, якою вона була у версії N.
/// Ми кладемо в неї «старі» дані сирим SQL (бо поточний код цих колонок/таблиць
/// може вже не мати), закриваємо, відкриваємо тим самим файлом ПОТОЧНИМ
/// `AppDatabase` і дивимось, що з даними стало.
void main() {
  driftRuntimeOptions.dontWarnAboutMultipleDatabases = true;
  late SchemaVerifier verifier;

  setUpAll(() => verifier = SchemaVerifier(GeneratedHelper()));

  test(
    'v1 → v3: дані збережено, «!» → високий пріоритет, категорії засіяно',
    () async {
      final schema = await verifier.schemaAt(1);
      // ВАЖЛИВО: «стару» БД відкриваємо згенерованим DatabaseAtV1, а не AppDatabase.
      // AppDatabase знає схему v3 і при першому ж запиті сам домігрував би файл
      // ДО того, як ми вставимо «старі» дані.
      final oldDb = v1.DatabaseAtV1(schema.newConnection());
      // v1 не знає про priority/category_id.
      await oldDb.customStatement(
        "INSERT INTO todos (id, title, is_done, created_at) VALUES "
        "('a', 'Здати звіт!', 0, 1700000000), "
        "('b', 'Купити молоко', 1, 1700000100)",
      );
      await oldDb.close();

      final db = AppDatabase(schema.newConnection());
      await verifier.migrateAndValidate(db, 3);

      final todos = {for (final t in await db.select(db.todos).get()) t.id: t};
      expect(todos, hasLength(2));
      expect(todos['a']!.priority, 2, reason: 'title містить «!»');
      expect(todos['b']!.priority, 1, reason: 'значення за замовчуванням');
      expect(todos['b']!.isDone, isTrue, reason: 'старі дані не зіпсовані');
      expect(todos['a']!.categoryId, isNull);

      final names = (await db.select(db.categories).get()).map((c) => c.name);
      expect(names, unorderedEquals(['Робота', 'Дім', 'Навчання']));
      await db.close();
    },
  );

  test('v2 → v3: пріоритети не чіпаємо, FK працює (SET NULL)', () async {
    final schema = await verifier.schemaAt(2);
    final oldDb = v2.DatabaseAtV2(schema.newConnection());
    await oldDb.customStatement(
      "INSERT INTO todos (id, title, is_done, created_at, priority) "
      "VALUES ('a', 'Без знаку оклику', 0, 1700000000, 0)",
    );
    await oldDb.close();

    final db = AppDatabase(schema.newConnection());
    await verifier.migrateAndValidate(db, 3);

    // Пріоритет 0 (low) лишився — крок 1→2 до цього користувача не застосовувався.
    expect((await db.select(db.todos).getSingle()).priority, 0);

    // Прив'язуємо до категорії, видаляємо категорію → category_id стає NULL.
    final cat = await (db.select(db.categories)..limit(1)).getSingle();
    await db.customStatement('UPDATE todos SET category_id = ? WHERE id = ?', [
      cat.id,
      'a',
    ]);
    expect((await db.select(db.todos).getSingle()).categoryId, cat.id);
    await (db.delete(db.categories)..where((c) => c.id.equals(cat.id))).go();
    expect((await db.select(db.todos).getSingle()).categoryId, isNull);
    await db.close();
  });

  test('свіжа установка (onCreate): остання схема + категорії', () async {
    final db = AppDatabase(NativeDatabase.memory());
    expect(await db.select(db.todos).get(), isEmpty);
    expect(await db.select(db.categories).get(), hasLength(3));
    await db.close();
  });
}
