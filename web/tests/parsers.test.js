// Mirrors app/src/test/.../receipt/ParserTest.kt case for case.
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { parseReceipt } from '../js/parsers.js';
import * as S from './sample-receipts.js';

const names = (receipt) => receipt.lines.map((l) => l.name);

test('detects each store', () => {
  assert.equal(parseReceipt(S.H_MART).store, 'HMART');
  assert.equal(parseReceipt(S.TT).store, 'TT');
  assert.equal(parseReceipt(S.TRADER_JOES).store, 'TRADER_JOES');
  assert.equal(parseReceipt(S.WHOLE_FOODS).store, 'WHOLE_FOODS');
  assert.equal(parseReceipt(S.COSTCO).store, 'COSTCO');
  assert.equal(parseReceipt(S.UWAJIMAYA).store, 'UWAJIMAYA');
  assert.equal(parseReceipt(S.ASIAN_FAMILY_MARKET).store, 'ASIAN_FAMILY_MARKET');
  assert.equal(parseReceipt(S.UNKNOWN_STORE).store, 'OTHER');
});

test('drops totals taxes and payment lines', () => {
  const forbidden = ['total', 'tax', 'visa', 'gst', 'savings', 'interac', 'items'];
  for (const text of [S.H_MART, S.TT, S.TT_US, S.TRADER_JOES, S.WHOLE_FOODS, S.UNKNOWN_STORE,
    S.H_MART_BELLEVUE, S.COSTCO, S.UWAJIMAYA, S.ASIAN_FAMILY_MARKET]) {
    for (const name of names(parseReceipt(text))) {
      for (const word of forbidden) {
        assert.ok(!name.toLowerCase().includes(word), `parsed a noise line as an item: '${name}'`);
      }
    }
  }
});

test('hmart strips upc codes and expands abbreviations', () => {
  const r = parseReceipt(S.H_MART);
  assert.equal(r.lines.length, 4);
  assert.ok(names(r).includes('Organic Spinach 5oz'));
  assert.ok(names(r).includes('Pork Belly Slice'));
  assert.ok(names(r).includes('Napa Cabbage'));
});

test('hmart reads date and total', () => {
  const r = parseReceipt(S.H_MART);
  assert.equal(r.purchasedOn, '2026-04-12');
  assert.equal(r.totalCents, 2319);
});

test('hmart applies weight line to the preceding item', () => {
  const pork = parseReceipt(S.H_MART).lines.find((l) => l.name.startsWith('Pork Belly'));
  assert.ok(Math.abs(pork.quantity - 0.86) < 0.001);
  assert.equal(pork.priceCents, 1245);
});

test('tt keeps chinese names and strips tax flags', () => {
  const r = parseReceipt(S.TT);
  assert.equal(r.lines.length, 3);
  assert.ok(names(r).some((n) => n.includes('上海青') && n.includes('Bok Choy')));
  assert.equal(r.lines.find((l) => l.name.includes('上海青')).priceCents, 329);
});

test('tt reads iso date and count multiplier', () => {
  const r = parseReceipt(S.TT);
  assert.equal(r.purchasedOn, '2026-04-15');
  assert.equal(r.lines.find((l) => l.name.includes('Dumpling')).quantity, 2);
});

test('tt us reads every item date and total', () => {
  const r = parseReceipt(S.TT_US);
  assert.equal(r.store, 'TT');
  assert.equal(r.purchasedOn, '2026-12-08');
  assert.equal(r.totalCents, 8496);
  assert.equal(r.lines.length, 17);
  assert.equal(r.lines.reduce((sum, l) => sum + l.priceCents, 0), 8445); // SUB TOTAL
});

