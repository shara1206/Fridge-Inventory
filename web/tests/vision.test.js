// The photo reader's request shapes and reply parsing, without touching the network.
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { PROVIDERS, buildRequest, readResponse, stripFences } from '../js/vision.js';
import { parseReceipt } from '../js/parsers.js';
import * as S from './sample-receipts.js';

const img = 'QUJD';

test('gemini request carries the key in a header, never the URL', () => {
  const { url, init } = buildRequest({ provider: 'gemini', apiKey: 'k-123' }, img, 'image/jpeg');
  assert.match(url, /models\/gemini-[^/]+:generateContent$/);
  assert.ok(!url.includes('k-123'));
  assert.equal(init.headers['x-goog-api-key'], 'k-123');
  const body = JSON.parse(init.body);
  assert.equal(body.contents[0].parts[0].inline_data.data, img);
});

test('a model typed in settings overrides the default', () => {
  const { url } = buildRequest({ provider: 'gemini', apiKey: 'k', model: ' my-model ' }, img, 'image/jpeg');
  assert.match(url, /models\/my-model:generateContent$/);
  const claude = buildRequest({ provider: 'claude', apiKey: 'k', model: '' }, img, 'image/jpeg');
  assert.equal(JSON.parse(claude.init.body).model, PROVIDERS.claude.defaultModel);
});

test('openai and claude requests', () => {
  const o = buildRequest({ provider: 'openai', apiKey: 'sk-x' }, img, 'image/jpeg');
  assert.equal(o.init.headers.authorization, 'Bearer sk-x');
  assert.equal(JSON.parse(o.init.body).input[0].content[0].image_url, `data:image/jpeg;base64,${img}`);
  const c = buildRequest({ provider: 'claude', apiKey: 'sk-ant' }, img, 'image/jpeg');
  assert.equal(c.init.headers['x-api-key'], 'sk-ant');
  assert.equal(c.init.headers['anthropic-dangerous-direct-browser-access'], 'true');
});

test('reads the text out of each provider reply', () => {
  assert.equal(readResponse('gemini', 200,
    { candidates: [{ content: { parts: [{ text: 'thinking', thought: true }, { text: 'A  1.00' }] } }] }),
  'A  1.00');
  assert.equal(readResponse('openai', 200,
    { output: [{ type: 'reasoning' }, { type: 'message', content: [{ type: 'output_text', text: 'B  2.00' }] }] }),
  'B  2.00');
  assert.equal(readResponse('claude', 200,
    { content: [{ type: 'thinking', thinking: '' }, { type: 'text', text: 'C  3.00' }] }), 'C  3.00');
});

test('errors keep the status and the service message', () => {
  assert.throws(() => readResponse('gemini', 403, { error: { message: 'API key not valid' } }),
    (e) => e.status === 403 && /API key not valid/.test(e.message));
  assert.throws(() => readResponse('openai', 500, null), /HTTP 500/);
});

test('fenced replies still go through the store parsers', () => {
  const text = stripFences(`\`\`\`text\n${S.TT_US}\n\`\`\``);
  assert.equal(text, S.TT_US.trim());
  assert.equal(parseReceipt(text).store, 'TT');
  assert.ok(parseReceipt(text).lines.length > 0);
});
