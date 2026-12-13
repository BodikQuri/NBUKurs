import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../providers/todo_view_providers.dart';

/// Категорії приходять зі `StreamProvider` (Drift `.watch()`).
class CategoryDropdown extends ConsumerWidget {
  const CategoryDropdown({
    required this.value,
    required this.onChanged,
    super.key,
  });

  final int? value;
  final ValueChanged<int?> onChanged;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final categories = ref.watch(categoriesProvider).value ?? const [];
    // Якщо вибрану категорію видалили — не ламаємо Dropdown (assert на value).
    final safeValue = categories.any((c) => c.id == value) ? value : null;

    return DropdownButton<int?>(
      value: safeValue,
      isExpanded: true,
      underline: const SizedBox.shrink(),
      onChanged: onChanged,
      items: [
        const DropdownMenuItem(value: null, child: Text('Без категорії')),
        for (final c in categories)
          DropdownMenuItem(
            value: c.id,
            child: Row(
              children: [
                Icon(Icons.circle, size: 12, color: Color(c.colorValue)),
                const SizedBox(width: 8),
                Text(c.name),
              ],
            ),
          ),
      ],
    );
  }
}
