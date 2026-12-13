import 'package:flutter/foundation.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

/// 🎯 ФІЧА: `ProviderObserver` — глобальний "підслуховувач" усіх провайдерів.
///
/// Дивись у консоль під час роботи: побачиш, коли провайдери створюються,
/// змінюються, знищуються і падають. Дуже корисно, щоб "відчути" життєвий цикл.
base class AppProviderObserver extends ProviderObserver {
  /// Провайдери, які спамлять (годинник) — не логуємо.
  static const _noisy = {'clockProvider'};

  bool _skip(ProviderObserverContext c) =>
      !kDebugMode || _noisy.contains(c.provider.name);

  String _name(ProviderObserverContext c) =>
      c.provider.name ?? c.provider.runtimeType.toString();

  @override
  void didAddProvider(ProviderObserverContext context, Object? value) {
    if (_skip(context)) return;
    debugPrint('🟢 [add]     ${_name(context)} = ${_short(value)}');
  }

  @override
  void didUpdateProvider(
    ProviderObserverContext context,
    Object? previousValue,
    Object? newValue,
  ) {
    if (_skip(context)) return;
    debugPrint(
      '🔄 [update]  ${_name(context)}: ${_short(previousValue)} → ${_short(newValue)}',
    );
  }

  @override
  void didDisposeProvider(ProviderObserverContext context) {
    if (_skip(context)) return;
    debugPrint('🔴 [dispose] ${_name(context)}');
  }

  @override
  void providerDidFail(
    ProviderObserverContext context,
    Object error,
    StackTrace stackTrace,
  ) {
    if (_skip(context)) return;
    debugPrint('💥 [fail]    ${_name(context)}: $error');
  }

  String _short(Object? v) {
    final s = '$v';
    return s.length > 80 ? '${s.substring(0, 77)}…' : s;
  }
}
