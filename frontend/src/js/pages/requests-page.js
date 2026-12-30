import { el } from '../lib/dom.js';
import { button } from '../atoms/button.js';
import { note } from '../atoms/text.js';
import { requestRow, requestSummary } from '../organisms/request-list.js';

/** For the team: what every user asked, what the bot answered, how long it took and how many AI tokens it used. */
export function requestsPage({ api }) {
  const summary = el('div');
  const rows = el('div');
  const status = el('p', { class: 'note', role: 'status' });
  const older = button({ label: 'Show older requests', onClick: () => load(oldest) });
  let oldest = null;

  async function load(before) {
    try {
      const page = await api.requests(before);
      if (!before) {
        summary.replaceChildren(requestSummary(page.summary));
        rows.replaceChildren();
      }
      rows.append(...page.requests.map(requestRow));
      oldest = page.requests.at(-1)?.id ?? oldest;
      older.hidden = page.requests.length === 0;
      status.textContent = page.requests.length === 0 ? 'There are no more requests.' : '';
    } catch {
      status.textContent = 'Could not load the requests. Please try again.';
    }
  }

  return {
    label: 'Requests',
    content: el('section', { class: 'accuracy' },
      el('div', {},
        el('h2', {}, 'Requests in the last 7 days'),
        summary,
        note('A token is a piece of a word that the AI reads or writes. The AI runs on this server, so tokens cost time, not money.')),
      el('div', {},
        el('h2', {}, 'Every request'),
        note('Newest first. Open a row to see why the bot answered this way. Phone numbers, emails and vehicle numbers are hidden, names are not.'),
        rows, status, older)),
    open: () => load(),
  };
}
