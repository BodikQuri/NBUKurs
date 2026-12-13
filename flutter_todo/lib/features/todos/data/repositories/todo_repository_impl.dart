import '../../domain/entities/todo.dart';
import '../../domain/repositories/todo_repository.dart';
import '../datasources/todo_local_data_source.dart';
import '../mappers/todo_mappers.dart';

/// Тепер репозиторій тонкий: SQL робить datasource, тут лише мапінг.
class TodoRepositoryImpl implements TodoRepository {
  const TodoRepositoryImpl(this._local);
  final TodoLocalDataSource _local;

  @override
  Future<List<Todo>> getTodos() async =>
      (await _local.getAll()).map((r) => r.toEntity()).toList();

  @override
  Future<void> addTodo(Todo todo) => _local.upsert(todo.toCompanion());

  @override
  Future<void> updateTodo(Todo todo) => _local.upsert(todo.toCompanion());

  @override
  Future<void> removeTodo(String id) => _local.delete(id);

  @override
  Future<void> clearCompleted() => _local.deleteCompleted();
}
