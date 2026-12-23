import { plural } from './format.js';

const MAX_SIZE = 5 * 1024 * 1024;
const are = (count) => (count === 1 ? 'is' : 'are');

/** Checks a file before it is sent. null: the file is fine. */
export function fileProblem(file) {
  if (!file) return 'Choose an Excel file first.';
  if (!file.name.toLowerCase().endsWith('.xlsx')) return 'This is not an .xlsx file. Open it in Excel and save it as .xlsx.';
  if (file.size > MAX_SIZE) return 'The file is too big. The limit is 5 MB.';
  return null;
}

/** What the user should know before adding the file. */
export function checkLines({ ready, solved, withSolution, alreadySaved, newTypes, ignoredColumns, problemCount }) {
  const open = ready - solved;
  return [
    problemCount > 0 && `${plural(problemCount, 'row')} ${problemCount === 1 ? 'has' : 'have'} a problem and will not be added.`,
    alreadySaved > 0 && `${plural(alreadySaved, 'incident')} ${are(alreadySaved)} already saved and will be skipped.`,
    open > 0 && `${plural(open, 'incident')} ${are(open)} not resolved or closed yet, so the chat will not show ${open === 1 ? 'it' : 'them'}.`,
    withSolution < solved && `Only ${withSolution} of ${solved} solved incidents ${withSolution === 1 ? 'says' : 'say'} how it was solved. Notes such as "issue resolved" are not shown as a solution.`,
    newTypes.length > 0 && `New types will be made: ${newTypes.join(', ')}. Check the spelling.`,
    ignoredColumns.length > 0 && `These columns are not read or saved: ${ignoredColumns.join(', ')}.`,
  ].filter(Boolean);
}

export function addedText({ ready }) {
  if (ready === 0) return 'No new incident was added.';
  return `${plural(ready, 'incident')} added. The chat can use ${ready === 1 ? 'it' : 'them'} now.`;
}
