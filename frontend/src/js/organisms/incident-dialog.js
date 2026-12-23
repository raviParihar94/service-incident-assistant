import { el } from '../lib/dom.js';
import { formatDay } from '../lib/format.js';
import { stepsNote } from '../lib/incident-link.js';
import { button } from '../atoms/button.js';
import { note } from '../atoms/text.js';

/** Details of one past incident. Opens above the chat, so the running conversation is not lost. */
export function incidentDialog({ api }) {
  const body = el('div', { class: 'incident-dialog__body' });
  const element = el('dialog', {
    class: 'incident-dialog', 'aria-label': 'Past incident',
    onClick: (event) => { if (event.target === element) element.close(); }, // a click outside closes it
  }, body, button({ label: 'Close', onClick: () => element.close() }));

  return {
    element,
    async open(ticketNo) {
      body.replaceChildren(note('Opening the incident...'));
      if (!element.open) element.showModal();
      try {
        body.replaceChildren(...detail(await api.incident(ticketNo)));
      } catch (error) {
        body.replaceChildren(note(error.status === 404 ? `Incident ${ticketNo} was not found.` : 'Could not open this incident. Please try again.'));
      }
    },
  };
}

function detail(incident) {
  const about = stepsNote(incident);
  return [
    note([`#${incident.ticketNo}`, incident.type, formatDay(incident.date), incident.status].join(' · ')),
    el('h2', {}, incident.title),
    el('h3', {}, 'Steps followed'),
    incident.steps.length > 0 && el('ol', { class: 'incident-dialog__steps' }, incident.steps.map((step) => el('li', {}, step))),
    about && note(about),
    incident.solution && el('div', {}, el('h3', {}, 'Solution note'), el('p', {}, incident.solution)),
    note('This is what was done in that incident. For your problem, follow the approved steps in the chat.'),
  ].filter(Boolean);
}
