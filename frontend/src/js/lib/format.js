const localDate = (isoDate) => new Date(`${isoDate}T00:00`);

export const formatDay = (isoDate) => localDate(isoDate).toLocaleDateString('en-IN', { day: 'numeric', month: 'short' });

export const formatDays = (from, to) => (from === to ? formatDay(to) : `${formatDay(from)} to ${formatDay(to)}`);

export const formatMonth = (isoDate) => localDate(isoDate).toLocaleDateString('en-IN', { month: 'short', year: 'numeric' });

export function formatPeriod(from, to) {
  const [first, last] = [formatMonth(from), formatMonth(to)];
  return first === last ? last : `${first} to ${last}`;
}

export const plural = (count, word) => `${count} ${word}${count === 1 ? '' : 's'}`;

/** Shortens a long ticket list: "A, B, C and 4 more" */
export function shortList(items, limit = 3) {
  const shown = items.slice(0, limit).join(', ');
  return items.length > limit ? `${shown} and ${items.length - limit} more` : shown;
}

export const formatTime = (instant) => new Date(instant).toLocaleString('en-IN', { day: 'numeric', month: 'short', hour: 'numeric', minute: '2-digit' });
