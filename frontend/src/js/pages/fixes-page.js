import { el } from '../lib/dom.js';
import { draftFor } from '../lib/fix-status.js';
import { fixCard } from '../molecules/fix-card.js';
import { fixForm } from '../organisms/fix-form.js';

const ERRORS = {
  400: 'Please check the form. Something is missing or too long.',
  403: 'Your role cannot do this.',
};

export function fixesPage({ api, viewer }) {
  let fixes = [];
  const list = el('div');
  const form = fixForm({
    onSave: (id, fix) => change(async () => {
      await api.saveFix(id, fix);
      form.fill();
    }, 'Saved. An approver must approve it before the chat uses it.'),
  });

  async function load() {
    fixes = await api.fixes();
    form.setSuggestions(fixes);
    list.replaceChildren(...fixes.map((fix) => fixCard({ fix, role: viewer.role, onApprove: approve, onEdit: edit, onDelete: remove })));
  }

  async function change(job, message) {
    try {
      await job();
      await load();
      form.setStatus(message);
    } catch (error) {
      form.setStatus(ERRORS[error.status] ?? 'Could not save. Please try again.');
    }
  }

  const approve = (fix) => change(() => api.approveFix(fix.id), 'Approved. Ask this problem in the chat to see the answer.');

  function edit(fix) {
    form.fill(fix);
    form.focus('problem');
  }

  function remove(fix) {
    if (form.editingId() === fix.id) form.fill();
    return change(() => api.deleteFix(fix.id), 'Deleted.');
  }

  return {
    label: 'Manage fixes',
    content: el('section', { class: 'two-columns' }, form.element, el('div', {}, el('h2', {}, 'Saved fixes'), list)),
    async open() {
      form.setStatus('');
      await load();
    },
    draft(incident) {
      const { fix, replacesApproved } = draftFor(incident, fixes);
      form.fill(fix);
      form.setAbout([
        incident.solution && `Worked before: ${incident.solution}`,
        replacesApproved && 'The chat keeps using the present fix until this draft is approved.',
      ].filter(Boolean).join(' '));
      form.focus(fix.screen ? 'likelyCause' : 'screen');
    },
    review(id) {
      const card = document.getElementById(`fix-${id}`);
      card?.scrollIntoView({ block: 'center' });
      card?.focus();
    },
  };
}
