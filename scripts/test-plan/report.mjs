// Turns the result of the test plan into one page that explains itself and works without the app.
import { readFileSync } from 'node:fs';

const percent = (part, whole) => (whole ? Math.round((100 * part) / whole) : 0);
const count = (cases, test) => cases.filter(test).length;

/** What each part means for somebody who does not know the app. */
const MEANING = {
  1: 'Users get a past incident with the same problem, although they use other words.',
  2: 'The bot names the right kind of problem, or offers it as an option.',
  3: 'Questions that only look like a known problem never start the steps for it.',
  4: 'Users can type "still same problem" or "go back" instead of pressing a button.',
  5: 'No fix leads into a dead end. Each one ends solved or with the advice to raise a ticket.',
  6: 'Everybody sees only what their role allows. Phone numbers and similar data are hidden.',
  7: 'Nonsense, attacks and many users at once do not break the app.',
  8: 'The chat keeps working when the AI is switched off or does not answer.',
  9: 'A message about fire or injury gets safety advice, not software questions. These ten messages were known when the rules were written. Of 49 new ones, 41 were recognised, so the page always shows the emergency number.',
  10: 'Answers come fast enough for a conversation.',
  11: 'The AI never raises a ticket. It asks the user to do it and says that nothing was sent.',
};

function figures(report) {
  const part = (nr) => report.parts.find((p) => p.nr === nr);
  const search = part(1).cases;
  const messages = report.calls.filter((c) => c.path.endsWith('/messages'));
  const withAi = messages.filter((c) => c.aiTokens > 0);
  return {
    top5: percent(count(search, (c) => c.place > 0), search.length),
    first: percent(count(search, (c) => c.place === 1), search.length),
    p95: part(10).cases[0].p95,
    median: part(10).cases[0].median,
    messages: messages.length,
    calls: report.calls.length,
    withAi: withAi.length,
    tokens: withAi.length ? Math.round(withAi.reduce((sum, c) => sum + c.aiTokens, 0) / withAi.length) : 0,
    aiMs: withAi.length ? Math.round(withAi.reduce((sum, c) => sum + c.aiMs, 0) / withAi.length) : 0,
    serverErrors: count(report.calls, (c) => c.status >= 500),
    wrongFixes: count(part(3).cases, (c) => !c.passed),
    wronglySolved: count(part(4).cases, (c) => c.harm),
  };
}

const LOG_FIELDS = ['nr', 'part', 'user', 'asked', 'status', 'ms', 'state', 'answer', 'options', 'closest', 'aiTokens', 'aiMs'];

export function reportPage(report) {
  const data = {
    started: report.started,
    model: report.model,
    figures: figures(report),
    parts: report.parts.map((p) => ({
      nr: p.nr, name: p.name, limit: p.limit, passed: p.passed, meaning: MEANING[p.nr],
      total: p.cases.length, right: count(p.cases, (c) => c.passed),
      failed: p.cases.filter((c) => !c.passed).map(({ input, expected, actual }) => ({ input, expected, actual })),
    })),
    calls: report.calls.filter((c) => c.path.includes('/conversations')).map((c) => LOG_FIELDS.map((name) => c[name] ?? '')),
  };
  // "<" could end the script element early
  const json = JSON.stringify(data).replaceAll('<', String.raw`\u003c`);
  return readFileSync(new URL('report.html', import.meta.url), 'utf8').replace('/*DATA*/null', () => json);
}
