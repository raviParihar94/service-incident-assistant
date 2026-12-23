import { el } from '../lib/dom.js';
import { canApprove, canEdit, fixStatusLine } from '../lib/fix-status.js';
import { button } from '../atoms/button.js';
import { note } from '../atoms/text.js';

export function fixCard({ fix, role, onApprove, onEdit, onDelete }) {
  const status = fixStatusLine(fix);
  const about = [fix.type, fix.screen, fix.errorCode, fix.audience === 'INTERNAL' && 'only our team'].filter(Boolean).join(', ');
  const remove = button({
    label: 'Delete',
    onClick: () => {
      if (remove.textContent === 'Delete') remove.textContent = 'Confirm delete';
      else onDelete(fix);
    },
  });
  return el('div', { class: 'fix-card', id: `fix-${fix.id}`, tabindex: '-1' },
    el('p', { class: 'fix-card__title' }, fix.problem),
    el('p', { class: 'fix-card__line' }, about),
    el('ol', { class: 'fix-card__steps' }, fix.steps.map((step) => el('li', {}, step.instruction))),
    note(status.text, status.tone),
    el('div', { class: 'chips' },
      canApprove(fix, role) && button({ label: 'Approve', variant: 'main', onClick: () => onApprove(fix) }),
      canEdit(fix) && button({ label: 'Edit', onClick: () => onEdit(fix) }),
      remove));
}
