import '../../domain/entities/category.dart';
import '../../domain/repositories/category_repository.dart';
import '../datasources/category_local_data_source.dart';
import '../mappers/todo_mappers.dart';

class CategoryRepositoryImpl implements CategoryRepository {
  const CategoryRepositoryImpl(this._local);
  final CategoryLocalDataSource _local;

  @override
  Stream<List<Category>> watchCategories() =>
      _local.watchAll().map((rows) => rows.map((r) => r.toEntity()).toList());
}
