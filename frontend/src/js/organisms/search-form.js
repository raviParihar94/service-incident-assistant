import { el } from '../lib/dom.js';
import { button } from '../atoms/button.js';

export function searchForm({ onSearch }) {
  const text = el('textarea', {
    class: 'search__text', maxlength: 500, 'aria-label': 'Your problem', placeholder: 'Example: IRN not generated',
    onKeydown: (event) => {
      if (event.key !== 'Enter' || event.shiftKey || event.isComposing) return;
      event.preventDefault();
      element.requestSubmit();
    },
  });
  const element = el('form', {
    class: 'search',
    onSubmit: (event) => {
      event.preventDefault();
      if (text.value.trim()) onSearch(text.value.trim());
    },
  }, text, button({ label: 'Find fix', type: 'submit', variant: 'main' }));
  return {
    element,
    clear() {
      text.value = '';
      text.focus();
    },
  };
}
