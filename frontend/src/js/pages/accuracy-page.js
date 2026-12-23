import { el } from '../lib/dom.js';
import { button } from '../atoms/button.js';
import { note } from '../atoms/text.js';
import { accuracySummary, answerTable, liveSummary, triadSummary } from '../organisms/accuracy-report.js';

const when = (instant) => new Date(instant).toLocaleString('en-IN', { day: 'numeric', month: 'short', hour: 'numeric', minute: '2-digit' });

export function accuracyPage({ api }) {
  const summary = el('div');
  const parts = el('div');
  const live = el('div');
  const answers = el('div');
  const history = el('ul');
  const status = el('p', { class: 'note', role: 'status' });
  const run = button({
    label: 'Check accuracy now',
    variant: 'main',
    onClick: async () => {
      run.disabled = true;
      status.textContent = 'Checking all test questions...';
      try {
        await api.runAccuracy();
        await load();
        status.textContent = 'Check finished.';
      } catch {
        status.textContent = 'Could not run the check. Please try again.';
      }
      run.disabled = false;
    },
  });

  async function load() {
    const page = await api.accuracy();
    summary.replaceChildren(...(page.latest ? accuracySummary(page.latest) : [note('No check was run yet.')]));
    answers.replaceChildren(...(page.latest ? [el('h2', {}, 'Every test question'), answerTable(page.latest.answers)] : []));
    parts.replaceChildren(...(page.latest ? triadSummary(page.latest, page.live) : [note('Run a check to see the three measures.')]));
    live.replaceChildren(liveSummary(page.live));
    history.replaceChildren(...page.history.map((past) => el('li', {}, `${past.accuracy}% on ${when(past.at)}, by ${past.runBy}`)));
  }

  return {
    label: 'Accuracy',
    content: el('section', { class: 'accuracy' },
      el('div', {}, el('h2', {}, 'How accurate is the bot'), summary, el('div', { class: 'chips' }, run, status)),
      el('div', {}, el('h2', {}, 'Where it can get better'), parts),
      el('div', {}, el('h2', {}, 'Real chats in the last 30 days'), live),
      el('div', {}, el('h2', {}, 'Past checks'), history),
      answers),
    async open() {
      status.textContent = '';
      await load();
    },
  };
}
