import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:shared_preferences/shared_preferences.dart';

/// 🎯 ФІЧА: "порожній" провайдер + override.
///
/// `SharedPreferences.getInstance()` асинхронний, а нам зручно мати sync-доступ
/// у всьому дереві. Тому: `await` робимо ОДИН раз у `main()`, а сюди
/// підставляємо готовий інстанс через `overrideWithValue`.
/// Якщо забули override — одразу зрозуміла помилка, а не null десь глибоко.
///
/// Ті самі override-и використовуємо в тестах (підставляємо моки/фейки).
final sharedPreferencesProvider = Provider<SharedPreferences>(
  (ref) => throw UnimplementedError(
    'sharedPreferencesProvider треба перевизначити в ProviderScope (див. main.dart)',
  ),
);
