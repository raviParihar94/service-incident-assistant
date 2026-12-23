import assert from 'node:assert/strict';
import { test } from 'node:test';
import { triad, weakest } from '../src/js/lib/triad.js';

const report = { relevance: 93, answerRelevance: 81 };

test('groundedness is the share of steps found in the approved fix', () => {
  assert.equal(triad(report, { stepsChecked: 4, stepsGrounded: 3 })[1].percent, 75);
});

test('a value that was never measured is shown as unknown, not as zero', () => {
  const parts = triad({ relevance: 78, answerRelevance: null }, { stepsChecked: 0, stepsGrounded: 0 });
  assert.deepEqual(parts.map((part) => part.percent), [78, null, null]);
  assert.equal(weakest(parts).percent, 78);
});

test('the weakest part is named with what to do about it', () => {
  const part = weakest(triad(report, { stepsChecked: 5, stepsGrounded: 5 }));
  assert.equal(part.name, 'Answer relevance');
  assert.ok(part.advice);
});

test('nothing is called weak when everything is right', () => {
  assert.equal(weakest(triad({ relevance: 100, answerRelevance: 100 }, { stepsChecked: 1, stepsGrounded: 1 })), null);
});

test('one invented step matters more than a lower score elsewhere', () => {
  assert.equal(weakest(triad({ relevance: 50, answerRelevance: 50 }, { stepsChecked: 10, stepsGrounded: 9 })).name, 'Groundedness');
});
