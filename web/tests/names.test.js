import { test } from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import * as names from '../js/names.js';
import { decode, encode } from '../js/backup.js';
import { buildRequest, readNames, translatePrompt } from '../js/vision.js';

test('a rename is remembered per store and found despite spacing and case', () => {
  const memory = names.learn({}, 'TT', [{ receiptName: 'VDH UPGRADED VERS INST RC NDL', name: ' 螺蛳粉 ' }]);
  assert.equal(names.lookup(memory, 'TT', 'vdh  upgraded vers inst rc ndl'), '螺蛳粉');
  assert.equal(names.lookup(memory, 'HMART', 'VDH UPGRADED VERS INST RC NDL'), null);
});

test('keeping the receipt name, or clearing it, forgets an earlier rename', () => {
  const memory = { 'TT|PEA TIPS': '豌豆' };
  names.learn(memory, 'TT', [{ receiptName: 'PEA TIPS', name: 'pea tips' }]);
  assert.deepEqual(memory, {});
});

test('own renames win over the starter table, which only applies in Chinese', () => {
  assert.equal(names.suggest({}, 'TT', 'LETTUCE STEM', true), '莴笋');
  assert.equal(names.suggest({}, 'TT', 'LETTUCE STEM', false), null);
  assert.equal(names.suggest({ 'ASIAN_FAMILY_MARKET|DESSERT TOFU': '甜豆花' },
    'ASIAN_FAMILY_MARKET', 'Dessert Tofu', true), '甜豆花');
  assert.equal(names.suggest({}, 'OTHER', 'DESSERT TOFU', true), '豆腐花');
  assert.equal(names.suggest({}, 'OTHER', 'PEA TIPS SALAD', true), null);
});

test('starter table matches the Android one', () => {
  const kt = readFileSync(new URL(
    '../../app/src/main/java/com/sharawang/fridge/data/names/NameMemory.kt', import.meta.url), 'utf8');
  const block = kt.slice(kt.indexOf('val STARTER'));
  const android = Object.fromEntries([...block.matchAll(/"([^"]+)" to "([^"]+)"/g)].map((m) => [m[1], m[2]]));
  assert.deepEqual(names.STARTER, android);
});

test('remembered names ride along in the backup', () => {
  const memory = { 'TT|LETTUCE STEM': '莴笋', 'COSTCO|PERSIMMONS': '柿子' };
  const back = decode(encode([], [], '2026-12-13', memory));
  assert.deepEqual(back.names, memory);
  const old = decode(JSON.stringify({ format: 'fridge-inventory', version: 2, items: [] }));
  assert.deepEqual(old.names, {});
  const junk = decode(JSON.stringify({ format: 'fridge-inventory', version: 2, items: [],
    names: [{ store: 'SAFEWAY', receiptName: 'X', name: 'Y' }, { store: 'tt', receiptName: ' ', name: 'Y' }] }));
  assert.deepEqual(junk.names, {});
});

test('the translate request sends names only, no image', () => {
  const prompt = translatePrompt('T&T Supermarket', ['LETTUCE STEM', 'PEA TIPS']);
  for (const provider of ['gemini', 'openai', 'claude']) {
    const { init } = buildRequest({ provider, apiKey: 'k' }, null, null, prompt);
    const body = init.body;
    assert.ok(body.includes('LETTUCE STEM'));
    assert.ok(!/inline_data|input_image|"image"/.test(body), provider);
  }
});

test('reads the name list out of a reply, fenced or not', () => {
  assert.deepEqual(readNames('```json\n["莴笋", "豆苗"]\n```', 2), ['莴笋', '豆苗']);
  assert.throws(() => readNames('["莴笋"]', 2));
  assert.throws(() => readNames('sorry', 1));
});
