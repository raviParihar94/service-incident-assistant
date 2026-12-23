import { el } from '../lib/dom.js';
import { bar } from '../atoms/bar.js';

export function incidentRow(incident) {
  const details = [`${incident.similarity}%`, `#${incident.ticketNo}`, incident.date, incident.status, incident.type].join(' · ');
  return el('div', { class: 'incident-row' },
    el('div', { class: 'meta' }, bar(incident.similarity), el('span', {}, details)),
    el('p', { class: 'incident-row__title' }, incident.title),
    el('p', { class: 'incident-row__solution' },
      incident.solution ? `Solution: ${incident.solution}` : 'Solution was not recorded.'));
}
