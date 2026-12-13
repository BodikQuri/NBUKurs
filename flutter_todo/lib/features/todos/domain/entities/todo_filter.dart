import 'todo.dart';

enum TodoFilter {
  all('Усі'),
  active('Активні'),
  completed('Виконані');

  const TodoFilter(this.label);
  final String label;

  bool matches(Todo todo) => switch (this) {
    TodoFilter.all => true,
    TodoFilter.active => !todo.isDone,
    TodoFilter.completed => todo.isDone,
  };
}
