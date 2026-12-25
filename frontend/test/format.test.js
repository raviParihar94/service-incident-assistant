import assert from 'node:assert/strict';
import { test } from 'node:test';
import { formatDays, formatPeriod, plural, shortList } from '../src/js/lib/format.js';

test('one month is written once, two months with "to"', () => {
  assert.equal(formatPeriod('2026-11-02', '2026-11-27'), 'Nov 2026');
  assert.equal(formatPeriod('2026-10-02', '2026-11-27'), 'Oct 2026 to Nov 2026');
});

test('a range of days, and a single day', () => {
  assert.equal(formatDays('2026-11-02', '2026-12-01'), '2 Nov to 1 Dec');
  assert.equal(formatDays('2026-12-01', '2026-12-01'), '1 Dec');
});

test('only one is singular', () => {
  assert.equal(plural(1, 'incident'), '1 incident');
  assert.equal(plural(0, 'incident'), '0 incidents');
});

test('long ticket list is shortened', () => {
  assert.equal(shortList(['A', 'B', 'C']), 'A, B, C');
  assert.equal(shortList(['A', 'B', 'C', 'D', 'E']), 'A, B, C and 2 more');
});
