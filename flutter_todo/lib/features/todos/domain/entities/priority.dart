/// Додано разом зі схемою БД v2.
/// У базі зберігається як `index` (0/1/2) — див. data/mappers.
enum Priority {
  low('Низький'),
  normal('Звичайний'),
  high('Високий');

  const Priority(this.label);
  final String label;

  /// Безпечне читання з БД: незнайоме число → normal, а не краш.
  static Priority fromIndex(int index) =>
      index >= 0 && index < values.length ? values[index] : normal;
}
