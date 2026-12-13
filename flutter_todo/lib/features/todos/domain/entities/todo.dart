import 'priority.dart';

/// Доменна сутність. Чистий Dart — жодних Flutter/Riverpod/Drift імпортів.
///
/// ВАЖЛИВО: власні `==` і `hashCode`. Riverpod порівнює старе і нове значення
/// через `==`, щоб вирішити, чи сповіщати слухачів. Без value-equality кожен
/// `select` і кожен `ref.watch` перебудовувався б даремно.
class Todo {
  const Todo({
    required this.id,
    required this.title,
    required this.createdAt,
    this.isDone = false,
    this.priority = Priority.normal,
    this.categoryId,
  });

  factory Todo.create(
    String title, {
    Priority priority = Priority.normal,
    int? categoryId,
  }) {
    final now = DateTime.now();
    return Todo(
      id: now.microsecondsSinceEpoch.toString(),
      title: title.trim(),
      createdAt: now,
      priority: priority,
      categoryId: categoryId,
    );
  }

  final String id;
  final String title;
  final DateTime createdAt;
  final bool isDone;
  final Priority priority;
  final int? categoryId;

  Todo toggled() => copyWith(isDone: !isDone);

  Todo copyWith({String? title, bool? isDone, Priority? priority}) => Todo(
    id: id,
    title: title ?? this.title,
    createdAt: createdAt,
    isDone: isDone ?? this.isDone,
    priority: priority ?? this.priority,
    categoryId: categoryId,
  );

  /// Окремий метод, бо `copyWith(categoryId: null)` не відрізнити від "не міняти".
  Todo withCategory(int? categoryId) => Todo(
    id: id,
    title: title,
    createdAt: createdAt,
    isDone: isDone,
    priority: priority,
    categoryId: categoryId,
  );

  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      other is Todo &&
          other.id == id &&
          other.title == title &&
          other.createdAt == createdAt &&
          other.isDone == isDone &&
          other.priority == priority &&
          other.categoryId == categoryId;

  @override
  int get hashCode =>
      Object.hash(id, title, createdAt, isDone, priority, categoryId);

  @override
  String toString() =>
      'Todo($id, "$title", done: $isDone, $priority, cat: $categoryId)';
}
