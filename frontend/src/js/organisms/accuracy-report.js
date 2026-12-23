import { el } from '../lib/dom.js';
import { triad, weakest } from '../lib/triad.js';
import { bar } from '../atoms/bar.js';
import { note, tag } from '../atoms/text.js';
import { statRow } from '../molecules/stat.js';

const OUTCOME = {
  WRONG: 'Wrong steps',
  MISSED: 'Missed',
  OFFERED: 'Right option shown',
  CORRECT: 'Correct',
};
const WORST_FIRST = Object.keys(OUTCOME);
const percent = (value) => (value === null || value === undefined ? '-' : `${value}%`);

export function accuracySummary(report) {
  return [
    statRow([
      [`${report.accuracy}%`, 'accuracy'],
      [report.wrong, 'wrong steps given'],
      [report.missed, 'missed'],
      [report.total, 'test questions'],
    ]),
    note('Accuracy counts a question as right when the bot finds the right problem, shows it as an option, or says it has no fix when there is none.'),
    !report.aiUsed && note('The local AI was off in this check. Start Ollama and run it again for the real result.', 'wait'),
  ].filter(Boolean);
}

/** RAG triad: three separate questions, so a low score shows which part to work on. */
export function triadSummary(report, live) {
  const parts = triad(report, live);
  const weak = weakest(parts);
  return [
    el('dl', { class: 'triad' }, parts.map(({ name, question, percent }) => el('div', { class: 'triad__part' },
      el('dt', {}, name),
      el('dd', { class: 'triad__value' }, percent === null ? 'Not measured yet' : `${percent}%`),
      percent !== null && el('dd', {}, bar(percent)),
      el('dd', { class: 'note' }, question)))),
    note(weak ? `Weakest part: ${weak.name}. ${weak.advice}` : 'No weak part was found in this check.'),
    note('Groundedness is counted in real chats of the last 30 days. The other two use the test questions.'),
  ];
}

export function liveSummary(live) {
  return statRow([
    [live.chats, 'chats'],
    [live.solved, 'solved in chat'],
    [live.sentToSupport, 'sent to support'],
    [live.useful, 'marked useful'],
    [live.notUseful, 'marked not useful'],
  ]);
}

export function answerTable(answers) {
  const sorted = answers.toSorted((a, b) => WORST_FIRST.indexOf(a.outcome) - WORST_FIRST.indexOf(b.outcome));
  return el('table', { class: 'answers' },
    el('thead', {}, el('tr', {}, ['Question', 'Right answer', 'Bot answer', 'Context', 'Answer', 'Result'].map((title) => el('th', { scope: 'col' }, title)))),
    el('tbody', {}, sorted.map((answer) => el('tr', {},
      el('td', {}, answer.question),
      el('td', {}, answer.expected ?? 'No fix for this'),
      el('td', {}, answer.answered.join(', ') || 'Did not understand'),
      el('td', { 'data-label': 'Context' }, percent(answer.relevance)),
      el('td', { 'data-label': 'Answer' }, percent(answer.answerRelevance)),
      el('td', {}, tag(OUTCOME[answer.outcome], answer.outcome === 'CORRECT' && 'ok'))))));
}
