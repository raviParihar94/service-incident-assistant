import { el } from '../lib/dom.js';
import { note, tag } from '../atoms/text.js';
import { statRow } from '../molecules/stat.js';

const OUTCOME = {
  WRONG: 'Wrong steps',
  MISSED: 'Missed',
  OFFERED: 'Right option shown',
  CORRECT: 'Correct',
};
const WORST_FIRST = Object.keys(OUTCOME);

export function accuracySummary(report) {
  return [
    statRow([
      [`${report.accuracy}%`, 'accuracy'],
      [`${report.relevance}%`, 'similar incidents of the right type'],
      [report.wrong, 'wrong steps given'],
      [report.missed, 'missed'],
      [report.total, 'test questions'],
    ]),
    note('Accuracy counts a question as right when the bot finds the right problem, shows it as an option, or says it has no fix when there is none.'),
    !report.aiUsed && note('The local AI was off in this check. Start Ollama and run it again for the real result.', 'wait'),
  ].filter(Boolean);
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
    el('thead', {}, el('tr', {}, ['Question', 'Right answer', 'Bot answer', 'Result'].map((title) => el('th', { scope: 'col' }, title)))),
    el('tbody', {}, sorted.map((answer) => el('tr', {},
      el('td', {}, answer.question),
      el('td', {}, answer.expected ?? 'No fix for this'),
      el('td', {}, answer.answered.join(', ') || 'Did not understand'),
      el('td', {}, tag(OUTCOME[answer.outcome], answer.outcome === 'CORRECT' && 'ok'))))));
}
