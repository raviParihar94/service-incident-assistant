import { el } from '../lib/dom.js';
import { button } from '../atoms/button.js';

export function stepField({ instruction = '', explanation = '', onRemove }) {
  const title = el('span');
  const what = el('input', {
    class: 'input', value: instruction, required: true, maxlength: 300, placeholder: 'What should the user do?', 'aria-label': 'Step',
  });
  const more = el('input', {
    class: 'input', value: explanation, maxlength: 400, placeholder: 'Extra explanation (optional)', 'aria-label': 'Extra explanation',
  });
  const remove = button({ label: 'Remove', onClick: () => onRemove(step) });
  const step = {
    element: el('div', { class: 'step-field' }, el('div', { class: 'step-field__head' }, title, remove), what, more),
    setNumber(number, removable) {
      title.textContent = `Step ${number}`;
      remove.hidden = !removable;
    },
    value: () => ({ instruction: what.value.trim(), explanation: more.value.trim() }),
    focus: () => what.focus(),
  };
  return step;
}
