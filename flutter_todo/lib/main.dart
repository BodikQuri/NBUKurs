import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'app.dart';
import 'core/providers/app_provider_observer.dart';
import 'core/providers/host_provider.dart';
import 'core/providers/shared_preferences_provider.dart';
import 'core/startup_trace.dart';
import 'features/todos/presentation/providers/todo_di.dart';

/// Окремий запуск (`flutter run` у цьому модулі).
Future<void> main() => _run(embedded: false);

/// Точка входу для нативного застосунку Kurs.
///
/// Android-хост запускає її явно (`DartEntrypoint(..., "embeddedMain")` у
/// `TodoFlutterEngine.kt`). `vm:entry-point` не дає AOT-компілятору викинути
/// функцію в release, бо з Dart-коду її ніхто не викликає.
@pragma('vm:entry-point')
Future<void> embeddedMain() => _run(embedded: true);

Future<void> _run({required bool embedded}) async {
  startupMark('main-start');
  WidgetsFlutterBinding.ensureInitialized();

  // Єдиний `await` для prefs — далі всі провайдери читають їх синхронно.
  final prefs = await SharedPreferences.getInstance();
  startupMark('prefs-ready');

  // 🎯 ФІЧА: власний `ProviderContainer` ДО `runApp`.
  // Це дозволяє виконати асинхронну ініціалізацію (перенос старих даних у Drift)
  // за допомогою тих самих провайдерів, і лише потім показати UI.
  final container = ProviderContainer(
    observers: [AppProviderObserver()],
    overrides: [
      sharedPreferencesProvider.overrideWithValue(prefs),
      isEmbeddedProvider.overrideWithValue(embedded),
    ],
  );

  // Відкриття БД автоматично запускає схемні міграції Drift (onUpgrade),
  // а це — окремий, одноразовий перенос даних із SharedPreferences.
  final imported = await container.read(legacyImportProvider.future);
  if (imported > 0) debugPrint('Імпортовано з SharedPreferences: $imported');
  startupMark('db-ready');

  startupMark('run-app');
  runApp(
    // `UncontrolledProviderScope` = ProviderScope, що використовує ГОТОВИЙ контейнер.
    UncontrolledProviderScope(container: container, child: const App()),
  );
}
