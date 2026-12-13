import 'package:flutter_riverpod/flutter_riverpod.dart';

/// Чи запущено модуль усередині нативного застосунку (Kurs, add-to-app).
///
/// `false` для `flutter run` (окремий застосунок). `embeddedMain()` у
/// `main.dart` перевизначає його на `true`. Тоді на кореневій сторінці
/// з'являється кнопка «Назад», яка повертає в нативний екран.
final isEmbeddedProvider = Provider<bool>((ref) => false);
