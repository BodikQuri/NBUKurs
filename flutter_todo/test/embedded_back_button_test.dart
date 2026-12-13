import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:kurs_todo/app.dart';
import 'package:kurs_todo/core/providers/clock_provider.dart';
import 'package:kurs_todo/core/providers/host_provider.dart';
import 'package:kurs_todo/core/providers/shared_preferences_provider.dart';
import 'package:kurs_todo/features/todos/presentation/providers/todo_di.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'helpers/fake_repositories.dart';

Future<void> _pumpApp(WidgetTester tester, {required bool embedded}) async {
  SharedPreferences.setMockInitialValues({});
  final prefs = await SharedPreferences.getInstance();
  await tester.pumpWidget(
    ProviderScope(
      overrides: [
        sharedPreferencesProvider.overrideWithValue(prefs),
        isEmbeddedProvider.overrideWithValue(embedded),
        todoRepositoryProvider.overrideWithValue(FakeTodoRepository()),
        categoryRepositoryProvider.overrideWithValue(FakeCategoryRepository()),
        clockProvider.overrideWith((ref) => Stream.value(DateTime.now())),
      ],
      child: const App(),
    ),
  );
  await tester.pumpAndSettle();
}

void main() {
  testWidgets('окремий запуск: кнопки «Назад» немає', (tester) async {
    await _pumpApp(tester, embedded: false);

    expect(find.byType(BackButton), findsNothing);
  });

  testWidgets('у хості: «Назад» викликає SystemNavigator.pop', (tester) async {
    final calls = <MethodCall>[];
    tester.binding.defaultBinaryMessenger.setMockMethodCallHandler(
      SystemChannels.platform,
      (call) async {
        calls.add(call);
        return null;
      },
    );
    addTearDown(
      () => tester.binding.defaultBinaryMessenger.setMockMethodCallHandler(
        SystemChannels.platform,
        null,
      ),
    );

    await _pumpApp(tester, embedded: true);
    await tester.tap(find.byType(BackButton));
    await tester.pump();

    expect(calls.map((c) => c.method), contains('SystemNavigator.pop'));
  });
}
