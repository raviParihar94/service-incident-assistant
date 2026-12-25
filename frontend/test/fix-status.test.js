import assert from 'node:assert/strict';
import { test } from 'node:test';
import { boardState, canApprove, canDelete, canEdit, canRetire, changeOf, draftFor, fixStatusLine } from '../src/js/lib/fix-status.js';

const incident = { type: 'Warranty', title: 'Claim missing', hasFix: true };
const approved = { id: 1, type: 'Warranty', status: 'APPROVED', createdBy: 'team', changedBy: 'team', problem: 'Claim missing', steps: [] };
const team = { name: 'team', role: 'TEAM' };
const approver = { name: 'approver', role: 'APPROVER' };
const draft = { ...approved, id: 2, status: 'DRAFT' };

test('only the approver reviews a waiting draft, the team edits it', () => {
  assert.equal(boardState(incident, [approved, draft], approver).reviewId, 2);
  assert.equal(boardState(incident, [approved, draft], team).action, 'Edit draft');
  assert.equal(boardState(incident, [approved], approver).action, 'Draft fix');
});

test('a draft of another type does not count', () => {
  assert.equal(boardState(incident, [{ ...draft, type: 'Billing' }], team).waiting, false);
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
  assert.equal(canApprove(draft, team), false);
  assert.equal(canApprove(draft, approver), true);
  assert.equal(canApprove(approved, approver), false);
});

test('nobody approves their own work, and the card says why', () => {
  const own = { ...draft, createdBy: 'approver', changedBy: 'approver' };
  assert.equal(canApprove(own, approver), false);
  assert.equal(canApprove({ ...draft, changedBy: 'approver' }, approver), false);
  assert.match(fixStatusLine(own, approver).text, /another approver/i);
  assert.equal(boardState(incident, [own], approver).action, 'Edit draft');
});

test('only a draft can be deleted, only an approver takes a fix out of use and brings it back', () => {
  const retired = { ...approved, status: 'RETIRED' };
  assert.deepEqual([draft, approved, retired].map(canDelete), [true, false, false]);
  assert.equal(canRetire(approved, team), false);
  assert.equal(canRetire(approved, approver), true);
  assert.equal(canRetire(draft, approver), false);
  assert.equal(canApprove(retired, approver), true);
});

test('changing an approved fix starts a copy, changing a draft edits it', () => {
  assert.equal(changeOf(approved).id, null);
  assert.equal(changeOf(draft).id, 2);
});
