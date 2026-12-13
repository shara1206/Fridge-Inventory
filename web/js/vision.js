// Reads a receipt photo through a vision model the user signs up for themselves. The model
// only transcribes: its text goes through the same store parsers as pasted text, so store
// detection, dates and the receipt-text export behave exactly as before.
//
// The API key is typed into Settings and kept in this browser's IndexedDB (prefs), never in
// the repository or the published site. Nothing is sent anywhere until the user takes or
// picks a photo with a key set: this is the only network call the app makes.

export const PROVIDERS = {
  gemini: { label: 'Google Gemini', defaultModel: 'gemini-3.8-flash' },
  openai: { label: 'OpenAI', defaultModel: 'gpt-6.2-sol' },
  claude: { label: 'Claude (Anthropic)', defaultModel: 'claude-opus-5-5' },
};

export const PROMPT = [
  'This is a photo of a grocery store receipt. Transcribe it as plain text, exactly as printed,',
  'top to bottom, one printed line per output line.',
  'Keep each item name on the same line as its price, separated by at least two spaces,',
  'the way the receipt lays them out. Keep weight lines such as "1.22 lb @ $3.99/lb" and',
  'quantity lines such as "2 @ 3.25" as their own lines. Keep the store name, date,',
  'SUBTOTAL, TAX and TOTAL lines. Keep Chinese text as Chinese.',
  'Thermal receipts often print a faint first digit: if the item prices do not add up to',
  'the SUBTOTAL, look again for a missing leading digit before answering.',
  'Do not translate, correct, summarize or add anything. Output only the receipt text,',
  'with no Markdown and no code fences.',
].join(' ');

/** Builds the fetch() arguments for one provider. Pure, so tests can check it. */
export function buildRequest({ provider, apiKey, model }, imageBase64, mediaType, prompt = PROMPT) {
  const p = PROVIDERS[provider];
  if (!p) throw new Error(`Unknown provider: ${provider}`);
  const useModel = (model || '').trim() || p.defaultModel;
  if (provider === 'gemini') {
    return {
      url: `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(useModel)}:generateContent`,
      init: {
        method: 'POST',
        headers: { 'content-type': 'application/json', 'x-goog-api-key': apiKey },
        body: JSON.stringify({
          contents: [{
            role: 'user',
            parts: [
              ...(imageBase64 ? [{ inline_data: { mime_type: mediaType, data: imageBase64 } }] : []),
              { text: prompt },
            ],
          }],
        }),
      },
    };
  }
  if (provider === 'openai') {
    return {
      url: 'https://api.openai.com/v1/responses',
      init: {
        method: 'POST',
        headers: { 'content-type': 'application/json', authorization: `Bearer ${apiKey}` },
        body: JSON.stringify({
          model: useModel,
          input: [{
            role: 'user',
            content: [
              ...(imageBase64
                ? [{ type: 'input_image', image_url: `data:${mediaType};base64,${imageBase64}` }] : []),
              { type: 'input_text', text: prompt },
            ],
          }],
        }),
      },
    };
  }
  return {
    url: 'https://api.anthropic.com/v1/messages',
    init: {
      method: 'POST',
      headers: {
        'content-type': 'application/json',
        'x-api-key': apiKey,
        'anthropic-version': '2023-06-01',
        // The key belongs to the person holding the phone, so a direct browser call is fine.
        'anthropic-dangerous-direct-browser-access': 'true',
      },
      body: JSON.stringify({
        model: useModel,
        max_tokens: 16000,
        output_config: { effort: 'low' },
        messages: [{
          role: 'user',
          content: [
            ...(imageBase64
              ? [{ type: 'image', source: { type: 'base64', media_type: mediaType, data: imageBase64 } }]
              : []),
            { type: 'text', text: prompt },
          ],
        }],
      }),
    },
  };
}

