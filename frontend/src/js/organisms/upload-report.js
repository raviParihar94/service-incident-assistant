import { el } from '../lib/dom.js';
import { formatDay, plural } from '../lib/format.js';
import { checkLines } from '../lib/upload-summary.js';
import { note } from '../atoms/text.js';
import { statRow } from '../molecules/stat.js';

const table = (headings, rows) => el('div', { class: 'table-scroll', tabindex: '0', role: 'group', 'aria-label': headings.join(', ') },
  el('table', { class: 'answers' },
    el('thead', {}, el('tr', {}, headings.map((heading) => el('th', { scope: 'col' }, heading)))),
    el('tbody', {}, rows.map((cells) => el('tr', {}, cells.map((cell) => el('td', {}, String(cell))))))));

/** Result of the check: how many rows can be added, what is left out, and how the first incidents will look. */
export function uploadReport(report) {
  const lines = checkLines(report);
  return [
    el('h2', {}, 'What is in this file'),
    statRow([[report.rows, 'rows'], [report.ready, 'can be added'], [report.alreadySaved, 'already saved'], [report.problemCount, 'with a problem']]),
    lines.length > 0 && el('ul', { class: 'upload__lines' }, lines.map((line) => el('li', {}, line))),
    report.problems.length > 0 && el('section', {}, el('h3', {}, 'Rows with a problem'),
      table(['Where', 'Problem'], report.problems.map(({ row, message }) => [`Row ${row}`, message])),
      report.problemCount > report.problems.length && note(`Showing the first ${plural(report.problems.length, 'row')}.`)),
    report.sample.length > 0 && el('section', {}, el('h3', {}, 'First incidents, as they will be saved'),
      table(['Ticket', 'Title', 'Type', 'Status', 'Date', 'Solution'], report.sample.map((incident) => [
        incident.ticketNo, incident.title, incident.type, incident.status, formatDay(incident.date), incident.solution ?? 'Not recorded'])),
      note('Phone numbers, emails, GSTIN, VIN and vehicle numbers are hidden. Names and addresses are not. Look for them before you add the file.', 'wait')),
  ].filter(Boolean);
}
