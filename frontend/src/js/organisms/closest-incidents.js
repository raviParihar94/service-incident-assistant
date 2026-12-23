import { note } from '../atoms/text.js';
import { incidentRow } from '../molecules/incident-row.js';

const SHOWN = 5;

export function closestIncidents(chat, onOpen) {
  const incidents = chat?.matches ?? [];
  if (!incidents.length) return [note('No similar past incident found.')];
  return incidents.slice(0, SHOWN).map((incident) => incidentRow(incident, onOpen));
}
