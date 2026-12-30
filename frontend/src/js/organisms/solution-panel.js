import { el } from '../lib/dom.js';
import { plural, shortList } from '../lib/format.js';
import { button } from '../atoms/button.js';
import { note, tag } from '../atoms/text.js';

const MATCH = { HIGH: 'High match', MEDIUM: 'Medium match', LOW: 'Selected by you' };

const lastOf = (chat, kind) => chat?.messages.findLast((m) => m.kind === kind);
const ticketDraft = (chat) => (chat?.state === 'ESCALATED' ? lastOf(chat, 'DRAFT') : undefined);
const section = (title, ...content) => [el('h3', {}, title), ...content];

export function solutionHead(chat) {
  const solution = chat?.solution;
  if (!solution) {
    if (ticketDraft(chat)) return [el('div', { class: 'solution-head' }, el('h2', {}, 'Please raise a ticket'))];
    return [
      el('div', { class: 'solution-head' }, el('h2', {}, 'Solution')),
      note(chat?.state === 'CHOOSING' ? 'Select your problem below.' : 'The steps to fix your problem will come here.'),
    ];
  }
  return [
    el('div', { class: 'solution-head' },
      el('h2', {}, solution.type),
      tag(MATCH[solution.match] ?? MATCH.LOW),
      solution.steps.length > 0 && tag('Approved fix', 'ok')),
    note(`${solution.problem} · ${plural(solution.similarCount, 'similar past incident')}`),
  ];
}

export function solutionBody(chat) {
  const solution = chat?.solution;
  const draft = ticketDraft(chat);
  if (!solution && !draft) return [];
  return [el('div', { class: 'solution' },
    solution && [
      solution.likelyCause ? section('Likely cause', el('p', {}, solution.likelyCause)) : [],
      section('Steps to fix', steps(chat)),
      pastSolutions(lastOf(chat, 'PAST')?.past),
      solution.checklist && !draft ? section('If you raise a ticket, include', el('p', {}, solution.checklist)) : [],
    ].flat(2),
    draft && section('Text for your ticket', note('Nothing has been sent. The support team knows about it only after you raise the ticket.', 'wait'), el('pre', { class: 'solution__ticket' }, draft.text), copyButton(draft.text)))];
}

function steps(chat) {
  const list = chat.solution.steps;
  if (!list.length) {
    return el('p', {}, chat.state === 'COLLECTING' ? 'Select your screen above to see the steps.' : 'No approved steps right now.');
  }
  return [
    el('ol', {}, list.map((step) => el('li', {
      class: `solution__step--${step.state.toLowerCase()}`,
      'aria-current': step.state === 'CURRENT' && 'step',
    }, step.instruction, step.state === 'DONE' && ' (done)'))),
    ...(chat.state === 'GUIDING' ? [el('small', { class: 'note' }, 'Follow the chat above. It takes you only to the steps you need.')] : []),
  ];
}

function pastSolutions(past) {
  if (!past) return [];
  const used = past.items.map((item) => el('li', {}, item.solution,
    el('small', { class: 'note' }, `Worked in ${item.ticketNos.length} of ${past.total} incidents: ${shortList(item.ticketNos)}`)));
  return [
    ...(used.length ? section('How this was solved before', el('ol', {}, used)) : []),
    past.notRecorded > 0 && el('small', { class: 'note' }, `Solution was not recorded in ${plural(past.notRecorded, 'incident')}.`),
  ];
}

function copyButton(text) {
  const copy = button({
    label: 'Copy text',
    onClick: () => navigator.clipboard.writeText(text).then(
      () => { copy.textContent = 'Copied'; },
      () => { copy.textContent = 'Select the text and copy'; }),
  });
  return copy;
}
