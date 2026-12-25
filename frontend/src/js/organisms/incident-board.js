import { el } from '../lib/dom.js';
import { boardState } from '../lib/fix-status.js';
import { formatDay, plural } from '../lib/format.js';
import { button } from '../atoms/button.js';
import { note } from '../atoms/text.js';
import { incidentCard, solvedIncidentCard } from '../molecules/incident-card.js';
import { stepsLink } from '../molecules/steps-link.js';

const board = (title, about, cards) => [el('h2', {}, title), note(about), el('ol', { class: 'board__cards' }, cards)];

/** For users: up to 15 past incidents of the type they searched for. */
export function similarBoard(chat, onOpen) {
  const incidents = chat?.matches ?? [];
  if (!incidents.length) {
    return board('Similar incidents', chat ? 'No similar past incident found.'
      : 'Search your problem above. Similar past incidents and their solutions will come here.', []);
  }
  const type = chat.solution?.type;
  const about = `${type ? `Past incidents of the same type: ${type}. ` : ''}Select "See fix" to see how it was solved.`;
  return board(plural(incidents.length, 'similar incident'), about, incidents.map((incident) => solvedIncidentCard({
    percent: incident.similarity,
    details: `${incident.similarity}% · #${incident.ticketNo}`,
    title: incident.title,
    when: `${formatDay(incident.date)} · ${incident.status}`,
    solution: incident.solution,
    link: stepsLink({ ticketNo: incident.ticketNo, title: incident.title, onOpen }),
  })));
}

/** For the team: the Top 15 of the whole application, with a button to write or review a fix. */
export function topBoard({ incidents, fixes, viewer, period, onDraft, onReview }) {
  const most = Math.max(1, ...incidents.map((incident) => incident.count));
  const about = `Most frequent incidents in ${period}. Write a fix here. The chat uses it after an approver approves it.`;
  return board(`Top ${incidents.length} incidents`, about, incidents.map((incident, index) => {
    const state = boardState(incident, fixes, viewer);
    return incidentCard({
      percent: (incident.count / most) * 100,
      details: `${plural(incident.count, 'time')} · ${incident.type}`,
      title: `${index + 1}. ${incident.title}`,
      body: el('p', {}, incident.solution ? `Worked before: ${incident.solution}` : 'Solution was not recorded.'),
      foot: [
        el('small', { class: state.waiting ? 'note note--wait' : 'note' }, state.text),
        button({ label: state.action, variant: 'main', onClick: () => (state.reviewId ? onReview(state.reviewId) : onDraft(incident)) }),
      ],
    });
  }));
}
