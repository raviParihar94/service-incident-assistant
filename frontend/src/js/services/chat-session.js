const MOVED_AHEAD = 'This chat has moved ahead. Please use the latest buttons.';
const NOT_WORKING = 'The service is not working right now. Please try again, or raise a ticket.';

/** State of the running conversation. Knows nothing about the screen and calls onChange after a change. */
export function createChatSession({ api, screen = null, onChange }) {
  const state = { chat: null, busy: false, error: null };

  async function run(job) {
    if (state.busy) return false;
    state.busy = true;
    state.error = null;
    onChange(state);
    try {
      state.chat = await job();
    } catch (error) {
      state.error = error.status === 409 ? MOVED_AHEAD : NOT_WORKING;
    }
    state.busy = false;
    onChange(state);
    addSimpleWords();
    return true;
  }

  /** The approved answer appears at once. Simpler words from the AI are added below when they are ready. */
  async function addSimpleWords() {
    const asked = state.chat;
    if (asked?.messages.at(-1)?.kind !== 'EXPLAIN') return;
    const answer = await api.simpleWords(asked.id).catch(() => null);
    if (!answer || state.busy || state.chat !== asked) return;
    state.chat = answer;
    onChange(state);
  }

  return {
    state,
    ask: (text) => run(async () => {
      const chat = await api.startChat(screen);
      return api.sendMessage(chat.id, { text });
    }),
    reply: (text) => run(() => api.sendMessage(state.chat.id, { text })),
    press: (action) => run(() => api.sendMessage(state.chat.id, { action })),
    open: (id) => run(() => api.openChat(id)),
    reset() {
      state.chat = null;
      state.error = null;
      onChange(state);
    },
  };
}
