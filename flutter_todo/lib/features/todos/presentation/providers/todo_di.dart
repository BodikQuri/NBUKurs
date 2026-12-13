import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../../core/providers/database_provider.dart';
import '../../../../core/providers/shared_preferences_provider.dart';
import '../../data/datasources/category_local_data_source.dart';
import '../../data/datasources/todo_local_data_source.dart';
import '../../data/legacy/legacy_prefs_importer.dart';
import '../../data/repositories/category_repository_impl.dart';
import '../../data/repositories/todo_repository_impl.dart';
import '../../domain/repositories/category_repository.dart';
import '../../domain/repositories/todo_repository.dart';
import '../../domain/usecases/todo_usecases.dart';

/// 🎯 ФІЧА: Riverpod як DI-контейнер (замість get_it).
///
/// Ланцюжок залежностей, кожна ланка — звичайний `Provider`:
///
///   appDatabaseProvider (Drift)
///        └─► todoDataSourceProvider
///                 └─► todoRepositoryProvider
///                          └─► *UseCaseProvider
///                                   └─► todoListProvider (Notifier)
///
/// `ref.watch` у тілі провайдера = "залежу від цього". Підмінимо будь-яку
/// ланку (наприклад, репозиторій на фейк у тесті) — усе, що нижче, перебудується.

/// 🎯 ФІЧА: звичайний `NotifierProvider<bool>` як перемикач для дебагу.
/// Якщо true — запис у сховище падає (щоб побачити відкат оптимістичних оновлень).
final simulateWriteFailureProvider =
    NotifierProvider<SimulateFailureNotifier, bool>(
      SimulateFailureNotifier.new,
      name: 'simulateWriteFailureProvider',
    );

class SimulateFailureNotifier extends Notifier<bool> {
  @override
  bool build() => false;

  void toggle() => state = !state;
}

final todoDataSourceProvider = Provider<TodoLocalDataSource>(
  (ref) => TodoLocalDataSourceImpl(
    ref.watch(appDatabaseProvider),
    // 🎯 `ref.read` усередині колбека: беремо АКТУАЛЬНЕ значення в момент
    // запису, але НЕ перестворюємо datasource при кожному перемиканні.
    // (Якби тут був `ref.watch(simulateWriteFailureProvider)` — datasource
    // і весь ланцюжок нижче перебудовувались би щоразу.)
    shouldFailWrites: () => ref.read(simulateWriteFailureProvider),
  ),
  name: 'todoDataSourceProvider',
);

final todoRepositoryProvider = Provider<TodoRepository>(
  (ref) => TodoRepositoryImpl(ref.watch(todoDataSourceProvider)),
  name: 'todoRepositoryProvider',
);

final categoryRepositoryProvider = Provider<CategoryRepository>(
  (ref) => CategoryRepositoryImpl(
    CategoryLocalDataSourceImpl(ref.watch(appDatabaseProvider)),
  ),
  name: 'categoryRepositoryProvider',
);

/// 🎯 ФІЧА: одноразова ініціалізація як `FutureProvider`.
/// Переносить старі дані з SharedPreferences у Drift. `main()` чекає на нього
/// ДО `runApp` (див. main.dart), тож UI вже бачить мігровані дані.
final legacyImportProvider = FutureProvider<int>(
  (ref) => LegacyPrefsImporter(
    ref.watch(sharedPreferencesProvider),
    ref.watch(appDatabaseProvider),
  ).importIfNeeded(),
  name: 'legacyImportProvider',
);

final getTodosProvider = Provider<GetTodos>(
  (ref) => GetTodos(ref.watch(todoRepositoryProvider)),
);
final addTodoProvider = Provider<AddTodo>(
  (ref) => AddTodo(ref.watch(todoRepositoryProvider)),
);
final toggleTodoProvider = Provider<ToggleTodo>(
  (ref) => ToggleTodo(ref.watch(todoRepositoryProvider)),
);
final updateTodoProvider = Provider<UpdateTodo>(
  (ref) => UpdateTodo(ref.watch(todoRepositoryProvider)),
);
final watchCategoriesProvider = Provider<WatchCategories>(
  (ref) => WatchCategories(ref.watch(categoryRepositoryProvider)),
);
final deleteTodoProvider = Provider<DeleteTodo>(
  (ref) => DeleteTodo(ref.watch(todoRepositoryProvider)),
);
final clearCompletedProvider = Provider<ClearCompleted>(
  (ref) => ClearCompleted(ref.watch(todoRepositoryProvider)),
);
