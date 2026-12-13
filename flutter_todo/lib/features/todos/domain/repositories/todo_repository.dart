import '../entities/todo.dart';

/// Контракт репозиторію живе в domain. Реалізація — в data.
/// Domain нічого не знає про SharedPreferences.
abstract interface class TodoRepository {
  Future<List<Todo>> getTodos();
  Future<void> addTodo(Todo todo);
  Future<void> updateTodo(Todo todo);
  Future<void> removeTodo(String id);
  Future<void> clearCompleted();
}
