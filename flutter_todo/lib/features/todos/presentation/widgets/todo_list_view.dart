import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../providers/todo_list_notifier.dart';
import '../providers/todo_view_providers.dart';
import 'todo_tile.dart';

class TodoListView extends ConsumerWidget {
  const TodoListView({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final todos = ref.watch(filteredTodosProvider);

    // 🎯 ФІЧА: `AsyncValue.when` — обов'язково обробляєш усі три стани.
    // За замовчуванням при refresh/invalidate (`skipLoadingOnRefresh`) `when`
    // продовжує показувати СТАРІ дані замість спінера — тому відкат не блимає.
    return RefreshIndicator(
      // 🎯 `ref.refresh(provider.future)` — перезапустити build() і дочекатись.
      onRefresh: () => ref.refresh(todoListProvider.future),
      child: todos.when(
        loading: () => const Center(child: CircularProgressIndicator()),
        error: (error, _) => ListView(
          children: [
            const SizedBox(height: 80),
            Center(child: Text('Помилка: $error')),
            Center(
              child: TextButton(
                // 🎯 `ref.invalidate` — "позначити застарілим": build() запуститься знову.
                onPressed: () => ref.invalidate(todoListProvider),
                child: const Text('Спробувати знову'),
              ),
            ),
          ],
        ),
        data: (list) {
          if (list.isEmpty) {
            return ListView(
              children: const [
                SizedBox(height: 80),
                Center(child: Text('Тут порожньо ✨')),
              ],
            );
          }
          return ListView.builder(
            itemCount: list.length,
            itemBuilder: (context, i) {
              final todo = list[i];
              // 🎯 Scoped override: у цьому піддереві currentTodoProvider == todo.
              return ProviderScope(
                key: ValueKey(todo.id),
                overrides: [currentTodoProvider.overrideWithValue(todo)],
                child: const TodoTile(),
              );
            },
          );
        },
      ),
    );
  }
}
