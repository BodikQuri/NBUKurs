import 'dart:async';

import 'package:kurs_todo/features/todos/domain/entities/category.dart';
import 'package:kurs_todo/features/todos/domain/entities/todo.dart';
import 'package:kurs_todo/features/todos/domain/repositories/category_repository.dart';
import 'package:kurs_todo/features/todos/domain/repositories/todo_repository.dart';

/// 🎯 Clean Architecture окупається: UI-тест не знає ні про Drift, ні про SQL —
/// підставляємо фейки через `todoRepositoryProvider.overrideWithValue(...)`.
class FakeTodoRepository implements TodoRepository {
  final _todos = <String, Todo>{};

  @override
  Future<List<Todo>> getTodos() async => _todos.values.toList();

  @override
  Future<void> addTodo(Todo todo) async => _todos[todo.id] = todo;

  @override
  Future<void> updateTodo(Todo todo) async => _todos[todo.id] = todo;

  @override
  Future<void> removeTodo(String id) async => _todos.remove(id);

  @override
  Future<void> clearCompleted() async => _todos.removeWhere((_, t) => t.isDone);
}

class FakeCategoryRepository implements CategoryRepository {
  static const work = Category(id: 1, name: 'Робота', colorValue: 0xFF1E88E5);
  static const home = Category(id: 2, name: 'Дім', colorValue: 0xFF43A047);

  @override
  Stream<List<Category>> watchCategories() => Stream.value(const [work, home]);
}
