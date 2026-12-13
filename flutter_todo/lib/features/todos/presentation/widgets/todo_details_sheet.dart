import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../providers/todo_list_notifier.dart';
import '../providers/todo_view_providers.dart';
import 'category_dropdown.dart';
import 'priority_selector.dart';

void showTodoDetails(BuildContext context, String id) {
  showModalBottomSheet<void>(
    context: context,
    // Шит живе в окремому Route, але `ProviderScope` — вище по дереву
    // (в корені), тож `ref` у ньому працює без жодних додаткових налаштувань.
    builder: (_) => TodoDetailsSheet(id: id),
  );
}

/// 🎯 ФІЧА: використання family-провайдера `todoByIdProvider(id)`.
/// Тицяй чекбокс у шиті — основний список оновлюється теж, і навпаки: це
/// один і той самий стан, просто два вікна на нього.
class TodoDetailsSheet extends ConsumerWidget {
  const TodoDetailsSheet({required this.id, super.key});
  final String id;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final todo = ref.watch(todoByIdProvider(id));

    // Тудушку видалили, поки шит був відкритий.
    if (todo == null) {
      return const SizedBox(
        height: 120,
        child: Center(child: Text('Тудушку видалено')),
      );
    }

    return Padding(
      padding: const EdgeInsets.all(24),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(todo.title, style: Theme.of(context).textTheme.titleLarge),
          const SizedBox(height: 8),
          Text('id: ${todo.id}'),
          Text('створено: ${todo.createdAt}'),
          SwitchListTile(
            contentPadding: EdgeInsets.zero,
            title: const Text('Виконано'),
            value: todo.isDone,
            onChanged: (_) => ref.read(todoListProvider.notifier).toggle(id),
          ),
          const SizedBox(height: 8),
          PrioritySelector(
            value: todo.priority,
            onChanged: (p) => ref
                .read(todoListProvider.notifier)
                .edit(id, (t) => t.copyWith(priority: p)),
          ),
          CategoryDropdown(
            value: todo.categoryId,
            onChanged: (c) => ref
                .read(todoListProvider.notifier)
                .edit(id, (t) => t.withCategory(c)),
          ),
        ],
      ),
    );
  }
}
