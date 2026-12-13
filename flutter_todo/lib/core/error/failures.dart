/// Доменні помилки. Data-шар кидає їх, presentation показує `message` юзеру.
sealed class Failure implements Exception {
  const Failure(this.message);
  final String message;

  @override
  String toString() => message;
}

/// Проблеми з локальним сховищем (SharedPreferences).
final class CacheFailure extends Failure {
  const CacheFailure(super.message);
}
