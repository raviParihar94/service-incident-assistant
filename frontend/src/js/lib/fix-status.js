/** Decides from the fixes of a type what a Top 15 card says and what its button does. */
export function boardState(incident, fixes, viewer) {
  const draft = fixes.find((fix) => fix.type === incident.type && fix.status === 'DRAFT');
  if (draft) {
    const review = canApprove(draft, viewer);
    return { text: 'Draft waiting for approval', waiting: true, action: review ? 'Review draft' : 'Edit draft', reviewId: review ? draft.id : null };
  }
  return { text: incident.hasFix ? 'Approved fix in use' : 'No fix yet', waiting: false, action: 'Draft fix', reviewId: null };
}

/** What the form starts with: the open draft, a copy of the approved fix, or only the problem name. */
export function draftFor(incident, fixes) {
  const sameType = fixes.filter((fix) => fix.type === incident.type);
  const draft = sameType.find((fix) => fix.status === 'DRAFT');
  if (draft) return { fix: draft, replacesApproved: false };
  const approved = sameType.find((fix) => fix.status === 'APPROVED');
  if (approved) return { fix: changeOf(approved), replacesApproved: true };
  return { fix: { id: null, problem: incident.title, type: incident.type, steps: [{}] }, replacesApproved: false };
}

export function fixStatusLine(fix, viewer) {
  if (fix.status === 'RETIRED') return { text: 'Not in use. An approver can use it again.', tone: '' };
  if (fix.status === 'APPROVED') return { text: `Approved by ${fix.approvedBy}. The chat is using this fix.`, tone: 'ok' };
  const changed = fix.changedBy && fix.changedBy !== fix.createdBy ? `, changed by ${fix.changedBy}` : '';
  const waiting = viewer.role === 'APPROVER' && isOwn(fix, viewer) ? 'You worked on it, so another approver has to approve it.' : 'Waiting for approval.';
  return { text: `Added by ${fix.createdBy}${changed}. ${waiting}`, tone: 'wait' };
}

/** Demo fixes have branches that the form cannot create, so they cannot be edited. */
export const canEdit = (fix) => fix.createdBy !== 'demo' && fix.status !== 'RETIRED';

/** An approved fix stays as it is. A change to it starts as a copy, and the chat keeps the old one until the copy is approved. */
export const changeOf = (fix) => (fix.status === 'DRAFT' ? fix : { ...fix, id: null });

export const canDelete = (fix) => fix.status === 'DRAFT';

export const canRetire = (fix, viewer) => viewer.role === 'APPROVER' && fix.status === 'APPROVED';

const isOwn = (fix, viewer) => [fix.createdBy, fix.changedBy].includes(viewer.name);

/** Nobody approves their own work. The server checks this too. */
export const canApprove = (fix, viewer) => viewer.role === 'APPROVER' && fix.status !== 'APPROVED' && !isOwn(fix, viewer);
