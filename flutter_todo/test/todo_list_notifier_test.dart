import 'package:drift/native.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:kurs_todo/core/database/app_database.dart';
import 'package:kurs_todo/core/ui/ui_message.dart';
import 'package:kurs_todo/features/todos/domain/entities/priority.dart';
import 'package:kurs_todo/features/todos/domain/entities/todo_filter.dart';
import 'package:kurs_todo/features/todos/domain/entities/todo_stats.dart';
import 'package:kurs_todo/features/todos/presentation/providers/todo_di.dart';
import 'package:kurs_todo/features/todos/presentation/providers/todo_list_notifier.dart';
import 'package:kurs_todo/features/todos/presentation/providers/todo_view_providers.dart';

import 'helpers/test_container.dart';

/// 🎯 Тестуємо логіку БЕЗ віджетів: `ProviderContainer` — це той самий
/// контейнер, що в `ProviderScope`, тільки без Flutter.
void main() {
  test('стартує порожнім', () async {
    final c = await makeContainer();
    expect(await c.read(todoListProvider.future), isEmpty);
  });

  test('add: зберігається в Drift і переживає "перезапуск"', () async {
    final db = AppDatabase(NativeDatabase.memory());
    addTearDown(db.close);
    final c = await makeContainer(db: db);
    await c.read(todoListProvider.future);

    await c
        .read(todoListProvider.notifier)
        .add('  Купити молоко ', priority: Priority.high, categoryId: 1);
    expect(c.read(todoListProvider).value!.single.title, 'Купити молоко');

    // Новий контейнер на ТІЙ САМІЙ БД ≈ перезапуск застосунку.
    final restarted = await makeContainer(db: db);
    final todo = (await restarted.read(todoListProvider.future)).single;
    expect(todo.title, 'Купити молоко');
    expect(todo.priority, Priority.high);
    expect(todo.categoryId, 1);
  });

  test('edit: змінює пріоритет і категорію, зберігає в БД', () async {
    final db = AppDatabase(NativeDatabase.memory());
    addTearDown(db.close);
    final c = await makeContainer(db: db);
    final notifier = c.read(todoListProvider.notifier);
    await c.read(todoListProvider.future);
    await notifier.add('X');
    final id = c.read(todoListProvider).value!.single.id;

    await notifier.edit(id, (t) => t.copyWith(priority: Priority.low));
    await notifier.edit(id, (t) => t.withCategory(2));

    final restarted = await makeContainer(db: db);
    final todo = (await restarted.read(todoListProvider.future)).single;
    expect(todo.priority, Priority.low);
    expect(todo.categoryId, 2);

    await notifier.edit(id, (t) => t.withCategory(null)); // і назад у null
    expect(c.read(todoListProvider).value!.single.categoryId, isNull);
  });

  test('toggle + stats + filteredTodos (derived-провайдери)', () async {
    final c = await makeContainer();
    final notifier = c.read(todoListProvider.notifier);
    await c.read(todoListProvider.future);

    await notifier.add('A');
    await Future<void>.delayed(const Duration(milliseconds: 2)); // різний id
    await notifier.add('B', categoryId: 1);

    final first = c.read(todoListProvider).value!.last; // 'A' (старіша)
    await notifier.toggle(first.id);

    expect(c.read(todoStatsProvider), const TodoStats(total: 2, done: 1));

    c.read(todoFilterProvider.notifier).set(TodoFilter.completed);
    expect(c.read(filteredTodosProvider).value!.map((t) => t.title), ['A']);

    c.read(todoFilterProvider.notifier).set(TodoFilter.all);
    c.read(searchQueryProvider.notifier).set('b');
    expect(c.read(filteredTodosProvider).value!.map((t) => t.title), ['B']);

    c.read(searchQueryProvider.notifier).set('');
    c.read(categoryFilterProvider.notifier).set(1);
    expect(c.read(filteredTodosProvider).value!.map((t) => t.title), ['B']);
  });

  test('categoriesProvider (StreamProvider над Drift) віддає засіяні категорії', () async {
    final c = await makeContainer();
    // 🎯 Riverpod 3 ставить провайдер на ПАУЗУ, коли в нього немає слухачів, а
    // `c.read` слухачем не є — стрім ніколи б не віддав значення. Тому `listen`
    // (у віджетах цю роль грає `ref.watch`).
    c.listen(categoriesProvider, (_, _) {});
    final names = (await c.read(categoriesProvider.future)).map((x) => x.name);
    expect(names, ['Робота', 'Дім', 'Навчання']);
  });

  test('збій запису: відкат до стану зі сховища + повідомлення', () async {
    final c = await makeContainer();
    // 🎯 `listen` у контейнері тримає провайдер живим і збирає значення.
    final messages = <UiMessage?>[];
    c.listen(uiMessageProvider, (_, next) => messages.add(next));

    final notifier = c.read(todoListProvider.notifier);
    await c.read(todoListProvider.future);

    c.read(simulateWriteFailureProvider.notifier).toggle(); // 💥
    await notifier.add('Не збережеться');

    // Після invalidateSelf build() перечитує БД, де нічого не з'явилось.
    expect(await c.read(todoListProvider.future), isEmpty);
    expect(messages.single!.isError, isTrue);
  });

  test('remove → undo повертає тудушку на місце', () async {
    final c = await makeContainer();
    UiMessage? last;
    c.listen(uiMessageProvider, (_, next) => last = next);
    final notifier = c.read(todoListProvider.notifier);
    await c.read(todoListProvider.future);

    await notifier.add('X');
    final todo = c.read(todoListProvider).value!.single;
    await notifier.remove(todo.id);
    expect(c.read(todoListProvider).value, isEmpty);

    last!.onAction!(); // натиснули "Скасувати" у snackbar
    await Future<void>.delayed(Duration.zero);
    expect(c.read(todoListProvider).value, [todo]);
  });

  test('todoByIdProvider (family) бачить лише свою тудушку', () async {
    final c = await makeContainer();
    final notifier = c.read(todoListProvider.notifier);
    await c.read(todoListProvider.future);
    await notifier.add('Моя');
    final id = c.read(todoListProvider).value!.single.id;

    // 🎯 autoDispose-провайдеру потрібен слухач, інакше його знищать між читаннями.
    final sub = c.listen(todoByIdProvider(id), (_, _) {});
    expect(sub.read()!.title, 'Моя');
    expect(c.read(todoByIdProvider('нема')), isNull);
  });
}
