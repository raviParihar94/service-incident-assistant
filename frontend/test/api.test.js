import assert from 'node:assert/strict';
import { beforeEach, test } from 'node:test';
import { api } from '../src/js/services/api.js';

beforeEach(() => {
  globalThis.document = { cookie: '' };
  globalThis.location = { href: '/' };
});

test('sample file comes as a file, not as text', async () => {
  globalThis.fetch = async () => new Response(new Uint8Array([80, 75, 3, 4, 255]));
  const file = await api.sampleFile();
  assert.deepEqual([...new Uint8Array(await file.arrayBuffer())], [80, 75, 3, 4, 255]);
});

test('download after the login has ended opens the login page', async () => {
  globalThis.fetch = async () => new Response('', { status: 401 });
  await assert.rejects(api.sampleFile(), { status: 401 });
  assert.equal(globalThis.location.href, '/login');
});

test('the message written by the server reaches the page', async () => {
  globalThis.fetch = async () => new Response('{"detail":"These columns are missing: Type."}', { status: 400 });
  await assert.rejects(api.stats(), { detail: 'These columns are missing: Type.' });
});
