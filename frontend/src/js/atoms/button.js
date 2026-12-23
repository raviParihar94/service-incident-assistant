import { el } from '../lib/dom.js';

/** variant: main ya chip */
export function button({ label, onClick, variant, type = 'button', ...attributes }) {
  const classes = variant ? `button button--${variant}` : 'button';
  return el('button', { class: classes, type, onClick, ...attributes }, label);
}
