import 'dart:convert';

import 'package:drift/drift.dart';
import 'package:flutter/foundation.dart';
import 'package:shared_preferences/shared_preferences.dart';

import '../../../../core/database/app_database.dart';

/// Міграція МІЖ СХОВИЩАМИ (не плутати зі схемними міграціями Drift!).
///
/// Раніше тудушки жили в SharedPreferences одним JSON-рядком під ключем
/// `todos_v1`. Drift-міграції цього не вирішують: вони змінюють схему БД, а
/// тут дані треба ПЕРЕНЕСТИ з іншого місця. Тому окремий одноразовий імпорт:
/// прочитати JSON → вставити в БД → видалити ключ (щоб не імпортувати вдруге).
class LegacyPrefsImporter {
  const LegacyPrefsImporter(this._prefs, this._db);

  static const legacyKey = 'todos_v1';

  final SharedPreferences _prefs;
  final AppDatabase _db;

  /// Повертає кількість імпортованих тудушок (0 — нічого імпортувати).
  Future<int> importIfNeeded() async {
    final raw = _prefs.getString(legacyKey);
    if (raw == null) return 0;

    final List<TodosCompanion> rows;
    try {
      rows = (jsonDecode(raw) as List<dynamic>).map((e) {
        final json = e as Map<String, dynamic>;
        return TodosCompanion.insert(
          id: json['id'] as String,
          title: json['title'] as String,
          createdAt: DateTime.parse(json['createdAt'] as String),
          isDone: Value(json['isDone'] as bool? ?? false),
          // priority / category_id не вказуємо → візьмуться значення за замовчуванням.
        );
      }).toList();
    } catch (e) {
      // Зіпсований JSON: НЕ видаляємо ключ, щоб нічого не втратити.
      debugPrint('LegacyPrefsImporter: не вдалося розібрати $legacyKey: $e');
      return 0;
    }

    // Атомарно: або всі, або жодної. insertOrIgnore — повторний запуск безпечний.
    await _db.batch(
      (b) => b.insertAll(_db.todos, rows, mode: InsertMode.insertOrIgnore),
    );
    await _prefs.remove(legacyKey);
    return rows.length;
  }
}
