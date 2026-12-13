import 'package:flutter/material.dart';

import '../../domain/entities/priority.dart';

/// Контрольований віджет (значення зверху, `onChanged` наверх) — без Riverpod,
/// тому його однаково використовують і поле додавання, і шит деталей.
class PrioritySelector extends StatelessWidget {
  const PrioritySelector({
    required this.value,
    required this.onChanged,
    super.key,
  });

  final Priority value;
  final ValueChanged<Priority> onChanged;

  @override
  Widget build(BuildContext context) {
    return SegmentedButton<Priority>(
      showSelectedIcon: false,
      segments: [
        for (final p in Priority.values)
          ButtonSegment(
            value: p,
            icon: Icon(priorityIcon(p)),
            tooltip: p.label,
          ),
      ],
      selected: {value},
      onSelectionChanged: (s) => onChanged(s.first),
    );
  }
}

IconData priorityIcon(Priority p) => switch (p) {
  Priority.low => Icons.arrow_downward,
  Priority.normal => Icons.remove,
  Priority.high => Icons.flag,
};
