import { el } from '../lib/dom.js';
import { bar } from '../atoms/bar.js';
import { button } from '../atoms/button.js';

export function incidentCard({ percent, details, title, body, foot }) {
  return el('li', { class: 'incident-card' },
    el('div', { class: 'meta' }, bar(percent), el('span', {}, details)),
    el('h3', { class: 'incident-card__title' }, title),
    body,
    el('div', { class: 'incident-card__foot' }, foot));
}

/** Purane incident ka card, jismein solution "See fix" dabane par khulta hai. */
export function solvedIncidentCard({ percent, details, title, when, solution, link }) {
  const footNote = el('small', { class: 'note' }, when);
  if (!solution) {
    return incidentCard({ percent, details, title, foot: [footNote, el('small', { class: 'note' }, 'Solution was not recorded')] });
  }
  const answer = el('div', { hidden: true }, el('p', {}, `Solution: ${solution}`), link);
  const toggle = button({
    label: 'See fix',
    'aria-expanded': 'false',
    onClick: () => {
      answer.hidden = !answer.hidden;
      toggle.textContent = answer.hidden ? 'See fix' : 'Hide fix';
      toggle.setAttribute('aria-expanded', String(!answer.hidden));
    },
  });
  return incidentCard({ percent, details, title, body: answer, foot: [footNote, toggle] });
}
