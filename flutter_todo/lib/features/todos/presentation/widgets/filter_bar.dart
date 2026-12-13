import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../domain/entities/todo_filter.dart';
import '../providers/todo_view_providers.dart';

/// 🎯 ФІЧА: `ConsumerWidget` — звичайний віджет з `ref` у `build`.
class FilterBar extends ConsumerWidget {
  const FilterBar({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final selected = ref.watch(todoFilterProvider);
    final stats = ref.watch(todoStatsProvider);

    int countFor(TodoFilter f) => switch (f) {
      TodoFilter.all => stats.total,
      TodoFilter.active => stats.active,
      TodoFilter.completed => stats.done,
    };

    return Column(
      children: [
        SizedBox(
          width: double.infinity,
          child: SegmentedButton<TodoFilter>(
            showSelectedIcon: false,
            segments: [
              for (final f in TodoFilter.values)
                ButtonSegment(
                  value: f,
                  label: Text('${f.label} (${countFor(f)})'),
                ),
            ],
            selected: {selected},
            onSelectionChanged: (s) =>
                ref.read(todoFilterProvider.notifier).set(s.first),
          ),
        ),
        const SizedBox(height: 8),
        const _CategoryChips(),
        const SizedBox(height: 8),
        TextField(
          decoration: const InputDecoration(
            isDense: true,
            hintText: 'Пошук…',
            prefixIcon: Icon(Icons.search),
            border: OutlineInputBorder(),
          ),
          onChanged: (q) => ref.read(searchQueryProvider.notifier).set(q),
        ),
      ],
    );
  }
}

/// Чіпи категорій зі StreamProvider (Drift `.watch()`).
class _CategoryChips extends ConsumerWidget {
  const _CategoryChips();

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final categories = ref.watch(categoriesProvider).value ?? const [];
    final selected = ref.watch(categoryFilterProvider);
    final notifier = ref.read(categoryFilterProvider.notifier);

    return SingleChildScrollView(
      scrollDirection: Axis.horizontal,
      child: Row(
        children: [
          ChoiceChip(
            label: const Text('Усі категорії'),
            selected: selected == null,
            onSelected: (_) => notifier.set(null),
          ),
          for (final c in categories) ...[
            const SizedBox(width: 8),
            ChoiceChip(
              avatar: Icon(Icons.circle, size: 12, color: Color(c.colorValue)),
              label: Text(c.name),
              selected: selected == c.id,
              onSelected: (_) => notifier.set(selected == c.id ? null : c.id),
            ),
          ],
        ],
      ),
    );
  }
}
