import { el } from '../lib/dom.js';
import { button } from '../atoms/button.js';
import { note } from '../atoms/text.js';

/**
 * The common frame of every page: blue header, buttons, and the place for the page below.
 * pages: { name: { label, hero, content } }; pages with a label get a button.
 */
export function appTemplate({ viewer, pages, onNavigate, onNewChat, onLogout }) {
  const links = Object.entries(pages).filter(([, page]) => page.label)
    .map(([name, page]) => ({ name, page, link: button({ label: page.label, onClick: () => onNavigate(name) }) }));

  const header = el('header', { class: 'hero' }, el('div', { class: 'wrap' },
    el('div', { class: 'hero__top' },
      el('div', { class: 'hero__intro' },
        el('h1', {}, 'Service Incident Assistant'),
        el('p', {}, 'Tell your problem in simple words, with any error code. You get the steps to fix it and the closest past incidents.'),
        // Always visible, because the bot does not recognise every message about danger
        el('p', { class: 'hero__emergency' }, 'Emergency? Call ', el('a', { href: 'tel:112' }, '112'), '. This bot helps only with the software.')),
      el('div', { class: 'hero__tools' },
        el('span', {}, `${viewer.name} (${viewer.role.toLowerCase()})`),
        links.map(({ link }) => link),
        button({ label: 'New chat', onClick: onNewChat }),
        button({ label: 'Log out', onClick: onLogout }))),
    Object.values(pages).map((page) => page.hero)));

  const main = el('main', { class: 'wrap' },
    Object.values(pages).map((page) => page.content),
    el('div', { class: 'footer-note' }, note('Demo with sample data. The incidents and steps are made up. Do not use them on a real system.')));

  return {
    elements: [header, main],
    show(current) {
      for (const [name, page] of Object.entries(pages)) {
        page.content.hidden = name !== current;
        if (page.hero) page.hero.hidden = name !== current;
      }
      for (const { name, page, link } of links) link.textContent = name === current ? 'Back to chat' : page.label;
    },
  };
}
