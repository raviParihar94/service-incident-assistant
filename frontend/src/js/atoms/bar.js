import { el } from '../lib/dom.js';

export function bar(percent) {
  const fill = el('i', { class: 'bar__fill' });
  fill.style.width = `${percent}%`;
  return el('span', { class: 'bar', 'aria-hidden': 'true' }, fill);
}
