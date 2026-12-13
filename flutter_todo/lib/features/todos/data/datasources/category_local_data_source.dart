import 'package:drift/drift.dart';

import '../../../../core/database/app_database.dart';

abstract interface class CategoryLocalDataSource {
  Stream<List<CategoryRow>> watchAll();
}

class CategoryLocalDataSourceImpl implements CategoryLocalDataSource {
  const CategoryLocalDataSourceImpl(this._db);
  final AppDatabase _db;

  /// 🎯 `.watch()` замість `.get()` — Drift повторно виконає запит і надішле
  /// новий список щоразу, коли змінюється таблиця `categories`.
  @override
  Stream<List<CategoryRow>> watchAll() => (_db.select(
    _db.categories,
  )..orderBy([(c) => OrderingTerm.asc(c.id)])).watch();
}
