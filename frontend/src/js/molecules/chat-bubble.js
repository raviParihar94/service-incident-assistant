import { el } from '../lib/dom.js';

export function chatBubble(message) {
  if (message.kind === 'STEP') {
    const { no, total, instruction, question } = message.step;
    return el('div', { class: 'bubble bubble--bot' },
      el('b', { class: 'bubble__title' }, `Step ${no} of ${total}: ${instruction}`), question);
  }
  if (message.kind === 'AI') {
    return el('div', { class: 'bubble bubble--bot' },
      el('small', { class: 'bubble__label note' }, 'In simple words (written by AI)'), message.text);
  }
  return el('div', { class: `bubble bubble--${message.role === 'USER' ? 'user' : 'bot'}` }, message.text);
}
