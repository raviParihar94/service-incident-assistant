import { el } from '../lib/dom.js';
import { button } from '../atoms/button.js';

export function chipRow({ label, title, chips }) {
  return el('div', { class: 'chips', role: 'group', 'aria-label': label },
    title && el('b', {}, title),
    chips.map(({ text, onClick }) => button({ label: text, onClick, variant: 'chip' })));
}
