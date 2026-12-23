import { el } from '../lib/dom.js';
import { incidentHref, opensHere } from '../lib/incident-link.js';

export function stepsLink({ ticketNo, title, onOpen }) {
  return el('a', {
    class: 'link', href: incidentHref(ticketNo), 'aria-label': `See steps followed in ${ticketNo}, ${title}`,
    onClick: (event) => {
      if (!opensHere(event)) return;
      event.preventDefault();
      onOpen(ticketNo);
    },
  }, 'See steps followed');
}
