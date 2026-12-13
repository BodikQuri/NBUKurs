import 'package:drift/drift.dart';

import '../../../../core/database/app_database.dart';
import '../../domain/entities/category.dart';
import '../../domain/entities/priority.dart';
import '../../domain/entities/todo.dart';

/// Drift генерує `TodoRow` / `CategoryRow` — це і є "модель" data-шару
/// (раніше була ручна `TodoModel` з JSON). Мапимо їх у чисті domain-сутності.
extension TodoRowMapper on TodoRow {
  Todo toEntity() => Todo(
    id: id,
    title: title,
    createdAt: createdAt,
    isDone: isDone,
    priority: Priority.fromIndex(priority),
    categoryId: categoryId,
  );
}

extension TodoEntityMapper on Todo {
  /// `Companion` — "частковий" рядок для insert/update; `Value(...)` каже,
  /// що колонку треба записати (на відміну від `Value.absent()`).
  TodosCompanion toCompanion() => TodosCompanion(
    id: Value(id),
    title: Value(title),
    createdAt: Value(createdAt),
    isDone: Value(isDone),
    priority: Value(priority.index),
    categoryId: Value(categoryId),
  );
}

extension CategoryRowMapper on CategoryRow {
  Category toEntity() => Category(id: id, name: name, colorValue: colorValue);
}
