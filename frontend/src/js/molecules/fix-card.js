import { el } from '../lib/dom.js';
import { canApprove, canDelete, canEdit, canRetire, fixStatusLine } from '../lib/fix-status.js';
import { button } from '../atoms/button.js';
import { note } from '../atoms/text.js';

/** Works only on the second click, so one wrong click does no harm. */
function buttonWithConfirm(label, onConfirm) {
  const confirm = `Confirm ${label.toLowerCase()}`;
  const element = button({
    label,
    onClick: () => {
      if (element.textContent === confirm) onConfirm();
      else element.textContent = confirm;
    },
  });
  return element;
}

export function fixCard({ fix, viewer, onApprove, onEdit, onRetire, onDelete }) {
  const status = fixStatusLine(fix, viewer);
  const about = [fix.type, fix.screen, fix.errorCode, fix.audience === 'INTERNAL' && 'only our team'].filter(Boolean).join(', ');
  return el('div', { class: 'fix-card', id: `fix-${fix.id}`, tabindex: '-1' },
    el('p', { class: 'fix-card__title' }, fix.problem),
    el('p', { class: 'fix-card__line' }, about),
    el('ol', { class: 'fix-card__steps' }, fix.steps.map((step) => el('li', {}, step.instruction))),
    note(status.text, status.tone),
    el('div', { class: 'chips' },
      canApprove(fix, viewer) && button({ label: fix.status === 'RETIRED' ? 'Use again' : 'Approve', variant: 'main', onClick: () => onApprove(fix) }),
      canEdit(fix) && button({ label: fix.status === 'DRAFT' ? 'Edit' : 'Draft a change', onClick: () => onEdit(fix) }),
      canRetire(fix, viewer) && buttonWithConfirm('Take out of use', () => onRetire(fix)),
      canDelete(fix) && buttonWithConfirm('Delete', () => onDelete(fix))));
}
