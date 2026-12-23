/** Ek type ke fixes dekhkar batata hai ki Top 15 card par kya likhna hai aur button kya kare. */
export function boardState(incident, fixes, role) {
  const draft = fixes.find((fix) => fix.type === incident.type && fix.status === 'DRAFT');
  if (draft) {
    const review = role === 'APPROVER';
    return { text: 'Draft waiting for approval', waiting: true, action: review ? 'Review draft' : 'Edit draft', reviewId: review ? draft.id : null };
  }
  return { text: incident.hasFix ? 'Approved fix in use' : 'No fix yet', waiting: false, action: 'Draft fix', reviewId: null };
}

/** Form mein pehle kya bhara ho: chalta draft, warna approved fix ki nakal, warna sirf problem ka naam. */
export function draftFor(incident, fixes) {
  const sameType = fixes.filter((fix) => fix.type === incident.type);
  const draft = sameType.find((fix) => fix.status === 'DRAFT');
  if (draft) return { fix: draft, replacesApproved: false };
  const approved = sameType.find((fix) => fix.status === 'APPROVED');
  if (approved) return { fix: { ...approved, id: null }, replacesApproved: true };
  return { fix: { id: null, problem: incident.title, type: incident.type, steps: [{}] }, replacesApproved: false };
}

export function fixStatusLine(fix) {
  if (fix.status === 'RETIRED') return { text: 'Old fix. A newer approved fix is in use.', tone: '' };
  if (fix.status === 'APPROVED') return { text: `Approved by ${fix.approvedBy}. The chat is using this fix.`, tone: 'ok' };
  return { text: `Added by ${fix.createdBy}. Waiting for approval.`, tone: 'wait' };
}

/** Demo ke fixes mein alag-alag raaste hain jo form nahi bana sakta, isliye unhe edit nahi karte. */
export const canEdit = (fix) => fix.createdBy !== 'demo' && fix.status !== 'RETIRED';

export const canApprove = (fix, role) => role === 'APPROVER' && fix.status === 'DRAFT';
