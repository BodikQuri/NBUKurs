import 'package:shared_preferences/shared_preferences.dart';

import '../../domain/entities/app_theme_mode.dart';
import '../../domain/repositories/settings_repository.dart';

class SettingsRepositoryImpl implements SettingsRepository {
  const SettingsRepositoryImpl(this._prefs);
  final SharedPreferences _prefs;

  static const _themeKey = 'theme_mode';

  @override
  AppThemeMode getThemeMode() {
    final name = _prefs.getString(_themeKey);
    return AppThemeMode.values.asNameMap()[name] ?? AppThemeMode.system;
  }

  @override
  Future<void> setThemeMode(AppThemeMode mode) =>
      _prefs.setString(_themeKey, mode.name);
}
