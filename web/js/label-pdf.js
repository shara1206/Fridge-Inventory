// Port of data/labels/LabelPdf.kt: the zone sheet as an A4 PDF file, ten cards a page.
//
// The web app used to hand the sheet to window.print(). An iPhone home-screen web app ignores
// that call, so the button did nothing there. Building the PDF here works everywhere: the
// share sheet that receives it offers Print and Save to Files, the same as the Android file.
//
// Each page is drawn on a canvas, in points as on Android, scaled up for print sharpness, and
// stored in the PDF as a JPEG. A canvas draws Chinese with the phone's own fonts, which a
// hand-written PDF could only do by embedding a font file.

import { CARDS_PER_PAGE, labelLine } from './labels.js';

const PAGE_W = 595;
const PAGE_H = 842;

const CARD_W = 242.7;
const CARD_H = 129.3;
const CARD_RADIUS = 12;
const COLUMN_X = [37.4, 315.2];
const FIRST_ROW_Y = 47.3;
const ROW_STEP = 154.5;

const INSET = 11.4;
const PANEL_TOP = 51.1;
const PANEL_W = 219.9;
const PANEL_H = 69.7;

const HEADING_SIZE = 18;
const CHIP_SIZE = 9;
const ONE_COLUMN_MAX = 5;
const SMALLEST_TEXT = 5.5;

const PANEL = '#FFFFFF';
const INK = '#4F4A45';
const HEADING = '#5D5750';
const RULE = '#CFCBC4';
const CUT_GUIDE = '#D8D4CD';
const BLANK_FILL = '#CFCAC2';

const FONT = '-apple-system, BlinkMacSystemFont, "PingFang SC", "Helvetica Neue", ' +
  'Roboto, "Noto Sans SC", sans-serif';

/** About 216 dpi: sharp on paper, small enough to share. */
export const SCALE = 3;

/** The zones split into pages, the last one padded with blank cards. */
export function pageSlots(sheet) {
  const slots = [...sheet.zones];
  while (slots.length % CARDS_PER_PAGE !== 0) slots.push(null);
  const pages = [];
  for (let i = 0; i < slots.length; i += CARDS_PER_PAGE) {
    pages.push(slots.slice(i, i + CARDS_PER_PAGE));
  }
  return pages;
}

function roundRect(ctx, x, y, w, h, r) {
  ctx.beginPath();
  ctx.moveTo(x + r, y);
  ctx.arcTo(x + w, y, x + w, y + h, r);
  ctx.arcTo(x + w, y + h, x, y + h, r);
  ctx.arcTo(x, y + h, x, y, r);
  ctx.arcTo(x, y, x + w, y, r);
  ctx.closePath();
}

/**
 * Draws one page in points on a 2D context. `text` turns a zone into its strings:
 * `{ area(zone), heading(zone) }`.
 */
export function drawPage(ctx, zones, text) {
  ctx.fillStyle = '#FFFFFF';
  ctx.fillRect(0, 0, PAGE_W, PAGE_H);
  zones.forEach((zone, slot) => {
    drawCard(ctx, COLUMN_X[slot % 2], FIRST_ROW_Y + Math.floor(slot / 2) * ROW_STEP, zone, text);
  });
}

function drawCard(ctx, x, y, zone, text) {
  // Dashed cut guide outside the card, so scissors never cross artwork.
  ctx.setLineDash([2.5, 2.5]);
  ctx.lineWidth = 0.5;
  ctx.strokeStyle = CUT_GUIDE;
  ctx.strokeRect(x - 6.2, y - 6.2, CARD_W + 12.4, CARD_H + 12.4);
  ctx.setLineDash([]);

  ctx.fillStyle = zone ? zone.fill : BLANK_FILL;
  roundRect(ctx, x, y, CARD_W, CARD_H, CARD_RADIUS);
  ctx.fill();

  let panel = { left: x + INSET, top: y + PANEL_TOP, width: PANEL_W, height: PANEL_H };
  if (zone) {
    drawHeading(ctx, x, y, zone, text);
  } else {
    panel = { left: x + INSET, top: y + 16, width: PANEL_W, height: CARD_H - 32 };
  }
  ctx.fillStyle = PANEL;
  roundRect(ctx, panel.left, panel.top, panel.width, panel.height, 8);
  ctx.fill();

  const lines = (zone?.items ?? []).map(labelLine);
  if (lines.length) drawLines(ctx, panel, lines);
  else drawRules(ctx, panel);
}

function drawHeading(ctx, x, y, zone, text) {
  ctx.font = `${CHIP_SIZE}px ${FONT}`;
  const chip = text.area(zone);
  const chipWidth = ctx.measureText(chip).width;
  const pill = { left: x + INSET, top: y + 9.1, height: 17 };
  ctx.fillStyle = zone.chip;
  roundRect(ctx, pill.left, pill.top, chipWidth + 16, pill.height, pill.height / 2);
  ctx.fill();
  ctx.fillStyle = PANEL;
  ctx.fillText(chip, pill.left + 8, pill.top + pill.height - 5.5);

  ctx.font = `${HEADING_SIZE}px ${FONT}`;
  ctx.fillStyle = HEADING;
  ctx.fillText(text.heading(zone), x + INSET, y + 47);
}

