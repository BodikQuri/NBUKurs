import 'dart:async';

import 'package:drift/drift.dart';

import '../../../../core/database/app_database.dart';
import '../../../../core/error/failures.dart';

abstract interface class TodoLocalDataSource {
  Future<List<TodoRow>> getAll();

  /// Вставити або замінити (використовується і для add, і для update, і для undo).
  Future<void> upsert(TodosCompanion todo);
  Future<void> delete(String id);
  Future<void> deleteCompleted();
}

/// Реалізація на Drift. Тут з'явились справжні SQL-запити замість
/// "прочитати весь JSON → змінити → записати весь JSON".
class TodoLocalDataSourceImpl implements TodoLocalDataSource {
  TodoLocalDataSourceImpl(
    this._db, {
    bool Function()? shouldFailWrites,
    this.latency = const Duration(milliseconds: 350),
  }) : _shouldFailWrites = shouldFailWrites ?? (() => false);

  final AppDatabase _db;

  /// Колбек, а не bool: значення перечитується на КОЖНОМУ записі.
  /// (В провайдері сюди передаємо `() => ref.read(...)`.)
  final bool Function() _shouldFailWrites;

  /// Штучна затримка, щоб було видно loading і оптимістичні оновлення.
  final Duration latency;

  @override
  Future<List<TodoRow>> getAll() => _guard(
    () => (_db.select(
      _db.todos,
    )..orderBy([(t) => OrderingTerm.desc(t.createdAt)])).get(),
  );

  @override
  Future<void> upsert(TodosCompanion todo) =>
      _write(() => _db.into(_db.todos).insertOnConflictUpdate(todo));

  @override
  Future<void> delete(String id) =>
      _write(() => (_db.delete(_db.todos)..where((t) => t.id.equals(id))).go());

  @override
  Future<void> deleteCompleted() => _write(
    () => (_db.delete(_db.todos)..where((t) => t.isDone.equals(true))).go(),
  );

  // ─────────── допоміжне ───────────

  Future<T> _write<T>(Future<T> Function() op) async {
    if (latency > Duration.zero) await Future<void>.delayed(latency);
    if (_shouldFailWrites()) {
      throw const CacheFailure('Симульований збій запису 💥');
    }
    return _guard(op);
  }

  /// Будь-яка помилка SQLite/Drift → наш доменний `CacheFailure`.
  Future<T> _guard<T>(Future<T> Function() op) async {
    try {
      return await op();
    } catch (e) {
      throw CacheFailure('Помилка бази даних: $e');
    }
  }
}
