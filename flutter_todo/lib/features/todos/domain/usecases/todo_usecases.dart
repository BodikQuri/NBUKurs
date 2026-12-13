import '../entities/todo.dart';
import '../entities/category.dart';
import '../repositories/category_repository.dart';
import '../repositories/todo_repository.dart';

/// Use case-и: по одному "дієслову" бізнес-логіки. Тут вони тонкі, але саме
/// сюди потрапила б валідація/правила, якби вони з'явились.
/// `call()` дозволяє викликати об'єкт як функцію: `addTodo(todo)`.

class GetTodos {
  const GetTodos(this._repo);
  final TodoRepository _repo;

  Future<List<Todo>> call() => _repo.getTodos();
}

class AddTodo {
  const AddTodo(this._repo);
  final TodoRepository _repo;

  Future<void> call(Todo todo) {
    if (todo.title.isEmpty) {
      throw ArgumentError('Назва не може бути порожньою');
    }
    return _repo.addTodo(todo);
  }
}

class ToggleTodo {
  const ToggleTodo(this._repo);
  final TodoRepository _repo;

  Future<void> call(Todo todo) => _repo.updateTodo(todo.toggled());
}

class DeleteTodo {
  const DeleteTodo(this._repo);
  final TodoRepository _repo;

  Future<void> call(String id) => _repo.removeTodo(id);
}

class ClearCompleted {
  const ClearCompleted(this._repo);
  final TodoRepository _repo;

  Future<void> call() => _repo.clearCompleted();
}

class UpdateTodo {
  const UpdateTodo(this._repo);
  final TodoRepository _repo;

  Future<void> call(Todo todo) => _repo.updateTodo(todo);
}

class WatchCategories {
  const WatchCategories(this._repo);
  final CategoryRepository _repo;

  Stream<List<Category>> call() => _repo.watchCategories();
}
