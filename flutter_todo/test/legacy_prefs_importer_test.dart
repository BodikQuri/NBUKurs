import 'package:drift/native.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:kurs_todo/core/database/app_database.dart';
import 'package:kurs_todo/features/todos/data/legacy/legacy_prefs_importer.dart';
import 'package:kurs_todo/features/todos/presentation/providers/todo_di.dart';
import 'package:kurs_todo/features/todos/presentation/providers/todo_list_notifier.dart';

import 'helpers/test_container.dart';

/// Старий формат (до Drift): весь список одним JSON-рядком у SharedPreferences.
const _legacyJson =
    '[{"id":"1","title":"Стара тудушка!","isDone":true,'
    '"createdAt":"2024-01-01T10:00:00.000"},'
    '{"id":"2","title":"Друга","isDone":false,'
    '"createdAt":"2024-01-02T10:00:00.000"}]';

void main() {
  test('переносить JSON з SharedPreferences у Drift і видаляє ключ', () async {
    SharedPreferences.setMockInitialValues({
      LegacyPrefsImporter.legacyKey: _legacyJson,
    });
    final prefs = await SharedPreferences.getInstance();
    final db = AppDatabase(NativeDatabase.memory());
    addTearDown(db.close);
    final importer = LegacyPrefsImporter(prefs, db);

    expect(await importer.importIfNeeded(), 2);
    expect(prefs.containsKey(LegacyPrefsImporter.legacyKey), isFalse);

    final rows = await db.select(db.todos).get();
    expect(
      rows.map((r) => r.title),
      unorderedEquals(['Стара тудушка!', 'Друга']),
    );
    expect(rows.firstWhere((r) => r.id == '1').isDone, isTrue);
    expect(rows.every((r) => r.priority == 1), isTrue, reason: 'default');

    // Другий запуск — вже нічого імпортувати.
    expect(await importer.importIfNeeded(), 0);
    expect(await db.select(db.todos).get(), hasLength(2));
  });

  test('зіпсований JSON: нічого не імпортується, ключ ЛИШАЄТЬСЯ', () async {
    SharedPreferences.setMockInitialValues({
      LegacyPrefsImporter.legacyKey: '{ це не json',
    });
    final prefs = await SharedPreferences.getInstance();
    final db = AppDatabase(NativeDatabase.memory());
    addTearDown(db.close);

    expect(await LegacyPrefsImporter(prefs, db).importIfNeeded(), 0);
    expect(prefs.containsKey(LegacyPrefsImporter.legacyKey), isTrue);
    expect(await db.select(db.todos).get(), isEmpty);
  });

  test('через провайдер: після імпорту todoListProvider бачить дані', () async {
    final c = await makeContainer(
      prefsValues: {LegacyPrefsImporter.legacyKey: _legacyJson},
    );
    expect(await c.read(legacyImportProvider.future), 2);
    final todos = await c.read(todoListProvider.future);
    expect(todos.map((t) => t.id), ['2', '1']); // нові зверху
  });
}
