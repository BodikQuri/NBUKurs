String formatAgo(DateTime created, DateTime now) {
  final diff = now.difference(created);
  if (diff.inSeconds < 60) return 'щойно';
  if (diff.inMinutes < 60) return '${diff.inMinutes} хв тому';
  if (diff.inHours < 24) return '${diff.inHours} год тому';
  return '${diff.inDays} дн тому';
}