/** Pulls the transcription out of a provider's JSON reply, or throws a readable error. */
export function readResponse(provider, status, json) {
  if (status < 200 || status >= 300) {
    const message = json?.error?.message ?? `HTTP ${status}`;
    const err = new Error(message);
    err.status = status;
    throw err;
  }
  let text;
  if (provider === 'gemini') {
    const parts = json?.candidates?.[0]?.content?.parts ?? [];
    text = parts.filter((p) => typeof p.text === 'string' && !p.thought).map((p) => p.text).join('');
  } else if (provider === 'openai') {
    text = (json?.output ?? []).filter((o) => o.type === 'message')
      .flatMap((o) => o.content ?? []).filter((c) => c.type === 'output_text')
      .map((c) => c.text).join('');
  } else {
    if (json?.stop_reason === 'refusal') throw new Error('The model declined to read this photo.');
    text = (json?.content ?? []).filter((b) => b.type === 'text').map((b) => b.text).join('');
  }
  return stripFences(text);
}

/** Models sometimes wrap text in ``` fences despite being asked not to. */
export function stripFences(text) {
  return String(text ?? '')
    .replace(/^\s*```[a-z]*\s*\n/i, '')
    .replace(/\n?```\s*$/, '')
    .trim();
}

/**
 * Shrinks a photo before upload: phone photos are 3-12 MB, both APIs cap inline images,
 * and receipt text stays readable at this size.
 */
export async function photoToJpegBase64(file, maxSide = 2400) {
  const bitmap = await loadBitmap(file);
  const scale = Math.min(1, maxSide / Math.max(bitmap.width, bitmap.height));
  const canvas = document.createElement('canvas');
  canvas.width = Math.round(bitmap.width * scale);
  canvas.height = Math.round(bitmap.height * scale);
  canvas.getContext('2d').drawImage(bitmap, 0, 0, canvas.width, canvas.height);
  bitmap.close?.();
  const dataUrl = canvas.toDataURL('image/jpeg', 0.85);
  return { data: dataUrl.slice(dataUrl.indexOf(',') + 1), mediaType: 'image/jpeg' };
}

async function loadBitmap(file) {
  if (typeof createImageBitmap === 'function') {
    try {
      return await createImageBitmap(file, { imageOrientation: 'from-image' });
    } catch { /* fall back to <img> below */ }
  }
  const url = URL.createObjectURL(file);
  try {
    const img = new Image();
    img.src = url;
    await img.decode();
    return img;
  } finally {
    URL.revokeObjectURL(url);
  }
}

/** Sends one photo and returns the receipt text. */
export async function transcribe(settings, file, fetchImpl = fetch) {
  const { data, mediaType } = await photoToJpegBase64(file);
  const { url, init } = buildRequest(settings, data, mediaType);
  const response = await fetchImpl(url, init);
  const json = await response.json().catch(() => null);
  return readResponse(settings.provider, response.status, json);
}

/**
 * Asks for the Chinese names a shopper would use for receipt lines. Only names go out, no
 * photo. The answer is a suggestion the user reviews on the same screen before saving.
 */
export function translatePrompt(storeLabel, names) {
  return [
    `These item names are from a grocery receipt from ${storeLabel} in the United States.`,
    'Receipts abbreviate names (for example "INST RC NDL" is instant rice noodles).',
    'For each one, give the short Simplified Chinese name a Chinese shopper would call',
    'the product at home, such as 莴笋, 豆苗 or 牛肉丸, not a word-for-word translation.',
    'Keep a brand only if it is part of how the product is known.',
    'If a name is too unclear to tell, give your best short guess.',
    `Answer with only a JSON array of ${names.length} strings, in the same order, with no`,
    'Markdown and no code fences.',
    '',
    JSON.stringify(names),
  ].join('\n');
}

/** Pulls the array of Chinese names out of the model's reply. Throws if it does not fit. */
export function readNames(text, count) {
  const body = stripFences(text);
  const start = body.indexOf('[');
  const end = body.lastIndexOf(']');
  let parsed;
  try {
    parsed = JSON.parse(body.slice(start, end + 1));
  } catch {
    throw new Error('The model did not answer with a list of names.');
  }
  if (!Array.isArray(parsed) || parsed.length !== count) {
    throw new Error('The model did not answer with one name per line.');
  }
  return parsed.map((n) => String(n ?? '').trim());
}

/** Sends receipt names (text only) and returns one Chinese name per input name. */
export async function translateNames(settings, storeLabel, names, fetchImpl = fetch) {
  const { url, init } = buildRequest(settings, null, null, translatePrompt(storeLabel, names));
  const response = await fetchImpl(url, init);
  const json = await response.json().catch(() => null);
  return readNames(readResponse(settings.provider, response.status, json), names.length);
}
