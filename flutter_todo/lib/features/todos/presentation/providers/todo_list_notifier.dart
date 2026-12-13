import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../../core/error/failures.dart';
import '../../../../core/ui/ui_message.dart';
import '../../domain/entities/priority.dart';
import '../../domain/entities/todo.dart';
import 'todo_di.dart';

/// 🎯 ФІЧА: `AsyncNotifierProvider` — головний стан застосунку.
///
/// Стан = `AsyncValue<List<Todo>>`, тобто один із трьох варіантів:
///   AsyncLoading | AsyncData(list) | AsyncError(e, st)
/// UI не потребує окремих `isLoading`/`error` полів — все вже в `AsyncValue`.
final todoListProvider = AsyncNotifierProvider<TodoListNotifier, List<Todo>>(
  TodoListNotifier.new,
  name: 'todoListProvider',
);

class TodoListNotifier extends AsyncNotifier<List<Todo>> {
  /// `build()` — "конструктор" стану. Викликається при першому читанні і
  /// щоразу, коли змінюється щось, що ми `watch`-имо, або викликано
  /// `ref.invalidate/refresh`. Те, що повертає Future, стає AsyncData.
  @override
  Future<List<Todo>> build() async {
    final todos = await ref.watch(getTodosProvider)();
    return _sorted(todos);
  }

  static List<Todo> _sorted(Iterable<Todo> todos) =>
      todos.toList()..sort((a, b) => b.createdAt.compareTo(a.createdAt));

  // ───────────────────────── Дії ─────────────────────────

  Future<void> add(
    String title, {
    Priority priority = Priority.normal,
    int? categoryId,
  }) async {
    final todo = Todo.create(title, priority: priority, categoryId: categoryId);
    if (todo.title.isEmpty) return;
    await _mutate(
      optimistic: (list) => _sorted([...list, todo]),
      persist: () => ref.read(addTodoProvider)(todo),
      errorText: 'Не вдалося додати',
    );
  }

  Future<void> toggle(String id) async {
    final todo = _find(id);
    if (todo == null) return;
    await _mutate(
      optimistic: (list) => [
        for (final t in list) t.id == id ? t.toggled() : t,
      ],
      persist: () => ref.read(toggleTodoProvider)(todo),
      errorText: 'Не вдалося оновити',
    );
  }

  /// Змінити будь-які поля тудушки (пріоритет, категорія…).
  /// `change` — чиста функція `Todo → Todo`, тож і оптимістичний стан, і запис
  /// у БД використовують ОДИН і той самий результат.
  Future<void> edit(String id, Todo Function(Todo) change) async {
    final todo = _find(id);
    if (todo == null) return;
    final updated = change(todo);
    if (updated == todo) return;
    await _mutate(
      optimistic: (list) => [for (final t in list) t.id == id ? updated : t],
      persist: () => ref.read(updateTodoProvider)(updated),
      errorText: 'Не вдалося зберегти зміни',
    );
  }

  Future<void> remove(String id) async {
    final todo = _find(id);
    if (todo == null) return;
    final ok = await _mutate(
      optimistic: (list) => list.where((t) => t.id != id).toList(),
      persist: () => ref.read(deleteTodoProvider)(id),
      errorText: 'Не вдалося видалити',
    );
    if (ok && ref.mounted) {
      // Undo: той самий Todo (з тим самим id і createdAt) повертається
      // на своє місце, бо список сортується за createdAt.
      ref
          .read(uiMessageProvider.notifier)
          .show(
            UiMessage(
              '«${todo.title}» видалено',
              actionLabel: 'Скасувати',
              onAction: () => restore(todo),
            ),
          );
    }
  }

  Future<void> restore(Todo todo) => _mutate(
    optimistic: (list) => _sorted([...list, todo]),
    persist: () => ref.read(addTodoProvider)(todo),
    errorText: 'Не вдалося відновити',
  );

  Future<void> clearCompleted() async {
    final count = state.value?.where((t) => t.isDone).length ?? 0;
    if (count == 0) return;
    final ok = await _mutate(
      optimistic: (list) => list.where((t) => !t.isDone).toList(),
      persist: () => ref.read(clearCompletedProvider)(),
      errorText: 'Не вдалося очистити',
    );
    if (ok && ref.mounted) {
      ref
          .read(uiMessageProvider.notifier)
          .show(UiMessage('Видалено виконаних: $count'));
    }
  }

  // ───────────────────────── Внутрішнє ─────────────────────────

  Todo? _find(String id) => state.value?.where((t) => t.id == id).firstOrNull;

  /// 🎯 ФІЧА: оптимістичне оновлення з відкатом.
  ///
  /// 1. Одразу кладемо в `state` очікуваний результат — UI реагує миттєво.
  /// 2. Пишемо у сховище (воно повільне — див. `latency` у datasource).
  /// 3. Якщо впало — `ref.invalidateSelf()` змушує `build()` перечитати
  ///    правду зі сховища, і UI "відкотиться" сам. Плюс показуємо snackbar.
  ///
  /// Повертає true, якщо запис вдався.
  Future<bool> _mutate({
    required List<Todo> Function(List<Todo> current) optimistic,
    required Future<void> Function() persist,
    required String errorText,
  }) async {
    final current = state.value;
    if (current == null) return false; // ще вантажиться або помилка

    state = AsyncData(optimistic(current));
    try {
      await persist();
      return true;
    } catch (e) {
      // 🎯 `ref.mounted` (Riverpod 3): після `await` провайдер міг бути
      // знищений/перебудований — тоді торкатись `ref` і `state` не можна.
      if (!ref.mounted) return false;
      final reason = e is Failure ? e.message : '$e';
      ref
          .read(uiMessageProvider.notifier)
          .show(UiMessage('$errorText: $reason', isError: true));
      ref.invalidateSelf();
      return false;
    }
  }
}
