import assert from 'node:assert/strict';
import { test } from 'node:test';
import { incidentFromUrl, incidentHref, opensHere, stepsNote } from '../src/js/lib/incident-link.js';

test('link keeps any ticket number whole', () => {
  assert.equal(incidentFromUrl(incidentHref('INC/7#2').slice(1)), 'INC/7#2');
  assert.equal(incidentFromUrl('?screen=BIL-01'), null);
});

test('plain click opens here, new tab click is left to the browser', () => {
  assert.equal(opensHere({ button: 0 }), true);
  assert.equal(opensHere({ button: 0, ctrlKey: true }), false);
  assert.equal(opensHere({ button: 1 }), false);
});

test('page says when the steps were not written in the ticket', () => {
  assert.equal(stepsNote({ steps: ['a'], stepsWritten: true }), null);
  assert.match(stepsNote({ steps: ['a'], stepsWritten: false }), /not written/);
  assert.match(stepsNote({ steps: [], stepsWritten: false }), /No steps/);
});
