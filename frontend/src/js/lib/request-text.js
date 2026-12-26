/** What a logged request says about the AI: how many tokens, and why there may be none. */
export function aiLine({ inputTokens, outputTokens, aiCalls }) {
  if (aiCalls.length === 0) return 'AI not used';
  if (aiCalls.some((call) => !call.ok)) return 'AI did not answer';
  if (aiCalls.every((call) => call.remembered)) return '0 AI tokens, answer remembered';
  return `${inputTokens} + ${outputTokens} AI tokens`;
}

const PURPOSE = {
  QUESTION: 'meaning of the question',
  INCIDENTS: 'meaning of incidents',
  SIMPLER_WORDS: 'simpler words',
};

export function callLine({ purpose, model, inputTokens, outputTokens, durationMs, ok, remembered }) {
  const what = `${model}, ${PURPOSE[purpose]}`;
  if (remembered) return `${what}: remembered, 0 tokens`;
  if (!ok) return `${what}: no answer after ${durationMs} ms`;
  return `${what}: ${inputTokens} tokens in, ${outputTokens} out, ${durationMs} ms`;
}

const INPUT = { TYPED: 'typed', BUTTON: 'button', SIMPLER_WORDS: 'simpler words' };

/** The short line above the question. */
export const aboutLine = (request, time) =>
  [time, request.user, INPUT[request.input], `${request.durationMs} ms`, aiLine(request)].join(' · ');