/** Four faint rules, so an empty card invites a pen instead of looking unfinished. */
function drawRules(ctx, panel) {
  ctx.setLineDash([1.2, 2.2]);
  ctx.lineWidth = 0.6;
  ctx.strokeStyle = RULE;
  const step = panel.height / 5;
  for (let line = 1; line <= 4; line++) {
    const yy = panel.top + step * line;
    ctx.beginPath();
    ctx.moveTo(panel.left + 10, yy);
    ctx.lineTo(panel.left + panel.width - 10, yy);
    ctx.stroke();
  }
  ctx.setLineDash([]);
}

function drawLines(ctx, panel, lines) {
  const padX = 9;
  const padY = 7;
  const twoColumn = lines.length > ONE_COLUMN_MAX;
  const columns = twoColumn ? 2 : 1;
  const perColumn = Math.ceil(lines.length / columns);
  let size = twoColumn ? 8.4 : 9.6;
  let leading = twoColumn ? 10 : 11.4;
  const columnWidth = (panel.width - 2 * padX) / columns;
  const limit = columnWidth - (twoColumn ? 6 : 2);

  // One long name would run into the next column: step the whole card down a size instead.
  ctx.font = `${size}px ${FONT}`;
  const widest = Math.max(...lines.map((l) => ctx.measureText(l).width));
  if (widest > limit) size = Math.max(SMALLEST_TEXT, (size * limit) / widest);
  ctx.font = `${size}px ${FONT}`;

  leading = Math.min(leading, (panel.height - 2 * padY) / perColumn);
  const slack = panel.height - perColumn * leading;
  const top = panel.top + Math.max(padY, slack / 2) + size;
  ctx.fillStyle = INK;
  lines.forEach((line, i) => {
    const column = Math.floor(i / perColumn);
    const row = i % perColumn;
    ctx.fillText(line, panel.left + padX + column * columnWidth, top + row * leading);
  });
}

// ---- PDF file ------------------------------------------------------------------

/**
 * A PDF with one full-page JPEG per page. `pages` holds `{ jpeg: Uint8Array, width, height }`
 * in pixels; every page is A4 in points.
 */
export function buildPdf(pages) {
  const enc = new TextEncoder();
  const chunks = [];
  const offsets = [];
  let length = 0;
  const push = (part) => {
    const bytes = typeof part === 'string' ? enc.encode(part) : part;
    chunks.push(bytes);
    length += bytes.length;
  };
  const object = (n, ...parts) => {
    offsets[n] = length;
    push(`${n} 0 obj\n`);
    parts.forEach(push);
    push('\nendobj\n');
  };

  // Objects: 1 catalog, 2 page tree, then three per page (page, contents, image).
  const pageObj = (i) => 3 + i * 3;
  push('%PDF-1.4\n%\xE2\xE3\xCF\xD3\n');
  object(1, '<< /Type /Catalog /Pages 2 0 R >>');
  object(2, `<< /Type /Pages /Count ${pages.length} /Kids [${
    pages.map((_, i) => `${pageObj(i)} 0 R`).join(' ')}] >>`);
  pages.forEach((page, i) => {
    const n = pageObj(i);
    object(n, `<< /Type /Page /Parent 2 0 R /MediaBox [0 0 ${PAGE_W} ${PAGE_H}] ` +
      `/Resources << /XObject << /Im0 ${n + 2} 0 R >> >> /Contents ${n + 1} 0 R >>`);
    const draw = `q ${PAGE_W} 0 0 ${PAGE_H} 0 0 cm /Im0 Do Q`;
    object(n + 1, `<< /Length ${draw.length} >>\nstream\n${draw}\nendstream`);
    object(n + 2, `<< /Type /XObject /Subtype /Image /Width ${page.width} ` +
      `/Height ${page.height} /ColorSpace /DeviceRGB /BitsPerComponent 8 ` +
      `/Filter /DCTDecode /Length ${page.jpeg.length} >>\nstream\n`, page.jpeg, '\nendstream');
  });
  const count = 3 + pages.length * 3;
  const xref = length;
  push(`xref\n0 ${count}\n0000000000 65535 f \n`);
  for (let n = 1; n < count; n++) push(`${String(offsets[n]).padStart(10, '0')} 00000 n \n`);
  push(`trailer\n<< /Size ${count} /Root 1 0 R >>\nstartxref\n${xref}\n%%EOF\n`);

  const out = new Uint8Array(length);
  let at = 0;
  for (const c of chunks) { out.set(c, at); at += c.length; }
  return out;
}

function dataUrlBytes(url) {
  const bin = atob(url.slice(url.indexOf(',') + 1));
  const bytes = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
  return bytes;
}

/**
 * The whole sheet as PDF bytes. Synchronous on purpose: the share sheet only opens while the
 * tap that asked for it is still current, and an await here could outlast it.
 */
export function renderLabelPdf(sheet, text, doc = document) {
  const canvas = doc.createElement('canvas');
  canvas.width = Math.round(PAGE_W * SCALE);
  canvas.height = Math.round(PAGE_H * SCALE);
  const ctx = canvas.getContext('2d');
  const pages = pageSlots(sheet).map((zones) => {
    ctx.setTransform(SCALE, 0, 0, SCALE, 0, 0);
    drawPage(ctx, zones, text);
    return {
      jpeg: dataUrlBytes(canvas.toDataURL('image/jpeg', 0.92)),
      width: canvas.width,
      height: canvas.height,
    };
  });
  return buildPdf(pages);
}
