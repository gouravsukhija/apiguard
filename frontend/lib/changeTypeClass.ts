export function changeTypeClass(type: string): string {
  const t = type.toUpperCase();
  if (t.includes('ADDED'))
    return 'bg-emerald-50 dark:bg-emerald-950/50 text-emerald-700 dark:text-emerald-400 border-emerald-200 dark:border-emerald-900';
  if (t.includes('REMOVED'))
    return 'bg-red-50 dark:bg-red-950/50 text-red-700 dark:text-red-400 border-red-200 dark:border-red-900';
  if (t.includes('MODIFIED') || t.includes('CHANGED'))
    return 'bg-amber-50 dark:bg-amber-950/50 text-amber-700 dark:text-amber-400 border-amber-200 dark:border-amber-900';
  return 'bg-gray-100 dark:bg-gray-800 text-gray-700 dark:text-gray-300 border-gray-200 dark:border-gray-700';
}
