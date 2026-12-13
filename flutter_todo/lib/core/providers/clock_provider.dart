import 'package:flutter_riverpod/flutter_riverpod.dart';

/// 🎯 ФІЧА: `StreamProvider.autoDispose`.
///
/// Емітить "зараз" одразу і потім кожні 30 секунд — від нього оновлюється
/// текст "5 хв тому" біля тудушок.
///
/// * `autoDispose` — коли на провайдер ніхто не дивиться (екран закрито),
///   він знищується разом зі стрімом.
/// * Тести підміняють його на `Stream.value(...)`, щоб не було живих таймерів.
final clockProvider = StreamProvider.autoDispose<DateTime>((ref) async* {
  // Цикл завершується, коли підписку скасовано (провайдер disposed).
  while (true) {
    yield DateTime.now();
    await Future<void>.delayed(const Duration(seconds: 30));
  }
});
