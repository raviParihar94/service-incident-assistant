import { el, scrollToElement } from '../lib/dom.js';
import { formatDays, formatPeriod } from '../lib/format.js';
import { createChatSession } from '../services/chat-session.js';
import { chipRow } from '../molecules/chip-row.js';
import { statRow } from '../molecules/stat.js';
import { chatLog } from '../organisms/chat-log.js';
import { closestIncidents } from '../organisms/closest-incidents.js';
import { incidentDialog } from '../organisms/incident-dialog.js';
import { similarBoard, topBoard } from '../organisms/incident-board.js';
import { searchForm } from '../organisms/search-form.js';
import { solutionBody, solutionHead } from '../organisms/solution-panel.js';

export function chatPage({ api, viewer, screen, onDraft, onReview }) {
  const isDealer = viewer.role === 'DEALER';
  const session = createChatSession({ api, screen, onChange: render });
  const search = searchForm({ onSearch: (text) => thenShowResult(session.ask(text)) });
  const log = chatLog({ onReply: (text) => thenRefresh(session.reply(text)), onPress: (action) => thenRefresh(session.press(action)) });
  const past = incidentDialog({ api });
  const suggestions = el('div', { class: 'suggestions' });
  const stats = el('div');
  const head = el('div');
  const body = el('div');
  const closest = el('div');
  const board = el('section', { class: 'board', 'aria-label': 'Incidents' });
  const result = el('div', { class: 'result', hidden: true },
    el('section', { 'aria-label': 'Solution' }, head, log.elements, body),
    el('aside', {}, el('h2', {}, 'Closest past incidents'), closest));
  let period = 'last 30 days';

  function render(state) {
    const { chat, error, busy } = state;
    if (!busy) result.hidden = !chat && !error; // first, because a hidden box cannot get the focus
    log.render(state);
    if (busy) return;
    head.replaceChildren(...solutionHead(chat));
    body.replaceChildren(...solutionBody(chat));
    closest.replaceChildren(...closestIncidents(chat, past.open));
    if (isDealer) board.replaceChildren(...similarBoard(chat, past.open));
  }

  async function thenRefresh(done) {
    if (await done) loadSuggestions();
  }

  async function thenShowResult(done) {
    if (!(await done)) return;
    scrollToElement(result);
    loadSuggestions();
  }

  async function loadSuggestions() {
    const [recent, common] = await Promise.all([api.recentChats(), api.commonQuestions()]).catch(() => [[], []]);
    suggestions.replaceChildren(
      chipRow({ label: 'Common questions', chips: common.map((text) => ({ text, onClick: () => thenShowResult(session.ask(text)) })) }),
      ...(recent.length ? [chipRow({
        label: 'Your recent questions', title: 'Your recent',
        chips: recent.map(({ id, text }) => ({ text, onClick: () => thenShowResult(session.open(id)) })),
      })] : []));
  }

  async function loadStats() {
    const numbers = await api.stats().catch(() => null);
    if (!numbers?.incidents) return;
    period = formatDays(numbers.topFrom, numbers.to);
    stats.replaceChildren(statRow([
      [numbers.incidents, 'past incidents'],
      [formatPeriod(numbers.from, numbers.to), 'report period'],
      [numbers.types, 'issue types'],
    ]));
  }

  async function loadBoard() {
    if (isDealer) return;
    const [incidents, fixes] = await Promise.all([api.topIncidents(), api.fixes()]).catch(() => [[], []]);
    board.replaceChildren(...topBoard({ incidents, fixes, viewer, period, onDraft, onReview }));
  }

  return {
    hero: el('div', { class: 'hero__page' }, search.element, suggestions, stats),
    content: el('div', {}, result, board, past.element),
    async open() {
      loadSuggestions();
      await loadStats();
      await loadBoard();
    },
    newChat() {
      session.reset();
      search.clear();
    },
    start: () => session.reset(),
    openIncident: past.open,
  };
}
