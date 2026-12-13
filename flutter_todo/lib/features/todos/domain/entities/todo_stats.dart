/// Агреговані числа по списку. Має `==`, тому `todoStatsProvider`
/// не сповіщає слухачів, якщо цифри не змінились.
class TodoStats {
  const TodoStats({required this.total, required this.done});

  static const empty = TodoStats(total: 0, done: 0);

  final int total;
  final int done;

  int get active => total - done;
  bool get isAllDone => total > 0 && done == total;

  @override
  bool operator ==(Object other) =>
      other is TodoStats && other.total == total && other.done == done;

  @override
  int get hashCode => Object.hash(total, done);

  @override
  String toString() => 'TodoStats($done/$total)';
}
