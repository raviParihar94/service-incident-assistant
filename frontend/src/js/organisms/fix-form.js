import { el } from '../lib/dom.js';
import { button } from '../atoms/button.js';
import { note } from '../atoms/text.js';
import { field } from '../molecules/field.js';
import { stepField } from '../molecules/step-field.js';

const AUDIENCES = [['ALL', 'Dealers and our team'], ['INTERNAL', 'Only our team']];

const TEXT_FIELDS = ['problem', 'type', 'screen', 'errorCode', 'likelyCause', 'checklist'];
const BLANK = { id: null, phrases: [], audience: 'ALL', steps: [{}] };

function title(fix) {
  if (!fix) return 'Add a new fix';
  return fix.id ? 'Edit fix' : 'Draft a fix';
}

export function fixForm({ onSave }) {
  const fields = {
    problem: field({ label: 'Problem', hint: 'Write it the way a user will say it', required: true, maxlength: 120, list: 'known-problems', placeholder: 'Warranty claim not showing' }),
    phrases: field({ label: 'Other ways users may say it', hint: 'One on each line', tag: 'textarea', rows: 2, maxlength: 600, placeholder: 'claim not visible' }),
    type: field({ label: 'Issue type', required: true, maxlength: 60, list: 'known-types', placeholder: 'Warranty' }),
    screen: field({ label: 'Screen', required: true, maxlength: 60, placeholder: 'Claim list' }),
    errorCode: field({ label: 'Error code, if any', maxlength: 40, placeholder: 'ERR-200' }),
    likelyCause: field({ label: 'Likely cause', maxlength: 300, placeholder: 'A filter is on, so the claim is hidden' }),
    checklist: field({ label: 'If not solved, ask the user to give', maxlength: 160, placeholder: 'Claim no., screenshot' }),
    audience: field({ label: 'Who can see this fix', tag: 'select', options: AUDIENCES }),
  };
  const heading = el('h2');
  const about = note('');
  const status = el('p', { class: 'fix-form__status', role: 'status' });
  const stepList = el('div', { class: 'fix-form__steps' });
  const problems = el('datalist', { id: 'known-problems' });
  const types = el('datalist', { id: 'known-types' });
  let steps = [];
  let editingId = null;

  function drawSteps() {
    stepList.replaceChildren(...steps.map((step) => step.element));
    steps.forEach((step, index) => step.setNumber(index + 1, steps.length > 1));
  }

  function newStep({ instruction, explanation } = {}) {
    return stepField({
      instruction,
      explanation: explanation ?? '',
      onRemove: (removed) => {
        steps = steps.filter((step) => step !== removed);
        drawSteps();
      },
    });
  }

  function fill(fix) {
    const values = { ...BLANK, ...fix };
    editingId = values.id;
    for (const name of TEXT_FIELDS) fields[name].control.value = values[name] ?? '';
    fields.phrases.control.value = values.phrases.join('\n');
    fields.audience.control.value = values.audience;
    steps = values.steps.map(newStep);
    drawSteps();
    heading.textContent = title(fix);
    about.textContent = '';
    status.textContent = '';
  }

  function read() {
    const values = Object.fromEntries(Object.entries(fields).map(([name, { control }]) => [name, control.value.trim()]));
    const phrases = values.phrases.split('\n').map((line) => line.trim()).filter(Boolean);
    return { ...values, phrases, steps: steps.map((step) => step.value()) };
  }

  const element = el('form', {
    class: 'fix-form',
    onSubmit: (event) => {
      event.preventDefault();
      onSave(editingId, read());
    },
  },
  heading, about, fields.problem.element, fields.phrases.element,
  el('div', { class: 'fix-form__row' }, fields.type.element, fields.screen.element, fields.errorCode.element),
  fields.likelyCause.element, stepList,
  button({
    label: 'Add one more step',
    onClick: () => {
      steps.push(newStep());
      drawSteps();
      steps.at(-1).focus();
    },
  }),
  fields.checklist.element, fields.audience.element,
  el('div', { class: 'chips' }, button({ label: 'Save for approval', type: 'submit', variant: 'main' }), button({ label: 'Clear', onClick: () => fill() })),
  status, problems, types);
  fill();

  const optionsOf = (values) => [...new Set(values)].map((value) => el('option', { value }));
  return {
    element,
    fill,
    editingId: () => editingId,
    focus: (name) => fields[name].control.focus(),
    setAbout: (text) => { about.textContent = text; },
    setStatus: (text) => { status.textContent = text; },
    setSuggestions(fixes) {
      problems.replaceChildren(...optionsOf(fixes.map((fix) => fix.problem)));
      types.replaceChildren(...optionsOf(fixes.map((fix) => fix.type)));
    },
  };
}
