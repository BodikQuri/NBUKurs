import 'package:flutter_riverpod/flutter_riverpod.dart';

/// Одноразове повідомлення для UI (snackbar).
class UiMessage {
  const UiMessage(
    this.text, {
    this.isError = false,
    this.actionLabel,
    this.onAction,
  });

  final String text;
  final bool isError;
  final String? actionLabel;
  final void Function()? onAction;
}

/// 🎯 ФІЧА: провайдер як "шина подій" між логікою і UI.
///
/// Notifier-и не знають про `BuildContext`, тому не можуть показати snackbar.
/// Вони кладуть сюди `UiMessage`, а сторінка слухає це через `ref.listen`
/// (див. TodoPage) і показує snackbar. Кожен `UiMessage` — новий об'єкт, тому
/// listener спрацьовує навіть для двох однакових текстів підряд.
final uiMessageProvider = NotifierProvider<UiMessageNotifier, UiMessage?>(
  UiMessageNotifier.new,
  name: 'uiMessageProvider',
);

class UiMessageNotifier extends Notifier<UiMessage?> {
  @override
  UiMessage? build() => null;

  void show(UiMessage message) => state = message;
}
