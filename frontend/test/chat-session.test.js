import assert from 'node:assert/strict';
import { test } from 'node:test';
import { createChatSession } from '../src/js/services/chat-session.js';

const chat = (kind, id = 'c1') => ({ id, messages: [{ kind }] });
const session = (api) => createChatSession({ api: { startChat: async () => chat('TEXT'), simpleWords: async () => null, ...api }, onChange() {} });

test('a new question starts a new chat and sends the text', async () => {
  const sent = [];
  const s = session({ sendMessage: async (id, message) => { sent.push([id, message]); return chat('STEP'); } });
  await s.ask('irn missing');
  assert.deepEqual(sent, [['c1', { text: 'irn missing' }]]);
  assert.equal(s.state.chat.messages[0].kind, 'STEP');
});

test('a second click is ignored while the first is running', async () => {
  let calls = 0;
  const s = session({ sendMessage: async () => { calls += 1; return chat('STEP'); } });
  const first = s.ask('a');
  assert.equal(await s.ask('b'), false);
  await first;
  assert.equal(calls, 1);
});

test('an old button keeps the chat and shows a message', async () => {
  let fail = false;
  const s = session({ sendMessage: async () => { if (fail) throw Object.assign(new Error(), { status: 409 }); return chat('STEP'); } });
  await s.ask('a');
  fail = true;
  await s.press('opt:0');
  assert.match(s.state.error, /moved ahead/);
  assert.equal(s.state.chat.messages[0].kind, 'STEP');
  assert.equal(s.state.busy, false);
});

test('late simple words are dropped when the user moved ahead', async () => {
  let release;
  const late = new Promise((resolve) => { release = resolve; });
  const replies = [chat('EXPLAIN'), chat('STEP')];
  const s = session({ sendMessage: async () => replies.shift(), simpleWords: () => late });
  await s.ask('a');
  await s.press('opt:0');
  release(chat('AI'));
  await late;
  await new Promise(setImmediate);
  assert.equal(s.state.chat.messages[0].kind, 'STEP');
});