test('tt us puts weight and multi buy lines on the item above them', () => {
  const r = parseReceipt(S.TT_US);
  const lotus = r.lines.find((l) => l.name === 'Lotus Root');
  assert.ok(Math.abs(lotus.quantity - 1.22) < 0.001);
  assert.equal(lotus.priceCents, 242);
  const singGua = r.lines.find((l) => l.name === 'Sing Gua');
  assert.equal(singGua.priceCents, 40);
  const coconut = r.lines.find((l) => l.name === 'Easy Open Coconut');
  assert.equal(coconut.quantity, 3);
  assert.equal(coconut.priceCents, 1000);
  assert.equal(r.lines.find((l) => l.name === 'Green Onion').quantity, 1);
});

test('tt us drops fp flags sale tags and the card slip', () => {
  const r = parseReceipt(S.TT_US);
  assert.ok(names(r).includes('Vita Chrysanthemum Tea'));
  assert.ok(names(r).includes('Five Rams Chocolate Ice Cream Cone'));
  for (const name of names(r)) {
    assert.ok(!/\bFP\b|SALE|Amount|Usd|Points/i.test(name), `unexpected item: '${name}'`);
  }
});

test('trader joes handles two digit year and quantity', () => {
  const r = parseReceipt(S.TRADER_JOES);
  assert.equal(r.purchasedOn, '2026-04-20');
  assert.equal(r.lines.length, 3);
  assert.equal(r.lines.find((l) => l.name.includes('Chicken')).quantity, 2);
  assert.ok(names(r).some((n) => n.startsWith('Unsweetened Vanilla')));
});

test('whole foods keeps 365 brand and drops prime savings', () => {
  const r = parseReceipt(S.WHOLE_FOODS);
  assert.equal(r.lines.length, 3);
  assert.ok(names(r).some((n) => n.startsWith('365 Organic Whole Milk')));
  assert.ok(names(r).every((n) => !n.includes('Prime')));
  assert.ok(Math.abs(r.lines.find((l) => l.name.includes('Chicken')).quantity - 1.42) < 0.001);
});

test('generic parser still reads an unknown receipt', () => {
  const r = parseReceipt(S.UNKNOWN_STORE);
  assert.equal(r.lines.length, 2);
  assert.equal(r.totalCents, 467);
  assert.ok(r.purchasedOn);
});

test('blank text yields no lines', () => {
  assert.equal(parseReceipt('').lines.length, 0);
});

test('windows line endings from a paste parse the same', () => {
  const r = parseReceipt(S.H_MART.replace(/\n/g, '\r\n'));
  assert.equal(r.lines.length, 4);
});

test('h mart skips regular price and savings lines and brand prefixes', () => {
  const r = parseReceipt(S.H_MART_BELLEVUE);
  assert.equal(r.store, 'HMART');
  assert.equal(r.purchasedOn, '2026-10-27');
  assert.equal(r.lines.length, 14);
  assert.ok(names(r).every((n) => !/Regular|Saved|Balance|Great Buy/i.test(n)));
  assert.ok(names(r).includes('Large Avocado'));
  assert.ok(names(r).includes('Coconut Tofu D'));
  assert.equal(r.lines.reduce((sum, l) => sum + l.priceCents, 0), 8303);
});

test('costco takes instant savings off the item they name', () => {
  const r = parseReceipt(S.COSTCO);
  assert.equal(r.purchasedOn, '2026-10-20');
  assert.equal(r.lines.length, 8);
  const price = (start) => r.lines.find((l) => l.name.startsWith(start)).priceCents;
  assert.equal(price('Glad'), 899);
  assert.equal(price('Oadwmn'), 1599);
  assert.equal(price('Cascshnboost'), 1399);
  assert.equal(price('SR Vitamin'), 2399);
  assert.ok(names(r).includes('Persimmons'));
  assert.ok(names(r).includes('Haagen Dazs'));
  // What was paid adds up to the printed subtotal.
  assert.equal(r.lines.reduce((sum, l) => sum + l.priceCents, 0), 12192);
  assert.equal(r.totalCents, 13013);
});

