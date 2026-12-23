import { el } from '../lib/dom.js';

export function field({ label, hint, tag = 'input', options, ...attributes }) {
  const control = el(tag, { class: 'input', ...attributes }, options?.map(([value, text]) => el('option', { value }, text)));
  const element = el('label', { class: 'field' }, label, hint && el('small', { class: 'note' }, hint), control);
  return { element, control };
}
