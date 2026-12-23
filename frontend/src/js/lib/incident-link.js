/** Har purane incident ka apna link hai, isliye use naye tab mein khol ya kisi ko bhej sakte hain. */
export const incidentHref = (ticketNo) => `/?${new URLSearchParams({ incident: ticketNo })}`;

export const incidentFromUrl = (search) => new URLSearchParams(search).get('incident');

/** Ctrl+click aur beech wala button browser ka kaam hai: naya tab. */
export const opensHere = ({ button, ctrlKey, metaKey, shiftKey, altKey }) => button === 0 && !ctrlKey && !metaKey && !shiftKey && !altKey;

export function stepsNote({ steps, stepsWritten }) {
  if (!steps.length) return 'No steps or solution were recorded in this incident.';
  if (!stepsWritten) return 'The full steps were not written in this incident. This is taken from its solution note.';
  return null;
}
