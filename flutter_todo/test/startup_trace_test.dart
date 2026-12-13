import 'package:flutter/foundation.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:kurs_todo/core/startup_trace.dart';

void main() {
  test('startupMark prints a KursTodoStartup line with the event and epoch', () {
    final lines = <String>[];
    final original = debugPrint;
    debugPrint = (String? message, {int? wrapWidth}) => lines.add(message!);
    addTearDown(() => debugPrint = original);

    final before = DateTime.now().millisecondsSinceEpoch;
    startupMark('main-start');
    final after = DateTime.now().millisecondsSinceEpoch;

    expect(lines, hasLength(1));
    final match = RegExp(
      r'^KursTodoStartup dart:main-start epoch=(\d+)$',
    ).firstMatch(lines.single);
    expect(match, isNotNull, reason: lines.single);
    final epoch = int.parse(match!.group(1)!);
    expect(epoch, inInclusiveRange(before, after));
  });
}
