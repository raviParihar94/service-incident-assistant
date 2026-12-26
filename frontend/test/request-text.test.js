import assert from 'node:assert/strict';
import { test } from 'node:test';
import { aboutLine, aiLine, callLine } from '../src/js/lib/request-text.js';

const call = { purpose: 'QUESTION', model: 'm', inputTokens: 12, outputTokens: 0, durationMs: 40, ok: true, remembered: false };
const request = { user: 'dealer', input: 'TYPED', durationMs: 90, inputTokens: 12, outputTokens: 0, aiCalls: [call] };

test('zero tokens always have a reason', () => {
  assert.equal(aiLine(request), '12 + 0 AI tokens');
  assert.equal(aiLine({ ...request, aiCalls: [] }), 'AI not used');
  assert.match(aiLine({ ...request, inputTokens: 0, aiCalls: [{ ...call, remembered: true }] }), /remembered/);
  assert.equal(aiLine({ ...request, aiCalls: [call, { ...call, ok: false }] }), 'AI did not answer');
});

test('a call says what the AI was used for', () => {
  assert.equal(callLine(call), 'm, meaning of the question: 12 tokens in, 0 out, 40 ms');
  assert.equal(callLine({ ...call, ok: false }), 'm, meaning of the question: no answer after 40 ms');
});

test('the short line names user, kind and time', () => {
  assert.equal(aboutLine(request, '1 Dec'), '1 Dec · dealer · typed · 90 ms · 12 + 0 AI tokens');
});
