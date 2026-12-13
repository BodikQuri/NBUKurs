import 'package:drift/drift.dart';
import 'package:drift/native.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_riverpod/misc.dart' show Override;
import 'package:flutter_test/flutter_test.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:kurs_todo/core/database/app_database.dart';
import 'package:kurs_todo/core/providers/database_provider.dart';
import 'package:kurs_todo/core/providers/shared_preferences_provider.dart';
import 'package:kurs_todo/features/todos/data/datasources/todo_local_data_source.dart';
import 'package:kurs_todo/features/todos/presentation/providers/todo_di.dart';

/// 🎯 Усі тести ходять у НАСПРАВДІШНЮ SQLite, але в пам'яті — швидко й без файлів.
/// Підміна робиться двома `override`: БД і datasource (без штучної затримки).
List<Override> testOverrides(
  SharedPreferences prefs,
  AppDatabase db, {
  Duration latency = Duration.zero,
}) => [
  sharedPreferencesProvider.overrideWithValue(prefs),
  appDatabaseProvider.overrideWithValue(db),
  todoDataSourceProvider.overrideWith(
    (ref) => TodoLocalDataSourceImpl(
      db,
      latency: latency,
      shouldFailWrites: () => ref.read(simulateWriteFailureProvider),
    ),
  ),
];

Future<ProviderContainer> makeContainer({
  AppDatabase? db,
  Map<String, Object> prefsValues = const {},
}) async {
  driftRuntimeOptions.dontWarnAboutMultipleDatabases = true;
  SharedPreferences.setMockInitialValues(prefsValues);
  final prefs = await SharedPreferences.getInstance();
  final database = db ?? AppDatabase(NativeDatabase.memory());
  // tearDown виконуються у зворотному порядку: контейнер → потім БД.
  if (db == null) addTearDown(database.close);
  final container = ProviderContainer(
    overrides: testOverrides(prefs, database),
  );
  addTearDown(container.dispose);
  return container;
}
