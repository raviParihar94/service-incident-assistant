import { el } from '../lib/dom.js';
import { formatTime } from '../lib/format.js';
import { aboutLine, callLine } from '../lib/request-text.js';
import { statRow } from '../molecules/stat.js';

const row = (name, value) => value && [el('dt', {}, name), el('dd', {}, value)];
const list = (items) => items.length > 0 && el('ul', {}, items.map((item) => el('li', {}, item)));

export function requestSummary(summary) {
  return statRow([
    [summary.requests, 'requests'],
    [summary.notUnderstood, 'not understood'],
    [summary.failed, 'failed'],
    [`${summary.averageMs} ms`, 'average time'],
    [`${summary.slowMs} ms`, 'slowest 5%, from'],
    [summary.inputTokens, 'AI tokens in'],
    [summary.outputTokens, 'AI tokens out'],
    [summary.backgroundTokens, 'AI tokens in the background'],
    [summary.failedAiCalls, 'AI calls without answer'],
  ]);
}

function decision(details) {
  if (!details) return null;
  return [details.state, details.type, details.problem, details.match && `${details.match} match`].filter(Boolean).join(' · ');
}

const incidentLine = ({ similarity, ticketNo, title, type }) => `${similarity}% · ${ticketNo} · ${title} (${type})`;

/** One request. The closed row shows question and answer, the open one why the bot answered this way. */
export function requestRow(request) {
  const { details } = request;
  return el('details', { class: 'request' },
    el('summary', {},
      el('small', { class: 'note' }, aboutLine(request, formatTime(request.at))),
      el('b', { class: 'request__question' }, request.question ?? '-'),
      el('span', { class: 'request__answer' }, request.error ? `Failed: ${request.error}` : request.answer ?? 'No answer was added')),
    el('dl', {},
      row('Decision', decision(details)),
      row('Options', details?.options.join(', ')),
      row('Closest incidents', details && list(details.incidents.map(incidentLine))),
      row('AI', list(request.aiCalls.map(callLine)))));
}
