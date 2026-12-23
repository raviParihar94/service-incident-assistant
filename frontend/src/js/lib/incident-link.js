/** Every past incident has its own link, so it can be opened in a new tab or shared. */
export const incidentHref = (ticketNo) => `/?${new URLSearchParams({ incident: ticketNo })}`;

export const incidentFromUrl = (search) => new URLSearchParams(search).get('incident');

/** Ctrl+click and the middle button belong to the browser: they open a new tab. */
export const opensHere = ({ button, ctrlKey, metaKey, shiftKey, altKey }) => button === 0 && !ctrlKey && !metaKey && !shiftKey && !altKey;

export function stepsNote({ steps, stepsWritten }) {
  if (!steps.length) return 'No steps or solution were recorded in this incident.';
  if (!stepsWritten) return 'The full steps were not written in this incident. This is taken from its solution note.';
  return null;
}
