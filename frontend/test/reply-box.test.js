import assert from 'node:assert/strict';
import { test } from 'node:test';
import { replyBox } from '../src/js/lib/reply-box.js';

const chat = (state, count = 3) => ({ state, messages: Array(count).fill({ kind: 'TEXT' }) });

test('the user can answer when the bot did not understand', () => {
  assert.equal(replyBox(chat('NEW')).visible, true);
  assert.match(replyBox(chat('NEW')).hint, /screen name/);
});

test('the user can answer while the bot waits for a choice or a step', () => {
  for (const state of ['CHOOSING', 'COLLECTING', 'GUIDING']) assert.equal(replyBox(chat(state)).visible, true);
});

test('there is nothing to answer before a question, after a solution or after a ticket', () => {
  assert.equal(replyBox(null).visible, false);
  assert.equal(replyBox(chat('NEW', 1)).visible, false);
  assert.equal(replyBox(chat('RESOLVED')).visible, false);
  assert.equal(replyBox(chat('ESCALATED')).visible, false);
});
