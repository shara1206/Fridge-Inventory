# Fridge Inventory, web version

A home-screen web app for iPhone (or any phone) with the same lists, history and backup
format as the Android app. Plain HTML, CSS and ES modules: no build step, no dependencies,
no network calls except the opt-in receipt photo reading below. Data lives in the browser's
IndexedDB on the phone.

## Use it on iPhone

1. Open the published page in **Safari**.
2. Share button → **Add to Home Screen**. Open it from the icon from then on: iOS keeps a
   Home Screen app's data, but may clear a plain Safari tab's data after weeks unused.
3. Moving from the Android app: export a backup there, open it here under Settings → Import
   → Replace. The JSON format is shared both ways.

Receipts: a web page has no on-device OCR, so there are two ways in, and the same parsers as
Android read the text either way.

- **Photo, with your own API key.** Settings → Read receipt photos: pick Google Gemini
  (key from Google AI Studio), OpenAI or Claude, and paste the key. It is saved only in this
  browser's IndexedDB: not in backups, the repo or the published site. Then "Take or choose
  a photo" on the receipt screen sends the (downscaled) photo to that service, which only
  transcribes it (`js/vision.js`). Nothing is sent while no key is set.
- **Live Text.** Open the receipt photo, touch and hold the text, Select All, Copy, then tap
  Paste on the "Add from receipt" screen.

Zone labels: the tag button on the list opens them; the button makes a PDF (`js/label-pdf.js`,
a port of `LabelPdf.kt`) and opens the share sheet, where Print and Save to Files are. Same ten
cards and A4 layout as the Android PDF. It does not use `window.print()`, which an iPhone
home-screen app silently ignores.

Not in the web version: daily expiry notifications (web push needs a server, and this app
talks to none) and on-device OCR (see above). `FEATURES.md` at
the repo root tracks every difference between the two apps.

## Develop

```bash
cd web
python3 -m http.server 8000      # then open http://localhost:8000
node --test tests/*.test.js      # parsers, shelf life, repository, backup, offline list
```

- `js/parsers.js`, `js/shelf-life.js`, `js/repo.js` and `js/backup.js` are ports of the
  Kotlin code and are tested against the same fixtures (`tests/sample-receipts.js` is
  copied from `SampleReceipts.kt`; `tests/fixtures/android-backup.json` was written by the
  Android encoder). A behaviour change on one side belongs on the other.
- Every app file must be listed in `sw.js` `FILES`, and `VERSION` bumped when anything
  changes, or phones keep serving the old copy. `tests/offline.test.js` checks the list.
- Published by `.github/workflows/pages.yml` on push to `main`.
