import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../database/app_database.dart';

/// 🎯 ФІЧА: `ref.onDispose` для закриття ресурсів.
///
/// Провайдер створює БД і реєструє, як її закрити, коли контейнер знищується.
/// Тести підміняють його на in-memory БД: `appDatabaseProvider.overrideWith(...)`.
final appDatabaseProvider = Provider<AppDatabase>((ref) {
  final db = AppDatabase();
  ref.onDispose(db.close);
  return db;
}, name: 'appDatabaseProvider');
