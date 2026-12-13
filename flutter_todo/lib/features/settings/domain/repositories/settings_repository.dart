import '../entities/app_theme_mode.dart';

/// Методи синхронні, бо SharedPreferences вже ініціалізований у `main()`.
abstract interface class SettingsRepository {
  AppThemeMode getThemeMode();
  Future<void> setThemeMode(AppThemeMode mode);
}
