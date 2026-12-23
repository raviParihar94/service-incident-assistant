import assert from 'node:assert/strict';
import { test } from 'node:test';
import { boardState, canApprove, canEdit, draftFor } from '../src/js/lib/fix-status.js';

const incident = { type: 'Warranty', title: 'Claim missing', hasFix: true };
const approved = { id: 1, type: 'Warranty', status: 'APPROVED', createdBy: 'team', problem: 'Claim missing', steps: [] };
const draft = { ...approved, id: 2, status: 'DRAFT' };

test('only the approver reviews a waiting draft, the team edits it', () => {
  assert.equal(boardState(incident, [approved, draft], 'APPROVER').reviewId, 2);
  assert.equal(boardState(incident, [approved, draft], 'TEAM').action, 'Edit draft');
  assert.equal(boardState(incident, [approved], 'APPROVER').action, 'Draft fix');
});

test('a draft of another type does not count', () => {
  assert.equal(boardState(incident, [{ ...draft, type: 'Billing' }], 'TEAM').waiting, false);
});

test('drafting over an approved fix makes a copy, so the chat keeps the old one', () => {
  const { fix, replacesApproved } = draftFor(incident, [approved]);
  assert.equal(fix.id, null);
  assert.equal(replacesApproved, true);
  assert.equal(draftFor(incident, [approved, draft]).fix.id, 2);
  assert.equal(draftFor(incident, []).fix.problem, 'Claim missing');
});

test('demo and old fixes cannot be edited, only drafts can be approved', () => {
  assert.equal(canEdit({ ...approved, createdBy: 'demo' }), false);
  assert.equal(canEdit({ ...approved, status: 'RETIRED' }), false);
  assert.equal(canApprove(draft, 'TEAM'), false);
  assert.equal(canApprove(draft, 'APPROVER'), true);
  assert.equal(canApprove(approved, 'APPROVER'), false);
});
