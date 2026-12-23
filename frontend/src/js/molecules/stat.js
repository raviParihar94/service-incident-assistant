import { el } from '../lib/dom.js';

export const stat = (value, label) => el('div', { class: 'stat' }, el('b', { class: 'stat__value' }, String(value)), label);

export const statRow = (pairs) => el('div', { class: 'stats' }, pairs.map(([value, label]) => stat(value, label)));
