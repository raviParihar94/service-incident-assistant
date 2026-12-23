import assert from 'node:assert/strict';
import { test } from 'node:test';
import { addedText, checkLines, fileProblem } from '../src/js/lib/upload-summary.js';

const report = { rows: 10, ready: 6, solved: 4, withSolution: 4, alreadySaved: 1, newTypes: [], ignoredColumns: [], problemCount: 3 };

test('only .xlsx files up to 5 MB are sent', () => {
  assert.equal(fileProblem({ name: 'Report.XLSX', size: 1000 }), null);
  assert.match(fileProblem({ name: 'report.xls', size: 1000 }), /\.xlsx/);
  assert.match(fileProblem({ name: 'report.xlsx', size: 6 * 1024 * 1024 }), /5 MB/);
  assert.match(fileProblem(undefined), /Choose/);
});

test('check result names new types and columns that are not read', () => {
  const lines = checkLines({ ...report, newTypes: ['Job crad'], ignoredColumns: ['Customer Name'] }).join(' ');
  assert.match(lines, /Job crad/);
  assert.match(lines, /Customer Name/);
  assert.match(lines, /1 incident is already saved/);
  assert.match(lines, /3 rows have a problem/);
});

test('nothing extra is said when the file is clean', () => {
  assert.deepEqual(checkLines({ ...report, solved: 6, withSolution: 6, alreadySaved: 0, problemCount: 0 }), []);
});

test('open incidents are saved but not shown in the chat', () => {
  assert.match(checkLines(report).join(' '), /2 incidents are not resolved/);
});

test('says how many solved incidents have a solution that helps', () => {
  assert.match(checkLines({ ...report, withSolution: 1 }).join(' '), /1 of 4 solved incidents says how it was solved/);
});

test('added text uses the right word', () => {
  assert.equal(addedText({ ready: 1 }), '1 incident added. The chat can use it now.');
  assert.equal(addedText({ ready: 0 }), 'No new incident was added.');
});
