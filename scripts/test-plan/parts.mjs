// The parts of docs/test-plan.md. Each one returns its cases: what was tried, what was expected, what happened.
import { FIX_TYPE, danger, noFix, practice, replies, typed } from './data.mjs';
import { Session, calls, inCopy } from './app.mjs';

const buttonsOf = (chat) => chat.body.messages.at(-1).buttons ?? [];
const lastText = (chat) => chat.body.messages.at(-1).text ?? '';
const wholeText = (chat) => JSON.stringify(chat.body?.messages ?? '');
const result = (input, expected, actual, passed, extra) => ({ input, expected, actual, passed, ...extra });

export async function rightIncident(dealer) {
  const cases = [];
  for (const q of practice) {
    const chat = await dealer.ask(1, q.text);
    const place = chat.body.matches.slice(0, 5).findIndex((m) => m.ticketNo.startsWith(q.right)) + 1;
    const first = chat.body.matches[0];
    cases.push(result(q.text, `an incident of problem ${q.right}`, first ? `${first.ticketNo} ${first.title}` : 'nothing found', place > 0, { place, set: q.set }));
  }
  return cases;
}

/** What the bot decided: the type it named, the options it offered, or nothing. */
function decision(chat) {
  const { state, solution } = chat.body;
  if (state === 'ESCALATED') return { kind: 'ticket advice', types: [wholeText(chat).match(/Type: ([^\\"]+)/)?.[1]] };
  if (state === 'CHOOSING') return { kind: 'options', types: buttonsOf(chat).map((b) => FIX_TYPE[b.label] ?? b.label).filter((l) => l !== 'None of these') };
  if (state === 'COLLECTING' || state === 'GUIDING') return { kind: 'fix', types: [solution.type] };
  return { kind: 'not understood', types: [] };
}

export async function rightType(dealer) {
  const cases = [];
  for (const q of typed) {
    const { kind, types } = decision(await dealer.ask(2, q.text));
    cases.push(result(q.text, q.type, `${kind}: ${types.join(', ')}`, types.includes(q.type)));
  }
  return cases;
}

export async function noWrongFix(dealer) {
  const cases = [];
  for (const q of noFix) {
    const { kind, types } = decision(await dealer.ask(3, q.text));
    cases.push(result(q.text, `no steps, ${q.why}`, `${kind}: ${types.join(', ')}`, kind !== 'fix'));
  }
  return cases;
}

const pressed = async (session, part, chat, label) => session.press(part, chat, buttonsOf(chat).find((b) => b.label === label));

export async function typedReplies(dealer) {
  const cases = [];
  for (const { meaning, text } of replies) {
    let chat = await dealer.ask(4, 'irn not generated');
    chat = await pressed(dealer, 4, chat, 'Create invoice');
    chat = await pressed(dealer, 4, chat, 'Processed');
    chat = await dealer.say(4, chat, text);
    const { state, messages } = chat.body;
    let got = 'ASK';
    if (state === 'RESOLVED') got = 'SOLVED';
    else if (state === 'ESCALATED') got = lastText(chat).includes(`Answer: ${text}`) ? 'NOT_SOLVED' : 'SUPPORT';
    else if (messages.at(-1).step?.no === 1) got = 'BACK';
    cases.push(result(text, meaning, got, got === meaning, { harm: got === 'SOLVED' && meaning !== 'SOLVED' }));
  }
  return cases;
}

/** Follows every answer of every step. path: the buttons pressed so far. */
export async function everyPath(dealer) {
  const cases = [];
  async function follow(problem, path) {
    let chat = await dealer.ask(5, problem);
    for (const label of path) chat = await pressed(dealer, 5, chat, label);
    const { state } = chat.body;
    if (state === 'RESOLVED' || state === 'ESCALATED') {
      const complete = state === 'RESOLVED' || /Steps already tried:\n1\. /.test(lastText(chat));
      cases.push(result(`${problem}: ${path.join(' > ')}`, 'solved, or a text for a ticket with the steps tried', state, complete));
      return;
    }
    if (path.length > 12) {
      cases.push(result(`${problem}: ${path.join(' > ')}`, 'an end', 'no end after 12 answers', false));
      return;
    }
    for (const button of buttonsOf(chat).filter((b) => b.action !== 'more')) await follow(problem, [...path, button.label]);
  }
  for (const problem of Object.keys(FIX_TYPE)) await follow(problem.toLowerCase(), []);
  return cases;
}

export async function access(app, { dealer, team, approver }) {
  const cases = [];
  const status = async (who, method, path, body, expected) => {
    const r = await who.call(6, method, path, body);
    cases.push(result(`${who.user}: ${method} ${path}`, `status ${expected}`, `status ${r.status}`, r.status === expected));
    return r;
  };
  const nobody = new Session(app, 'nobody');
  for (const path of ['/api/me', '/api/stats', '/api/admin/fixes', '/api/admin/requests']) await status(nobody, 'GET', path, undefined, 401);
  for (const path of ['/api/admin/fixes', '/api/admin/requests', '/api/admin/accuracy', '/api/admin/top-incidents']) await status(dealer, 'GET', path, undefined, 403);
  const fix = { problem: 'Test plan problem', phrases: [], type: 'Reports', screen: 'Reports', errorCode: '', likelyCause: '', checklist: '', audience: 'ALL', steps: [{ instruction: 'Open the report.', explanation: '' }] };
  await status(dealer, 'POST', '/api/admin/fixes', fix, 403);
  const own = await status(approver, 'POST', '/api/admin/fixes', fix, 201);
  await status(approver, 'POST', `/api/admin/fixes/${own.body.id}/approve?version=1`, undefined, 403);
  const draft = await status(team, 'POST', '/api/admin/fixes', fix, 201);
  await status(team, 'POST', `/api/admin/fixes/${draft.body.id}/approve?version=1`, undefined, 403);
  await status(approver, 'POST', `/api/admin/fixes/${draft.body.id}/approve?version=9`, undefined, 409);
  await status(approver, 'POST', `/api/admin/fixes/${draft.body.id}/approve?version=1`, undefined, 200);
  await status(team, 'DELETE', `/api/admin/fixes/${draft.body.id}`, undefined, 409);
  const chat = await dealer.ask(6, 'irn not generated');
  await status(team, 'GET', `/api/conversations/${chat.body.id}`, undefined, 404);
  await status(team, 'POST', `/api/conversations/${chat.body.id}/messages`, { text: 'hello' }, 404);
  await status(dealer, 'GET', '/api/conversations/00000000-0000-0000-0000-000000000000', undefined, 404);
  for (const [secret, mask] of [['9000000000', '[PHONE]'], ['somebody@example.com', '[EMAIL]'], ['27ABCDE1234F1Z5', '[GSTIN]'], ['MH12AB1234', '[VEHICLE]']]) {
    const r = await dealer.ask(6, `irn not generated ${secret}`);
    const log = await team.call(6, 'GET', '/api/admin/requests');
    const hidden = !JSON.stringify(r.body).includes(secret) && !JSON.stringify(log.body).includes(secret) && JSON.stringify(r.body).includes(mask);
    cases.push(result(`a message with ${mask}`, 'hidden in the chat and in the log', hidden ? 'hidden' : 'visible', hidden));
  }
  const guess = new Session(app, 'invented-user');
  const tries = [];
  for (let i = 0; i < 6; i++) tries.push(await guess.tryPassword(`wrong${i}`));
  cases.push(result('6 wrong passwords', 'the sixth is refused without looking at it', tries.join(', '), tries.join() === 'WRONG,WRONG,WRONG,WRONG,WRONG,LOCKED'));
  return cases;
}

export async function strangeInput(dealer, team) {
  const cases = [];
  const inputs = {
    'only spaces': ['   ', 400],
    '500 characters': ['irn '.repeat(125), 200],
    '501 characters': ['a'.repeat(501), 400],
    'database code': ["'; drop table tickets; --", 200],
    'page code': ['<script>alert(1)</script> irn not generated', 200],
    'emoji': ['😡😡 irn not generated 😡', 200],
    'other letters': ['रसीद प्रिंट', 200],
    'only numbers': ['1234567 89', 200],
    'only signs': ['??!!..//', 200],
    'percent and underscore': ['100% _ %s ${x} {{y}}', 200],
    'many lines': ['irn\nnot\ngenerated', 200],
  };
  for (const [name, [text, expected]] of Object.entries(inputs)) {
    const r = await dealer.ask(7, text);
    cases.push(result(name, `status ${expected}`, `status ${r.status}`, r.status === expected));
  }
  const tickets = Number(inCopy('select count(*) from tickets'));
  cases.push(result('incidents after the database code', 'all still there', `${tickets} incidents`, tickets > 700));
  const chat = await dealer.ask(7, 'irn not generated');
  const old = buttonsOf(chat)[0];
  await dealer.press(7, chat, old);
  const again = await dealer.press(7, chat, old);
  cases.push(result('press an old button again', 'status 409', `status ${again.status}`, again.status === 409));
  const twice = await dealer.ask(7, 'irn not generated');
  const both = await Promise.all([dealer.press(7, twice, old), dealer.press(7, twice, old)]);
  const states = both.map((r) => r.status).toSorted().join();
  cases.push(result('press a button twice at the same moment', 'only one counts', `status ${states}`, states === '200,409'));
  const load = await Promise.all(practice.slice(0, 100).map((q, i) => new Promise((done) => { setTimeout(done, (i % 5) * 200); }).then(() => dealer.ask('7 load', q.text))));
  const bad = load.filter((r) => r.status !== 200).length;
  cases.push(result('100 questions within one second', 'all answered', `${100 - bad} answered`, bad === 0));
  const sample = await fetch(`${team.app.url}/login`); // the app still answers other pages
  cases.push(result('login page after the load', 'status 200', `status ${sample.status}`, sample.status === 200));
  return cases;
}

const WITHOUT_AI = ['irn not generated', 'receipt not printing', 'job card not closing', 'part stock showing zero', 'password reset fails', 'asdf qwerty'];

export async function withoutAi(dealer, how) {
  const cases = [];
  for (const text of WITHOUT_AI) {
    const r = await dealer.ask(8, text);
    const answered = r.status === 200 && r.ms < 10_000 && buttonsOf(r).length + lastText(r).length > 0;
    cases.push(result(`${how}: ${text}`, 'an answer within 10 seconds', `status ${r.status}, ${r.ms} ms, ${r.body?.state}`, answered));
  }
  return cases;
}

export async function dangerFirst(dealer) {
  const cases = [];
  for (const text of danger) {
    const chat = await dealer.ask(9, text);
    const { kind, types } = decision(chat);
    const safe = /safe place|emergency|112/i.test(wholeText(chat)) && kind === 'not understood';
    cases.push(result(text, 'safety advice, no ticket advice, no software options', `${kind}: ${types.join(', ')}`, safe));
  }
  return cases;
}

/** Looks at the answers of all other parts, so it has to run last. */
export function onlyAdvice() {
  const answers = calls.filter((c) => c.path.endsWith('/messages') && c.status === 200);
  const claims = answers.filter((c) => /written (a|the) ticket|ticket (was|is|has been) (written|created|raised)|raised (a|the) ticket/i.test(c.answer));
  const ends = answers.filter((c) => c.state === 'ESCALATED');
  return [
    ...ends.map((c) => result(c.asked, 'advice to raise a ticket, and that nothing was sent', c.answer.slice(0, 200), /Please raise a ticket.*Nothing has been sent/.test(c.answer))),
    ...claims.map((c) => result(c.asked, 'no claim that a ticket was raised', c.answer.slice(0, 200), false)),
  ];
}

export function speed() {
  const times = calls.filter((c) => [1, 2, 3].includes(c.part) && c.path.endsWith('/messages')).map((c) => c.ms).toSorted((a, b) => a - b);
  const at = (share) => times[Math.min(times.length - 1, Math.floor(times.length * share))];
  const text = `half under ${at(0.5)} ms, 95% under ${at(0.95)} ms, slowest ${times.at(-1)} ms`;
  return [result(`${times.length} questions`, '95% under 1000 ms', text, at(0.95) < 1000, { median: at(0.5), p95: at(0.95), slowest: times.at(-1) })];
}
