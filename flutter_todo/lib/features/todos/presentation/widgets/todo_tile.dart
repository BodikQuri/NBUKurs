import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../../core/providers/clock_provider.dart';
import '../../domain/entities/priority.dart';
import '../providers/todo_list_notifier.dart';
import '../providers/todo_view_providers.dart';
import '../utils/format_ago.dart';
import 'priority_selector.dart';
import 'todo_details_sheet.dart';

/// Елемент списку. Бере свою тудушку зі scoped-провайдера `currentTodoProvider`
/// (його перевизначає `TodoListView`), тому конструктор — `const` і без параметрів.
class TodoTile extends ConsumerWidget {
  const TodoTile({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final todo = ref.watch(currentTodoProvider);
    final notifier = ref.read(todoListProvider.notifier);

    return Dismissible(
      key: ValueKey(todo.id),
      direction: DismissDirection.endToStart,
      background: Container(
        color: Theme.of(context).colorScheme.errorContainer,
        alignment: Alignment.centerRight,
        padding: const EdgeInsets.only(right: 24),
        child: const Icon(Icons.delete_outline),
      ),
      onDismissed: (_) => notifier.remove(todo.id),
      child: ListTile(
        onTap: () => notifier.toggle(todo.id),
        onLongPress: () => showTodoDetails(context, todo.id),
        leading: Checkbox(
          value: todo.isDone,
          onChanged: (_) => notifier.toggle(todo.id),
        ),
        title: Text(
          todo.title,
          style: todo.isDone
              ? TextStyle(
                  decoration: TextDecoration.lineThrough,
                  color: Theme.of(context).disabledColor,
                )
              : null,
        ),
        subtitle: Row(
          children: [
            _RelativeTime(createdAt: todo.createdAt),
            const SizedBox(width: 12),
            Flexible(child: _CategoryLabel(categoryId: todo.categoryId)),
          ],
        ),
        trailing: todo.priority == Priority.normal
            ? null
            : Icon(
                priorityIcon(todo.priority),
                color: todo.priority == Priority.high
                    ? Theme.of(context).colorScheme.error
                    : Theme.of(context).disabledColor,
              ),
      ),
    );
  }
}

/// 🎯 ФІЧА: маленький `Consumer` — "острівець" перебудови.
/// Годинник тікає кожні 30с, і перебудовується ЛИШЕ цей Text, а не вся плитка.
class _RelativeTime extends ConsumerWidget {
  const _RelativeTime({required this.createdAt});
  final DateTime createdAt;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    // `.value` у StreamProvider = останнє значення стріму (або null до першого).
    final now = ref.watch(clockProvider).value ?? DateTime.now();
    return Text(formatAgo(createdAt, now));
  }
}

/// Ще один "острівець": питає свою категорію через `family` + `select`,
/// тож перебудовується лише коли змінилась САМЕ ця категорія.
class _CategoryLabel extends ConsumerWidget {
  const _CategoryLabel({required this.categoryId});
  final int? categoryId;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final category = ref.watch(categoryByIdProvider(categoryId));
    if (category == null) return const SizedBox.shrink();
    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        Icon(Icons.circle, size: 10, color: Color(category.colorValue)),
        const SizedBox(width: 4),
        Flexible(child: Text(category.name, overflow: TextOverflow.ellipsis)),
      ],
    );
  }
}
