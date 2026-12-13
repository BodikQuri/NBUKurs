/// Додано разом зі схемою БД v3. `colorValue` — ARGB-число (як `Color.value`),
/// щоб domain лишався без Flutter.
class Category {
  const Category({
    required this.id,
    required this.name,
    required this.colorValue,
  });

  final int id;
  final String name;
  final int colorValue;

  @override
  bool operator ==(Object other) =>
      other is Category &&
      other.id == id &&
      other.name == name &&
      other.colorValue == colorValue;

  @override
  int get hashCode => Object.hash(id, name, colorValue);

  @override
  String toString() => 'Category($id, $name)';
}
