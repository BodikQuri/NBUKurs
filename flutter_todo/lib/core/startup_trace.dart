import 'package:flutter/foundation.dart';

/// Мітка часу запуску для замірів (етап 0, сплеш у хості).
///
/// Друкує `KursTodoStartup dart:<event> epoch=<ms>` у logcat (тег `flutter`).
/// Kotlin-частина (`StartupTrace` у :feature:todo) пише ті самі `epoch=` під
/// тегом `KursTodoStartup`, тож обидві сторони можна звести в одну шкалу:
/// `adb logcat -s KursTodoStartup flutter | grep KursTodoStartup`.
void startupMark(String event) {
  debugPrint(
    'KursTodoStartup dart:$event epoch=${DateTime.now().millisecondsSinceEpoch}',
  );
}
