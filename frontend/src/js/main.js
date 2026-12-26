import { api } from './services/api.js';
import { incidentFromUrl } from './lib/incident-link.js';
import { accuracyPage } from './pages/accuracy-page.js';
import { chatPage } from './pages/chat-page.js';
import { fixesPage } from './pages/fixes-page.js';
import { requestsPage } from './pages/requests-page.js';
import { uploadPage } from './pages/upload-page.js';
import { appTemplate } from './templates/app-template.js';

const viewer = await api.me();
const pages = {
  chat: chatPage({
    api,
    viewer,
    screen: new URLSearchParams(location.search).get('screen'), // Help link: /?screen=BIL-01
    onDraft: async (incident) => {
      await show('fixes');
      pages.fixes.draft(incident);
    },
    onReview: async (id) => {
      await show('fixes');
      pages.fixes.review(id);
    },
  }),
};
if (viewer.role !== 'DEALER') {
  Object.assign(pages, {
    fixes: fixesPage({ api, viewer }),
    upload: uploadPage({ api, viewer }),
    accuracy: accuracyPage({ api }),
    requests: requestsPage({ api }),
  });
}

let current = 'chat';
const template = appTemplate({
  viewer,
  pages,
  onNavigate: (name) => show(name === current ? 'chat' : name),
  onNewChat: async () => {
    pages.chat.newChat();
    await show('chat');
  },
  onLogout: async () => {
    await api.logout().catch(() => {});
    location.href = '/login?logout';
  },
});

async function show(name) {
  current = name;
  template.show(name);
  scrollTo(0, 0);
  await pages[name].open();
}

document.body.append(...template.elements);
pages.chat.start();
await show('chat');

const linked = incidentFromUrl(location.search);
if (linked) pages.chat.openIncident(linked);
