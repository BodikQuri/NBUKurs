import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../../core/providers/host_provider.dart';
import '../../../../core/ui/ui_message.dart';
import '../../../settings/domain/entities/app_theme_mode.dart';
import '../../../settings/presentation/providers/theme_mode_notifier.dart';
import '../providers/todo_di.dart';
import '../providers/todo_list_notifier.dart';
import '../providers/todo_view_providers.dart';
import '../widgets/add_todo_field.dart';
import '../widgets/filter_bar.dart';
import '../widgets/todo_list_view.dart';

class TodoPage extends ConsumerWidget {
  const TodoPage({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    // 🎯 ФІЧА: `ref.listen` — реакція на зміни БЕЗ перебудови віджета.
    // Для side-effect-ів (snackbar, навігація, діалоги). Не для малювання UI.
    ref.listen<UiMessage?>(uiMessageProvider, (_, message) {
      if (message == null) return;
      final scheme = Theme.of(context).colorScheme;
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(
          SnackBar(
            content: Text(
              message.text,
              style: message.isError
                  ? TextStyle(color: scheme.onErrorContainer)
                  : null,
            ),
            backgroundColor: message.isError ? scheme.errorContainer : null,
            action: message.onAction == null
                ? null
                : SnackBarAction(
                    label: message.actionLabel ?? 'OK',
                    onPressed: message.onAction!,
                  ),
          ),
        );
    });

    // 🎯 ФІЧА: `listen` + `select`: слухаємо не весь TodoStats, а лише один bool.
    // Колбек спрацює тільки коли isAllDone реально змінився false → true.
    ref.listen(todoStatsProvider.select((s) => s.isAllDone), (prev, isAllDone) {
      if (prev == false && isAllDone) {
        ref
            .read(uiMessageProvider.notifier)
            .show(const UiMessage('Усе зроблено! 🎉'));
      }
    });

    final embedded = ref.watch(isEmbeddedProvider);

    return Scaffold(
      appBar: AppBar(
        // Сторінка — корінь Flutter-навігатора, тож AppBar сам стрілку не
        // покаже. У нативному хості даємо її явно: `SystemNavigator.pop()`
        // передає «назад» хосту (FlutterFragment → OnBackPressedDispatcher).
        leading: embedded
            ? BackButton(onPressed: () => SystemNavigator.pop())
            : null,
        title: const _TitleWithCounter(),
        actions: const [_FailureToggle(), _ThemeButton(), _MoreMenu()],
      ),
      body: const Padding(
        padding: EdgeInsets.all(16),
        child: Column(
          children: [
            AddTodoField(),
            SizedBox(height: 12),
            FilterBar(),
            SizedBox(height: 8),
            Expanded(child: TodoListView()),
          ],
        ),
      ),
    );
  }
}

/// Тут `select` не потрібен — `TodoStats` має `==`, тож перебудова
/// лише коли цифри справді змінились.
class _TitleWithCounter extends ConsumerWidget {
  const _TitleWithCounter();

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final stats = ref.watch(todoStatsProvider);
    return Text('Todo · ${stats.done}/${stats.total}');
  }
}

class _FailureToggle extends ConsumerWidget {
  const _FailureToggle();

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final on = ref.watch(simulateWriteFailureProvider);
    return IconButton(
      tooltip: on ? 'Збої запису УВІМКНЕНО' : 'Симулювати збої запису',
      isSelected: on,
      icon: const Icon(Icons.bug_report_outlined),
      selectedIcon: const Icon(Icons.bug_report),
      onPressed: () => ref.read(simulateWriteFailureProvider.notifier).toggle(),
    );
  }
}

class _ThemeButton extends ConsumerWidget {
  const _ThemeButton();

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final mode = ref.watch(themeModeProvider);
    return IconButton(
      tooltip: 'Тема: ${mode.name}',
      icon: Icon(switch (mode) {
        AppThemeMode.system => Icons.brightness_auto,
        AppThemeMode.light => Icons.light_mode,
        AppThemeMode.dark => Icons.dark_mode,
      }),
      onPressed: () => ref.read(themeModeProvider.notifier).cycle(),
    );
  }
}

class _MoreMenu extends ConsumerWidget {
  const _MoreMenu();

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    return PopupMenuButton<void>(
      itemBuilder: (_) => [
        PopupMenuItem(
          onTap: () => ref.read(todoListProvider.notifier).clearCompleted(),
          child: const Text('Видалити виконані'),
        ),
      ],
    );
  }
}
