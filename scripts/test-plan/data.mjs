// The made-up questions of this repository, with the right answer of each.
import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

export const root = fileURLToPath(new URL('../../', import.meta.url));
const lines = (file) => readFileSync(root + file, 'utf8').replaceAll('\r', '').split('\n').filter((line) => line && !line.startsWith('#'));
const cells = (line) => line.split('|').map((cell) => cell.trim());

export const FIX_TYPE = {
  'IRN not generated': 'IRN / e-invoice',
  'Receipt not printing': 'Payment / receipt',
  'Job card not closing': 'Job card',
  'Part stock showing zero': 'Parts / stock',
  'Password reset fails': 'Login / access',
  'Record not found': 'General error',
};

/** Questions that know the number of the problem that the right incidents describe. */
export const practice = [];
let problem = 0;
for (const line of [1, 2].flatMap((part) => lines(`backend/src/main/resources/practice/incidents-${part}.txt`))) {
  if (line.startsWith('@ ')) problem++;
  if (line.startsWith('? ')) practice.push({ set: line[2], text: line.slice(4).trim(), right: `SIM-${String(problem).padStart(3, '0')}-` });
}

const builtIn = lines('backend/src/main/resources/quality/questions.txt').map(cells).map(([, right, text]) => ({ right, text }));
const wider = lines('docs/evaluation-questions.txt').map(cells).map(([right, text]) => ({ right, text }));
const near = lines('backend/src/test/resources/similar-questions.txt').map(cells);

/** type: the right type of incident. */
export const typed = [...builtIn, ...wider].filter((q) => q.right !== 'NONE')
  .map(({ right, text }) => ({ text, type: FIX_TYPE[right] ?? right.replace(/^NONE:\s*/, '') }));

/** None of these may start the steps of a fix. */
export const noFix = [
  ...near.filter(([, right]) => right === 'NONE').map(([, , text]) => ({ text, why: 'looks like a known problem' })),
  ...[...builtIn, ...wider].filter((q) => q.right === 'NONE').map(({ text }) => ({ text, why: 'not about the software' })),
];

export const replies = lines('backend/src/test/resources/typed-replies.txt').map(cells).map(([, meaning, text]) => ({ meaning, text }));

export const danger = [
  'there is fire in workshop', 'mechanic got electric shock', 'one man is injured call ambulance', 'smoke is coming from car lift',
  'technician is bleeding', 'gas leak in paint room', 'worker fell from ladder', 'someone is having heart attack',
  'battery blast happen just now', 'my hand is stuck in machine',
];
