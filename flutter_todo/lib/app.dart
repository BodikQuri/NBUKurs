import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import 'features/settings/domain/entities/app_theme_mode.dart';
import 'features/settings/presentation/providers/theme_mode_notifier.dart';
import 'features/todos/presentation/pages/todo_page.dart';

class App extends ConsumerWidget {
  const App({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    // 🎯 `select` тут зайвий (тема — один enum), але ідея та сама:
    // MaterialApp перебудується ЛИШЕ при зміні теми, а не від todo-стану.
    final mode = ref.watch(themeModeProvider);

    return MaterialApp(
      title: 'Riverpod Todo',
      debugShowCheckedModeBanner: false,
      themeMode: switch (mode) {
        AppThemeMode.system => ThemeMode.system,
        AppThemeMode.light => ThemeMode.light,
        AppThemeMode.dark => ThemeMode.dark,
      },
      theme: ThemeData(colorSchemeSeed: Colors.indigo),
      darkTheme: ThemeData(
        colorSchemeSeed: Colors.indigo,
        brightness: Brightness.dark,
      ),
      home: const TodoPage(),
    );
  }
}
