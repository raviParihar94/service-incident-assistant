// Turns backend/src/main/resources/practice/*.txt into a repeatable database migration.
// Run it after a change to these files: node scripts/make-practice-data.mjs
import { readFileSync, writeFileSync } from 'node:fs';

const resources = new URL('../backend/src/main/resources/', import.meta.url);
const read = (path) => readFileSync(new URL(path, resources), 'utf8').replaceAll('\r', '');
const quote = (text) => (text === null ? 'NULL' : `'${text.replaceAll("'", "''")}'`);

// The app replaces these words in every question, so the incidents need the same words.
const glossary = new Map([...read('db/demo/R__demo_data.sql').matchAll(/INTO glossary\(word,meaning\) VALUES \('([^']+)','([^']+)'\)/g)]
  .map(([, word, meaning]) => [word, meaning]));
const normalize = (text) => text.toLowerCase().replace(/[a-z]+/g, (word) => glossary.get(word) ?? word);

const problems = [];
for (const line of ['1', '2'].flatMap((part) => read(`practice/incidents-${part}.txt`).split('\n'))) {
  const text = line.slice(2);
  if (line.startsWith('@ ')) {
    const [type, , solution] = text.split(' | ');
    problems.push({ type, solution, steps: '', titles: [] });
  } else if (line.startsWith('> ')) problems.at(-1).steps = text.split('; ').join('\n');
  else if (line.startsWith('- ')) problems.at(-1).titles.push(text);
}

const FIRST_DAY = Date.UTC(2026, 8, 1);
const DAYS = 88; // up to 27 November, where the demo data ends
const rows = problems.flatMap(({ type, solution, steps, titles }, p) => titles.map((title, i) => {
  // Real tickets are often closed without a useful note
  const useless = i === 4 && p % 3 === 0;
  const day = new Date(FIRST_DAY + ((p * 7 + i * 19) % DAYS) * 86_400_000).toISOString().slice(0, 10);
  const values = [`SIM-${String(p + 1).padStart(3, '0')}-${i + 1}`, title, normalize(title), i % 2 ? 'Closed' : 'Resolved',
    useless ? 'Issue is resolved hence closing ticket' : solution, useless ? null : steps, day];
  return `(${[type, ...values].map(quote).join(', ')})`;
}));

writeFileSync(new URL('db/practice/R__practice_incidents.sql', resources), `-- Made by scripts/make-practice-data.mjs from the files in "practice". Do not edit it by hand.
-- SIM-023-4 is the fourth incident of problem 23. Incidents with the same middle number describe the same problem.
CREATE TEMP TABLE practice (type TEXT, ticket_no TEXT, title TEXT, clean_text TEXT, status TEXT, solution TEXT, steps TEXT, day DATE) ON COMMIT DROP;
INSERT INTO practice VALUES
${rows.join(',\n')};
DELETE FROM tickets WHERE ticket_no LIKE 'SIM-%';
INSERT INTO categories(name) SELECT DISTINCT type FROM practice ON CONFLICT DO NOTHING;
INSERT INTO tickets(ticket_no, category_id, title, clean_text, status, resolution_notes, steps, created_at, source)
SELECT p.ticket_no, c.id, p.title, p.clean_text, p.status, p.solution, p.steps, p.day, 'SYNTHETIC'
FROM practice p JOIN categories c ON lower(c.name) = lower(p.type);
`);
console.log(`${problems.length} problems, ${rows.length} incidents`);
