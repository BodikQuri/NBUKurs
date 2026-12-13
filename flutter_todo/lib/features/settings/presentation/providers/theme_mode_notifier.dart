import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../../core/providers/shared_preferences_provider.dart';
import '../../data/repositories/settings_repository_impl.dart';
import '../../domain/entities/app_theme_mode.dart';
import '../../domain/repositories/settings_repository.dart';

final settingsRepositoryProvider = Provider<SettingsRepository>(
  (ref) => SettingsRepositoryImpl(ref.watch(sharedPreferencesProvider)),
);

/// 🎯 ФІЧА: sync `Notifier`, що ініціалізується зі сховища.
/// Завдяки тому, що prefs уже готові (override у main), `build()` синхронний —
/// тема застосовується з першого кадру, без "блимання".
final themeModeProvider = NotifierProvider<ThemeModeNotifier, AppThemeMode>(
  ThemeModeNotifier.new,
  name: 'themeModeProvider',
);

class ThemeModeNotifier extends Notifier<AppThemeMode> {
  @override
  AppThemeMode build() => ref.watch(settingsRepositoryProvider).getThemeMode();

  /// system → light → dark → system …
  Future<void> cycle() async {
    final next =
        AppThemeMode.values[(state.index + 1) % AppThemeMode.values.length];
    state = next; // миттєво
    await ref.read(settingsRepositoryProvider).setThemeMode(next); // і в prefs
  }
}
