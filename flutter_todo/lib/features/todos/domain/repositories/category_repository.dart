import '../entities/category.dart';

abstract interface class CategoryRepository {
  /// Реактивний потік: Drift сам надсилає новий список, коли таблиця змінилась.
  Stream<List<Category>> watchCategories();
}
