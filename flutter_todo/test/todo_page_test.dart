import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:kurs_todo/app.dart';
import 'package:kurs_todo/core/providers/clock_provider.dart';
import 'package:kurs_todo/core/providers/shared_preferences_provider.dart';
import 'package:kurs_todo/features/todos/presentation/providers/todo_di.dart';

import 'helpers/fake_repositories.dart';

void main() {
  testWidgets(
    'додати з пріоритетом і категорією → фільтр → відмітити → видалити → скасувати',
    (tester) async {
      SharedPreferences.setMockInitialValues({});
      final prefs = await SharedPreferences.getInstance();

      await tester.pumpWidget(
        ProviderScope(
          overrides: [
            sharedPreferencesProvider.overrideWithValue(prefs),
            // 🎯 Підміняємо цілі шари: репозиторії та годинник.
            todoRepositoryProvider.overrideWithValue(FakeTodoRepository()),
            categoryRepositoryProvider.overrideWithValue(
              FakeCategoryRepository(),
            ),
            clockProvider.overrideWith((ref) => Stream.value(DateTime.now())),
          ],
          child: const App(),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.text('Тут порожньо ✨'), findsOneWidget);
      expect(find.text('Todo · 0/0'), findsOneWidget);

      // Обираємо високий пріоритет і категорію «Дім», додаємо.
      await tester.tap(find.byTooltip('Високий'));
      await tester.pump();
      await tester.tap(find.text('Без категорії'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Дім').last);
      await tester.pumpAndSettle();

      // Перше поле — додавання, друге — пошук.
      await tester.enterText(find.byType(TextField).first, 'Вивчити Riverpod');
      await tester.tap(find.byIcon(Icons.add));
      await tester.pumpAndSettle();

      expect(find.text('Вивчити Riverpod'), findsOneWidget);
      expect(find.text('Todo · 0/1'), findsOneWidget);
      // Прапорець високого пріоритету в плитці + назва категорії в підзаголовку.
      expect(
        find.descendant(
          of: find.byType(ListTile),
          matching: find.byIcon(Icons.flag),
        ),
        findsOneWidget,
      );
      expect(
        find.descendant(of: find.byType(ListTile), matching: find.text('Дім')),
        findsOneWidget,
      );

      // Фільтр за категорією: «Робота» → порожньо, «Усі категорії» → знову є.
      await tester.tap(find.widgetWithText(ChoiceChip, 'Робота'));
      await tester.pumpAndSettle();
      expect(find.text('Вивчити Riverpod'), findsNothing);
      await tester.tap(find.widgetWithText(ChoiceChip, 'Усі категорії'));
      await tester.pumpAndSettle();
      expect(find.text('Вивчити Riverpod'), findsOneWidget);

      // Відмічаємо → заголовок оновлюється, а ще вилазить "Усе зроблено!".
      await tester.tap(find.byType(Checkbox));
      await tester.pumpAndSettle();
      expect(find.text('Todo · 1/1'), findsOneWidget);
      expect(find.text('Усе зроблено! 🎉'), findsOneWidget);

      // Видаляємо свайпом → snackbar з "Скасувати".
      await tester.drag(find.text('Вивчити Riverpod'), const Offset(-600, 0));
      await tester.pumpAndSettle();
      expect(find.text('Вивчити Riverpod'), findsNothing);
      expect(find.text('Скасувати'), findsOneWidget);

      await tester.tap(find.text('Скасувати'));
      await tester.pumpAndSettle();
      expect(find.text('Вивчити Riverpod'), findsOneWidget);
    },
  );
}