test('uwajimaya drops the amount due and item codes', () => {
  const r = parseReceipt(S.UWAJIMAYA);
  assert.equal(r.purchasedOn, '2026-10-27');
  assert.deepEqual(names(r),
    ['Onigiri, Tuna Mayo', 'Nobo Sake Onigiri', 'House Gelatin Cookng', 'Ina Orange Jelly Mix']);
  assert.equal(r.totalCents, 1672);
});

test('uwajimaya reads a price that OCR put on the UPC row', () => {
  const shifted = S.UWAJIMAYA
    .replace('ONIGIRI, TUNA MAYO  2.49 TF\n20905200000', 'ONIGIRI, TUNA MAYO\n20905200000  2.49 TF')
    .replace('INA ORANGE JELLY MIX  6.69 F\n490113888313', 'INA ORANGE JELLY MIX\n490113888313  6.69 F');
  assert.notEqual(shifted, S.UWAJIMAYA);
  const r = parseReceipt(shifted);
  assert.equal(r.lines.length, 4);
  assert.equal(r.lines[0].name, 'Onigiri, Tuna Mayo');
  assert.equal(r.lines[0].priceCents, 249);
  assert.equal(r.lines[3].priceCents, 669);
});

test('asian family market skips promo lines and reads leading quantities', () => {
  const r = parseReceipt(S.ASIAN_FAMILY_MARKET);
  assert.equal(r.purchasedOn, '2026-12-11');
  assert.deepEqual(names(r), [
    'Rice Crackers Five Spice Flavor',
    'Rice Crackers Spicy Flavor',
    'Longjing Green Tea Cake',
    'Mung Bean Cake Longjing Green Tea Flavor',
    'Dessert Tofu',
    'Cooked Beef Meatballs',
    'Instant Soft Tofu Powder',
    'Instant Rice Noodles',
    'Pear 21th Century 4ct Pack',
    'Spicy Soybean Snack',
    'Original Flavor Juicy Stinky Tofu',
    'Konjac Snack Sesame Paste Flavor',
    'Jasmine Honey Tea',
    'Tangerine Peel & Plum',
  ]);
  const line = (start) => r.lines.find((l) => l.name.startsWith(start));
  assert.equal(line('Cooked Beef').quantity, 2);
  assert.equal(line('Cooked Beef').priceCents, 1318);
  assert.equal(line('Instant Rice').quantity, 13);
  assert.equal(line('Instant Rice').priceCents, 3887);
  assert.equal(line('Jasmine').priceCents, 1399);
  // Promotional prices were paid: regular $171.35 less $41.62 savings.
  assert.equal(r.lines.reduce((sum, l) => sum + l.priceCents, 0), 12973);
});

test('asian family market rejoins a quantity or price OCR split off the name', () => {
  const split = S.ASIAN_FAMILY_MARKET
    .replace('1  DESSERT TOFU  $1.79', '1\nDESSERT TOFU  $1.79')
    .replace('13 INSTANT RICE NOODLES  $38.87', '13 INSTANT RICE NOODLES\n$38.87')
    .replace('1  JASMINE HONEY TEA  T $13.99', '1\nJASMINE HONEY TEA\nT $13.99');
  assert.notEqual(split, S.ASIAN_FAMILY_MARKET);
  const r = parseReceipt(split);
  assert.deepEqual(names(r), names(parseReceipt(S.ASIAN_FAMILY_MARKET)));
  const line = (start) => r.lines.find((l) => l.name.startsWith(start));
  assert.equal(line('Dessert Tofu').priceCents, 179);
  assert.equal(line('Instant Rice').quantity, 13);
  assert.equal(line('Instant Rice').priceCents, 3887);
  assert.equal(line('Jasmine').priceCents, 1399);
});

test('reads a date written with the month name', () => {
  const r = parseReceipt('CORNER GROCERY\nDecember 3 2026\nBANANAS  1.18');
  assert.equal(r.purchasedOn, '2026-12-03');
});
