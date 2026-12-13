import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../domain/entities/category.dart';
import '../../domain/entities/todo.dart';
import '../../domain/entities/todo_filter.dart';
import '../../domain/entities/todo_stats.dart';
import 'todo_di.dart';
import 'todo_list_notifier.dart';

// ───────────────────────── Простий стан UI (Notifier) ─────────────────────────

/// 🎯 ФІЧА: звичайний sync `NotifierProvider` для дрібного UI-стану.
/// (У Riverpod 3 це замінює старий `StateProvider`.)
final todoFilterProvider = NotifierProvider<TodoFilterNotifier, TodoFilter>(
  TodoFilterNotifier.new,
  name: 'todoFilterProvider',
);

class TodoFilterNotifier extends Notifier<TodoFilter> {
  @override
  TodoFilter build() => TodoFilter.all;

  void set(TodoFilter filter) => state = filter;
}

final searchQueryProvider = NotifierProvider<SearchQueryNotifier, String>(
  SearchQueryNotifier.new,
  name: 'searchQueryProvider',
);

class SearchQueryNotifier extends Notifier<String> {
  @override
  String build() => '';

  void set(String query) => state = query;
}

/// Вибрана категорія для фільтра (null = усі).
final categoryFilterProvider = NotifierProvider<CategoryFilterNotifier, int?>(
  CategoryFilterNotifier.new,
  name: 'categoryFilterProvider',
);

class CategoryFilterNotifier extends Notifier<int?> {
  @override
  int? build() => null;

  void set(int? categoryId) => state = categoryId;
}

// ───────────────────────── Drift + Riverpod: Stream ─────────────────────────

/// 🎯 ФІЧА: `StreamProvider` поверх Drift `.watch()`.
///
/// Drift сам надсилає новий список при зміні таблиці `categories`, а
/// StreamProvider перетворює це на `AsyncValue<List<Category>>`. Жодного
/// ручного оновлення — додай категорію в БД і UI оновиться.
final categoriesProvider = StreamProvider<List<Category>>(
  (ref) => ref.watch(watchCategoriesProvider)(),
  name: 'categoriesProvider',
);

/// 🎯 `family` з nullable-аргументом + `select`: плитка питає свою категорію
/// за id і перебудовується лише коли ЦЯ категорія змінилась.
final categoryByIdProvider = Provider.autoDispose.family<Category?, int?>((
  ref,
  id,
) {
  if (id == null) return null;
  return ref.watch(
    categoriesProvider.select(
      (async) => async.value?.where((c) => c.id == id).firstOrNull,
    ),
  );
}, name: 'categoryByIdProvider');

// ───────────────────────── Похідний стан (Provider) ─────────────────────────

/// 🎯 ФІЧА: derived `Provider` — комбінує кілька інших провайдерів.
///
/// Тут `ref.watch` на чотирьох джерелах: список, фільтр, пошук, категорія. Змінилось будь-що —
/// перерахується. Ніякого ручного `notifyListeners`.
///
/// Тип результату — `AsyncValue<List<Todo>>`: `whenData` мапить дані, зберігаючи
/// loading/error як є. Так UI далі може викликати `.when(...)`.
final filteredTodosProvider = Provider<AsyncValue<List<Todo>>>((ref) {
  final filter = ref.watch(todoFilterProvider);
  final query = ref.watch(searchQueryProvider).trim().toLowerCase();
  final categoryId = ref.watch(categoryFilterProvider);

  return ref
      .watch(todoListProvider)
      .whenData(
        (todos) => todos
            .where(
              (t) =>
                  filter.matches(t) &&
                  (categoryId == null || t.categoryId == categoryId) &&
                  (query.isEmpty || t.title.toLowerCase().contains(query)),
            )
            .toList(),
      );
}, name: 'filteredTodosProvider');

/// 🎯 ФІЧА: `Provider`, що повертає value-об'єкт з `==`.
/// Якщо ви змінили лише назву тудушки — `TodoStats` лишиться рівним
/// попередньому, і слухачі (заголовок, чіпи) НЕ перебудуються.
final todoStatsProvider = Provider<TodoStats>((ref) {
  final todos = ref.watch(todoListProvider).value;
  if (todos == null) return TodoStats.empty;
  return TodoStats(
    total: todos.length,
    done: todos.where((t) => t.isDone).length,
  );
}, name: 'todoStatsProvider');

// ───────────────────────── Family та scoped ─────────────────────────

/// 🎯 ФІЧА: `Provider.autoDispose.family` + `select`.
///
/// `family` = провайдер з параметром (тут — `id`). Для кожного id свій екземпляр.
/// `select` = "підпишись лише на шматок стану": провайдер перераховується, лише
/// якщо ЦЯ тудушка змінилась (завдяки `==` в `Todo`), а не весь список.
/// `autoDispose` = екземпляр зникає, коли на нього ніхто не дивиться.
final todoByIdProvider = Provider.autoDispose.family<Todo?, String>(
  (ref, id) => ref.watch(
    todoListProvider.select(
      (async) => async.value?.where((t) => t.id == id).firstOrNull,
    ),
  ),
  name: 'todoByIdProvider',
);

/// 🎯 ФІЧА: scoped provider (override у піддереві).
///
/// За замовчуванням кидає помилку — він НЕ має значення "глобально".
/// У списку кожен елемент обгорнутий у `ProviderScope(overrides: [...])`,
/// і всередині `TodoTile` провайдер повертає саме "свою" тудушку.
/// Плюс: не треба прокидати `todo` через конструктори вглиб віджетів.
final currentTodoProvider = Provider<Todo>(
  (ref) =>
      throw UnimplementedError('currentTodoProvider має бути перевизначений'),
  dependencies: const [],
  name: 'currentTodoProvider',
);
