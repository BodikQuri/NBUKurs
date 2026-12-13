import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../domain/entities/priority.dart';
import '../providers/idea_provider.dart';
import '../providers/todo_list_notifier.dart';
import 'category_dropdown.dart';
import 'priority_selector.dart';

/// 🎯 ФІЧА: `ConsumerStatefulWidget` — коли потрібні і `State` (контролер,
/// dispose), і `ref`. Усередині `State` `ref` доступний як поле.
///
/// Правило: у `build` — `ref.watch`, у колбеках (onPressed, onSubmitted) —
/// `ref.read`. Тут нічого не `watch`-имо, тож віджет не перебудовується від стану.
class AddTodoField extends ConsumerStatefulWidget {
  const AddTodoField({super.key});

  @override
  ConsumerState<AddTodoField> createState() => _AddTodoFieldState();
}

class _AddTodoFieldState extends ConsumerState<AddTodoField> {
  final _controller = TextEditingController();
  bool _loadingIdea = false;

  // Локальний стан форми — його місце в State, а не в провайдері.
  Priority _priority = Priority.normal;
  int? _categoryId;

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  void _submit() {
    final text = _controller.text;
    if (text.trim().isEmpty) return;
    ref
        .read(todoListProvider.notifier)
        .add(text, priority: _priority, categoryId: _categoryId);
    _controller.clear();
  }

  Future<void> _suggest() async {
    setState(() => _loadingIdea = true);
    // invalidate → наступне читання створить провайдер заново (новий Future).
    ref.invalidate(ideaProvider);
    try {
      final idea = await ref.read(ideaProvider.future);
      if (!mounted) return;
      _controller.text = idea;
      _controller.selection = TextSelection.collapsed(offset: idea.length);
    } finally {
      if (mounted) setState(() => _loadingIdea = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final field = TextField(
      controller: _controller,
      textInputAction: TextInputAction.done,
      onSubmitted: (_) => _submit(),
      decoration: InputDecoration(
        hintText: 'Що треба зробити?',
        border: const OutlineInputBorder(),
        prefixIcon: _loadingIdea
            ? const Padding(
                padding: EdgeInsets.all(14),
                child: SizedBox.square(
                  dimension: 20,
                  child: CircularProgressIndicator(strokeWidth: 2),
                ),
              )
            : IconButton(
                tooltip: 'Підкажи ідею',
                icon: const Icon(Icons.lightbulb_outline),
                onPressed: _suggest,
              ),
        suffixIcon: IconButton(
          tooltip: 'Додати',
          icon: const Icon(Icons.add),
          onPressed: _submit,
        ),
      ),
    );

    return Column(
      children: [
        field,
        const SizedBox(height: 8),
        Row(
          children: [
            PrioritySelector(
              value: _priority,
              onChanged: (p) => setState(() => _priority = p),
            ),
            const SizedBox(width: 12),
            Expanded(
              child: CategoryDropdown(
                value: _categoryId,
                onChanged: (id) => setState(() => _categoryId = id),
              ),
            ),
          ],
        ),
      ],
    );
  }
}
