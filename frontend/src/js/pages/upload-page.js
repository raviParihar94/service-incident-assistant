import { el, saveFile } from '../lib/dom.js';
import { plural } from '../lib/format.js';
import { addedText, fileProblem } from '../lib/upload-summary.js';
import { button } from '../atoms/button.js';
import { note } from '../atoms/text.js';
import { field } from '../molecules/field.js';
import { uploadReport } from '../organisms/upload-report.js';

const SOURCES = [
  ['', 'Choose one'],
  ['SYNTHETIC', 'Sample data (made up)'],
  ['REAL', 'Real incidents: we have written permission, and names and addresses are removed'],
];

/** Pehle jaanch, phir jodna. File badle to dobara jaanch zaroori hai. */
export function uploadPage({ api, viewer }) {
  const canAdd = viewer.role === 'APPROVER';
  const file = field({ label: 'Excel file', hint: 'Only .xlsx, up to 5 MB and 5000 incidents. The first sheet is read.', type: 'file', accept: '.xlsx', onChange: startAgain });
  const source = field({ label: 'What is in this file?', tag: 'select', options: SOURCES, onChange: showAdd });
  const status = el('p', { class: 'fix-form__status', role: 'status' });
  const sample = button({ label: 'Download sample file', onClick: downloadSample });
  const report = el('div', { class: 'upload__report' });
  const check = button({ label: 'Check file', variant: 'main', onClick: () => run('Checking the file...', checkFile) });
  const add = button({ label: 'Add', variant: 'main', onClick: () => run('Adding incidents...', addFile) });
  const addBox = el('div', { class: 'upload__add', hidden: true }, source.element, el('div', { class: 'chips' }, add));
  const chosen = () => file.control.files[0];
  let checked = null;

  function startAgain() {
    checked = null;
    report.replaceChildren();
    addBox.hidden = true;
    status.textContent = '';
  }

  function showAdd() {
    addBox.hidden = !canAdd || !checked?.ready;
    add.textContent = `Add ${plural(checked?.ready ?? 0, 'incident')}`;
    add.disabled = !source.control.value;
  }

  async function run(message, job) {
    const controls = [check, add, file.control, source.control];
    controls.forEach((control) => { control.disabled = true; });
    status.textContent = message;
    try {
      status.textContent = await job();
    } catch (error) {
      status.textContent = error.detail ?? 'Could not read the file. Choose it again and try once more.';
    }
    controls.forEach((control) => { control.disabled = false; });
    showAdd();
  }

  async function downloadSample() {
    status.textContent = 'Making the sample file...';
    try {
      saveFile(await api.sampleFile(), 'incidents-sample.xlsx');
      status.textContent = 'Sample file is ready. Save it if your browser asks, or look in your Downloads folder.';
    } catch {
      status.textContent = 'Could not download the sample file. Please try again.';
    }
  }

  async function checkFile() {
    startAgain();
    const problem = fileProblem(chosen());
    if (problem) return problem;
    checked = await api.checkUpload(chosen());
    report.replaceChildren(...uploadReport(checked));
    source.control.value = '';
    if (!checked.ready) return 'There is nothing new to add from this file.';
    return canAdd ? 'Check finished. Nothing is saved yet.' : 'Check finished. Nothing is saved. Give this file to an approver to add it.';
  }

  async function addFile() {
    const result = await api.addUpload(chosen(), source.control.value);
    startAgain();
    file.control.value = '';
    return addedText(result);
  }

  return {
    label: 'Upload Excel',
    content: el('section', { class: 'upload' },
      el('div', { class: 'upload__form' },
        el('h2', {}, 'Upload past incidents'),
        note('The file is checked first, so you can see what will be added. The file itself is not kept.'),
        file.element,
        el('div', { class: 'chips' }, check, sample),
        status),
      report,
      addBox),
    async open() {
      if (!checked) status.textContent = '';
    },
  };
}
