import { test } from 'node:test';
import assert from 'node:assert/strict';
import { buildPdf, drawPage, pageSlots } from '../js/label-pdf.js';
import { labelSheet } from '../js/labels.js';

const latin1 = (bytes) => Buffer.from(bytes).toString('latin1');

test('the PDF has one A4 page per image and a correct cross-reference table', () => {
  const jpeg = new Uint8Array([0xff, 0xd8, 0x00, 0x01, 0xff, 0xd9]);
  const pdf = latin1(buildPdf([{ jpeg, width: 3, height: 4 }, { jpeg, width: 3, height: 4 }]));
  assert.match(pdf, /^%PDF-1\.4/);
  assert.match(pdf, /\/Type \/Pages \/Count 2 \/Kids \[3 0 R 6 0 R\]/);
  assert.equal(pdf.match(/\/MediaBox \[0 0 595 842\]/g).length, 2);
  const xrefAt = Number(pdf.match(/startxref\n(\d+)/)[1]);
  assert.equal(pdf.slice(xrefAt, xrefAt + 4), 'xref');
  const entries = pdf.slice(xrefAt).split('\n').slice(3, 3 + 8);
  entries.forEach((line, i) => {
    const at = Number(line.slice(0, 10));
    assert.equal(pdf.slice(at, at + `${i + 1} 0 obj`.length), `${i + 1} 0 obj`);
  });
});

test('the last page is padded with blank cards', () => {
  const sheet = labelSheet([]);
  const pages = pageSlots(sheet);
  assert.equal(pages.length, 1);
  assert.equal(pages[0].length, 10);
});

test('every item is written on its card', () => {
  const calls = [];
  const ctx = new Proxy({}, {
    get: (target, prop) => {
      if (prop in target) return target[prop];
      if (prop === 'measureText') return (s) => ({ width: s.length * 5 });
      if (prop === 'fillText') return (s) => calls.push(s);
      return () => {};
    },
    set: (target, prop, value) => { target[prop] = value; return true; },
  });
  const items = [
    { name: '豆苗', category: 'VEGETABLES', storageArea: 'FRIDGE', quantity: 1 },
    { name: 'Milk', category: 'DAIRY_EGGS', storageArea: 'FRIDGE', quantity: 2 },
  ];
  const [page] = pageSlots(labelSheet(items));
  drawPage(ctx, page, { area: (z) => z.storageArea, heading: (z) => z.heading });
  assert.ok(calls.includes('豆苗'));
  assert.ok(calls.some((c) => c.startsWith('Milk ×2')));
  assert.ok(calls.includes('zone_vegetables'));
});
