// Starts the app on a copy of the database and talks to it like a browser. Every call is remembered.
import { execFileSync, spawn } from 'node:child_process';
import { copyFileSync, mkdtempSync, readFileSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { root } from './data.mjs';

const COPY = 'test_plan';
export const calls = [];

const psql = (database, sql) => execFileSync('docker', ['compose', 'exec', '-T', 'db', 'psql', '-U', 'incidents', '-d', database, '-At', '-c', sql], { cwd: root }).toString().trim();
export const inCopy = (sql) => psql(COPY, sql);

export function makeCopy() {
  dropCopy();
  psql('postgres', `create database ${COPY}`);
  execFileSync('docker', ['compose', 'exec', '-T', 'db', 'sh', '-c', `pg_dump -U incidents -Fc incidents | pg_restore -U incidents -d ${COPY} --no-owner`], { cwd: root });
  inCopy('analyze'); // without it the first queries are slow, because the new database knows nothing about its data
}

export const dropCopy = () => psql('postgres', `drop database if exists ${COPY} with (force)`);

const passwords = Object.fromEntries([...readFileSync(join(root, '.env'), 'utf8').matchAll(/^(\w+)_PASSWORD=(.*)$/gm)]
  .map(([, name, value]) => [name.toLowerCase(), value.trim().replaceAll('"', '')]));

/** Runs the app from a copy of the jar, so that a build at the same time does not disturb it. */
export async function startApp(port, settings = {}) {
  // Otherwise the tests would talk to an app that is still running from before, and its results would be wrong
  const taken = await fetch(`http://127.0.0.1:${port}/login`).then(() => true, () => false);
  if (taken) throw new Error(`Port ${port} is in use. Stop the program there first.`);
  const folder = mkdtempSync(join(tmpdir(), 'test-plan-'));
  const jar = join(folder, 'app.jar');
  copyFileSync(join(root, 'backend/target/backend-0.1.0.jar'), jar);
  const process_ = spawn('java', ['-jar', jar], {
    cwd: root,
    stdio: 'ignore',
    env: { ...process.env, SERVER_PORT: String(port), DB_URL: `jdbc:postgresql://localhost:5433/${COPY}`, ...settings },
  });
  const url = `http://127.0.0.1:${port}`;
  for (let i = 0; ; i++) {
    if (await fetch(`${url}/login`).then((r) => r.ok, () => false)) break;
    if (i > 90) throw new Error('The app did not start');
    await new Promise((done) => setTimeout(done, 1000));
  }
  return {
    url,
    async stop() {
      endWithChildren(process_);
      await new Promise((done) => setTimeout(done, 1500));
      rmSync(folder, { recursive: true, force: true, maxRetries: 10, retryDelay: 500 });
    },
  };
}

/** On Windows "java" can be a launcher that starts the real Java as a child. Ending only the launcher leaves the app running. */
function endWithChildren(child) {
  if (process.platform === 'win32') execFileSync('taskkill', ['/F', '/T', '/PID', String(child.pid)], { stdio: 'ignore' });
  else child.kill();
}

export class Session {
  #cookies = new Map();

  constructor(app, user) {
    this.app = app;
    this.user = user;
  }

  static async signIn(app, user, password = passwords[user]) {
    const session = new Session(app, user);
    session.signedIn = (await session.tryPassword(password)) === 'IN';
    return session;
  }

  async tryPassword(password) {
    const page = await (await this.#fetch('GET', '/login')).text();
    const token = page.match(/name="_csrf"[^>]*value="([^"]+)"/)[1];
    const response = await this.#fetch('POST', '/login', new URLSearchParams({ username: this.user, password, _csrf: token }));
    if (response.status === 429) return 'LOCKED';
    if (response.headers.get('location')?.includes('error')) return 'WRONG';
    await this.#fetch('GET', '/api/me');
    return 'IN';
  }

  async #fetch(method, path, body, headers = {}) {
    const token = this.#cookies.get('XSRF-TOKEN');
    const response = await fetch(this.app.url + path, {
      method,
      body,
      redirect: 'manual',
      headers: { ...headers, cookie: [...this.#cookies].map((c) => c.join('=')).join('; '), ...(token && { 'X-XSRF-TOKEN': decodeURIComponent(token) }) },
    });
    for (const cookie of response.headers.getSetCookie()) {
      const [name, ...value] = cookie.split(';')[0].split('=');
      this.#cookies.set(name, value.join('='));
    }
    return response;
  }

  /** One call to the API. part: the part of the test plan that it belongs to. */
  async call(part, method, path, body) {
    const isForm = body instanceof FormData;
    const start = performance.now();
    const response = await this.#fetch(method, path, isForm || body === undefined ? body : JSON.stringify(body), isForm || body === undefined ? {} : { 'content-type': 'application/json' });
    const ms = Math.round(performance.now() - start);
    const text = await response.text();
    const json = /^[[{]/.test(text) ? JSON.parse(text) : null;
    calls.push({ nr: calls.length + 1, part, user: this.user, method, path, asked: body?.text ?? body?.action ?? '', status: response.status, ms, ...describe(json) });
    return { status: response.status, body: json, ms };
  }

  async ask(part, text) {
    const chat = await this.call(part, 'POST', '/api/conversations', {});
    return this.say(part, chat, text);
  }

  say(part, chat, text) {
    return this.call(part, 'POST', `/api/conversations/${chat.body.id}/messages`, { text });
  }

  press(part, chat, button) {
    return this.call(part, 'POST', `/api/conversations/${chat.body.id}/messages`, { action: button.action });
  }
}

function describe(json) {
  if (!json?.messages) return { state: '', answer: '', closest: '' };
  const lastAsked = json.messages.findLastIndex((m) => m.role === 'USER');
  const answer = json.messages.slice(lastAsked + 1)
    .map((m) => m.text ?? (m.step ? `Step ${m.step.no}: ${m.step.instruction} ${m.step.question}` : `Solved before in ${m.past?.total} incidents`)).join(' | ');
  return {
    conversation: json.id,
    state: json.state,
    answer: answer.replaceAll('\n', ' '),
    options: (json.messages.at(-1).buttons ?? []).map((b) => b.label).join(', '),
    closest: json.matches.slice(0, 5).map((m) => `${m.ticketNo} ${m.similarity}% ${m.title}`).join(' | '),
  };
}

/** Adds the AI tokens from the request log of the app to the remembered calls. */
export async function addTokens(session) {
  const logged = new Map();
  for (let before = ''; ;) {
    const page = await session.call('log', 'GET', `/api/admin/requests${before}`);
    if (page.body.requests.length === 0) break;
    for (const r of page.body.requests) if (r.conversationId) logged.set(r.conversationId, [r, ...(logged.get(r.conversationId) ?? [])]);
    before = `?before=${page.body.requests.at(-1).id}`;
  }
  for (const call of calls) {
    if (!call.conversation || !call.path.endsWith('/messages') || call.status !== 200 || call.aiTokens !== undefined) continue;
    const entry = logged.get(call.conversation)?.shift();
    if (!entry) continue;
    call.aiTokens = entry.inputTokens + entry.outputTokens;
    call.aiMs = entry.aiCalls.reduce((sum, ai) => sum + ai.durationMs, 0);
    call.aiFailed = entry.aiCalls.some((ai) => !ai.ok);
  }
}
