import { el } from '../lib/dom.js';

/** tone: ok or wait */
export const note = (text, tone) => el('p', { class: tone ? `note note--${tone}` : 'note' }, text);

export const tag = (text, tone) => el('span', { class: tone ? `tag tag--${tone}` : 'tag' }, text);
