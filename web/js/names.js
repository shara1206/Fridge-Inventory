// Port of data/names/NameMemory.kt. Remembers what the user renamed a receipt line to, per
// store, so the next receipt with the same line comes in already named. Receipts from Chinese
// supermarkets are English and abbreviated, and no store publishes a lookup table, so the
// user's own corrections are the only source that is always right.
//
// The memory is a plain object { 'STORE|RECEIPT NAME': 'name' } kept in the app state.

/** Receipt printers are not consistent about spacing or case between visits. */
export function normalize(receiptName) {
  return String(receiptName ?? '').trim().replace(/\s+/g, ' ').toUpperCase();
}

export function key(store, receiptName) {
  return `${store}|${normalize(receiptName)}`;
}

export function lookup(memory, store, receiptName) {
  return memory?.[key(store, receiptName)] ?? null;
}

/**
 * The user's own rename for this store first; then, for someone using the app in Chinese,
 * the built-in STARTER table, which matches the whole receipt name at any store.
 */
export function suggest(memory, store, receiptName, chinese) {
  return lookup(memory, store, receiptName)
    ?? (chinese ? STARTER[normalize(receiptName)] ?? null : null);
}

/**
 * Folds what the user committed into the memory, in place. A line kept under its receipt
 * name forgets any earlier rename, so typing the English name back undoes a wrong one.
 * @param lines [{ receiptName, name }]
 */
export function learn(memory, store, lines) {
  for (const { receiptName, name } of lines) {
    if (!normalize(receiptName)) continue;
    const saved = String(name ?? '').trim();
    const k = key(store, receiptName);
    if (!saved || normalize(saved) === normalize(receiptName)) delete memory[k];
    else memory[k] = saved;
  }
  return memory;
}

export function toList(memory) {
  return Object.entries(memory ?? {}).map(([k, name]) => {
    const at = k.indexOf('|');
    return { store: k.slice(0, at), receiptName: k.slice(at + 1), name };
  }).filter((n) => n.store && n.receiptName)
    .sort((a, b) => (a.store + a.receiptName < b.store + b.receiptName ? -1 : 1));
}

export function fromList(list) {
  const out = {};
  for (const n of list) {
    if (normalize(n.receiptName) && String(n.name ?? '').trim()) {
      out[key(n.store, n.receiptName)] = String(n.name).trim();
    }
  }
  return out;
}

/** True when the text already has Chinese characters, so it needs no translating. */
export function hasChinese(text) {
  return /[㐀-鿿]/.test(String(text ?? ''));
}

/**
 * Common Chinese-kitchen produce and staples as US receipts print them. Whole-name matches
 * only. Kept in step with STARTER in NameMemory.kt (tests/names.test.js compares the two).
 */
export const STARTER = {
  'LETTUCE STEM': '莴笋',
  'PEA TIPS': '豆苗',
  'PEA SHOOTS': '豆苗',
  'SHANGHAI BOK CHOY': '上海青',
  'BABY BOK CHOY': '小白菜',
  'NAPA CABBAGE': '大白菜',
  'CHOY SUM': '菜心',
  'GAI LAN': '芥兰',
  'CHINESE BROCCOLI': '芥兰',
  'A CHOY': '油麦菜',
  'YU CHOY': '油菜',
  'ON CHOY': '空心菜',
  'WATER SPINACH': '空心菜',
  'CHINESE CHIVES': '韭菜',
  'GARLIC CHIVES': '韭菜',
  'CHINESE EGGPLANT': '茄子',
  'BITTER MELON': '苦瓜',
  'WINTER MELON': '冬瓜',
  'SPONGE GOURD': '丝瓜',
  'LOOFAH': '丝瓜',
  'CHAYOTE': '佛手瓜',
  'LOTUS ROOT': '莲藕',
  'TARO': '芋头',
  'DAIKON': '白萝卜',
  'BEAN SPROUTS': '豆芽',
  'SOYBEAN SPROUTS': '黄豆芽',
  'MUNG BEAN SPROUTS': '绿豆芽',
  'ENOKI MUSHROOM': '金针菇',
  'KING OYSTER MUSHROOM': '杏鲍菇',
  'SHIITAKE MUSHROOM': '香菇',
  'GINGER': '姜',
  'GREEN ONION': '葱',
  'SCALLION': '葱',
  'CILANTRO': '香菜',
  'FIRM TOFU': '老豆腐',
  'SOFT TOFU': '嫩豆腐',
  'DESSERT TOFU': '豆腐花',
  'PORK BELLY': '五花肉',
  'BEEF TENDON': '牛筋',
  'BEEF SHANK': '牛腱',
  'BEEF MEATBALLS': '牛肉丸',
  'COOKED BEEF MEATBALLS': '牛肉丸',
  'FISH BALLS': '鱼丸',
  'PERSIMMONS': '柿子',
  'DRAGON FRUIT': '火龙果',
  'LYCHEE': '荔枝',
  'LONGAN': '龙眼',
};
