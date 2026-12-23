import { el } from '../lib/dom.js';
import { replyBox } from '../lib/reply-box.js';
import { button } from '../atoms/button.js';
import { chatBubble } from '../molecules/chat-bubble.js';

/** These appear in the solution panel, not in the chat. */
const SHOWN_IN_SOLUTION = ['PAST', 'DRAFT'];

export function chatLog({ onReply, onPress }) {
  const log = el('div', { class: 'chat-log', role: 'log', 'aria-live': 'polite', 'aria-label': 'Chat', tabindex: '0' });
  const text = el('input', { class: 'input', autocomplete: 'off', maxlength: 500, 'aria-label': 'Your answer' });
  const form = el('form', {
    class: 'reply',
    onSubmit: (event) => {
      event.preventDefault();
      const reply = text.value.trim();
      if (!reply || log.hasAttribute('aria-busy')) return;
      text.value = '';
      onReply(reply);
    },
  }, text, button({ label: 'Send', type: 'submit' }));

  function render({ chat, busy, error }) {
    log.toggleAttribute('aria-busy', busy);
    if (busy) return;
    const messages = (chat?.messages ?? []).slice(1); // skip the greeting, the page above already says it
    const buttons = messages.at(-1)?.buttons ?? [];
    log.replaceChildren(
      ...messages.filter((m) => !SHOWN_IN_SOLUTION.includes(m.kind)).map(chatBubble),
      ...(buttons.length ? [el('div', { class: 'chips' }, buttons.map((b) => button({ label: b.label, onClick: () => onPress(b.action) })))] : []),
      ...(error ? [chatBubble({ role: 'BOT', kind: 'TEXT', text: error })] : []));
    const { visible, hint } = replyBox(chat);
    form.hidden = !visible;
    text.placeholder = hint;
    if (visible && chat.state === 'NEW') text.focus({ preventScroll: true }); // typing again is the only way on
    log.scrollTop = log.scrollHeight;
  }

  return { elements: [log, form], render };
}
