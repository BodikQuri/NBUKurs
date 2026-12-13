import 'dart:math';

import 'package:flutter/foundation.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

const _ideas = [
  'Полити квіти 🌱',
  'Вивчити щось про Riverpod',
  'Написати тест для notifier-а',
  'Випити склянку води 💧',
  'Розібрати пошту',
  'Прогулятись 15 хвилин 🚶',
  'Зробити code review',
];

/// 🎯 ФІЧА: `FutureProvider.autoDispose` + `ref.onDispose`.
///
/// "Підкажи ідею": імітуємо запит до сервера. Кнопка 💡 робить
/// `ref.invalidate(ideaProvider)` і читає `.future` — це нове значення.
/// Подивись у консоль: observer напише, коли провайдер створився/знищився.
final ideaProvider = FutureProvider.autoDispose<String>((ref) async {
  ref.onDispose(() => debugPrint('ideaProvider: ресурси звільнено'));
  await Future<void>.delayed(const Duration(milliseconds: 500));
  return _ideas[Random().nextInt(_ideas.length)];
}, name: 'ideaProvider');
