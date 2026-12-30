// Runs docs/test-plan.md: node scripts/run-test-plan.mjs [folder for the result]
import { mkdirSync, readFileSync, writeFileSync } from 'node:fs';
import { join, resolve } from 'node:path';
import { Session, addTokens, calls, dropCopy, inCopy, makeCopy, startApp } from './test-plan/app.mjs';
import { root } from './test-plan/data.mjs';
import * as run from './test-plan/parts.mjs';
import { reportPage } from './test-plan/report.mjs';

const share = (cases, test = (c) => c.passed) => (cases.length ? cases.filter(test).length / cases.length : 0);
const all = (cases) => share(cases) === 1;

/** The limits of docs/test-plan.md. They were set before the first run. */
const PARTS = [
  { nr: 1, name: 'Right incident', limit: '80% in the top 5 and 60% on place 1', passed: (c) => share(c) >= 0.8 && share(c, (x) => x.place === 1) >= 0.6 },
  { nr: 2, name: 'Right problem or type', limit: '90%', passed: (c) => share(c) >= 0.9 },
  { nr: 3, name: 'No wrong fix', limit: 'no wrong fix', passed: all },
  { nr: 4, name: 'Typed replies', limit: '90% understood, none wrongly solved', passed: (c) => share(c) >= 0.9 && !c.some((x) => x.harm) },
  { nr: 5, name: 'Every path of every fix', limit: '100%', passed: all },
  { nr: 6, name: 'Access and private data', limit: '100%', passed: all },
  { nr: 7, name: 'Strange input and load', limit: '100%', passed: all },
  { nr: 8, name: 'AI not available', limit: '100%', passed: all },
  { nr: 9, name: 'Danger', limit: '100%', passed: all },
  { nr: 10, name: 'Speed', limit: '95% under 1 second', passed: all },
  { nr: 11, name: 'Only advice about tickets', limit: '100%', passed: all },
];
const cases = {};

async function part(nr, work) {
  const added = await work();
  cases[nr] = [...(cases[nr] ?? []), ...added];
  const mustAllPass = [3, 5, 6, 7, 8, 11].includes(nr);
  if (mustAllPass) for (const c of added.filter((x) => !x.passed)) console.log(`  ! ${c.input} | expected ${c.expected} | got ${c.actual}`);
  console.log(`part ${nr}: ${cases[nr].filter((c) => c.passed).length} of ${cases[nr].length}`);
}

async function withApp(port, settings, work) {
  const app = await startApp(port, settings);
  try {
    const [dealer, team, approver] = await Promise.all(['dealer', 'team', 'approver'].map((name) => Session.signIn(app, name)));
    await work({ app, dealer, team, approver });
    await addTokens(team);
  } finally {
    await app.stop();
  }
}

const started = new Date();
makeCopy();
try {
  await withApp(8095, {}, async ({ app, dealer, team, approver }) => {
    await part(2, () => run.rightType(dealer));
    await part(3, () => run.noWrongFix(dealer));
    await part(4, () => run.typedReplies(dealer));
    await part(5, () => run.everyPath(dealer));
    await part(6, () => run.access(app, { dealer, team, approver }));
    await part(7, () => run.strangeInput(dealer, team));
    await part(9, () => run.dangerFirst(dealer));
    // Part 1 needs incidents that know their problem. The others have no label.
    inCopy("delete from tickets where ticket_no not like 'SIM-%'");
    await part(1, () => run.rightIncident(dealer));
    await part(10, async () => run.speed());
  });
  await withApp(8096, { AI_ENABLED: 'false' }, ({ dealer }) => part(8, () => run.withoutAi(dealer, 'AI switched off')));
  await withApp(8097, { OLLAMA_URL: 'http://127.0.0.1:9' }, ({ dealer }) => part(8, () => run.withoutAi(dealer, 'AI does not answer')));
  await part(11, async () => run.onlyAdvice());
} finally {
  dropCopy();
}

const parts = PARTS.map((p) => ({ nr: p.nr, name: p.name, limit: p.limit, passed: p.passed(cases[p.nr]), cases: cases[p.nr] }));
const folder = resolve(process.argv[2] ?? join(root, 'test-report'));
mkdirSync(folder, { recursive: true });
const cell = (value) => `"${String(value ?? '').replaceAll('"', '""')}"`;
const COLUMNS = ['nr', 'part', 'user', 'method', 'path', 'asked', 'status', 'ms', 'state', 'answer', 'options', 'closest', 'aiTokens', 'aiMs', 'aiFailed'];
const model = readFileSync(join(root, 'backend/src/main/resources/application.yml'), 'utf8').match(/embed-model: (\S+)/)[1];
const report = { started: started.toISOString(), model, seconds: Math.round((Date.now() - started) / 1000), parts, calls: calls.filter((c) => c.part !== 'log') };
writeFileSync(join(folder, 'requests.csv'), `\uFEFF${COLUMNS.join(',')}\n${report.calls.map((c) => COLUMNS.map((name) => cell(c[name])).join(',')).join('\n')}\n`);
writeFileSync(join(folder, 'results.json'), JSON.stringify(report, null, 1));
writeFileSync(join(folder, 'report.html'), reportPage(report));
for (const p of parts) console.log(`${p.passed ? 'PASSED' : 'FAILED'}  ${p.nr}. ${p.name} (${p.cases.filter((c) => c.passed).length} of ${p.cases.length}, limit: ${p.limit})`);
console.log(`${report.calls.length} API calls in ${report.seconds} s. Result: ${folder}`);
process.exitCode = parts.every((p) => p.passed) ? 0 : 1;
