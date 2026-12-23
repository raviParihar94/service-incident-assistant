const ANSWER = 'Or type your answer here';
const HINTS = {
  NEW: 'Type the screen name and the error message',
  CHOOSING: ANSWER,
  COLLECTING: ANSWER,
  GUIDING: ANSWER,
};

/** When the user can type in the running chat. A chat with only the greeting has no question yet. */
export function replyBox(chat) {
  const visible = Boolean(chat) && chat.messages.length > 1 && chat.state in HINTS;
  return { visible, hint: visible ? HINTS[chat.state] : ANSWER };
}
