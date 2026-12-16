# Feature parity: Android and web

The app ships twice: the Android app (`app/`) and the iPhone web app (`web/`). They are
separate code, so a feature only exists where it was built. **Every change that adds,
removes or changes a feature updates both, in the same pull request.** When one side cannot
or should not have it, the change updates this table instead, with the reason.

✅ = has it · ❌ = does not · ⏳ = planned

| Feature | Android | Web | Notes |
|---|---|---|---|
| **Inventory** | | | |
| List sorted by expiry, undated last | ✅ | ✅ | |
| Filter by storage area and by category (only categories present) | ✅ | ✅ | |
| Filter by store (hidden below two stores) | ✅ | ✅ | |
| Search by name | ✅ | ✅ | |
| Badge only within 7 days of expiry or past it | ✅ | ✅ | `DUE_SOON_DAYS` on both |
| − logs "ate one"; + is "bought another" and moves the purchase date | ✅ | ✅ | |
| ✓ eaten / bin thrown out, both logged, with undo | ✅ | ✅ | |
| Repeat purchases merge into the existing row | ✅ | ✅ | Same name and storage area |
| **Item editor** | | | |
| Guess category and area from the name | ✅ | ✅ | Same keyword table |
| Expiry optional and empty by default; 2 week / 1 month / 3 month shortcuts | ✅ | ✅ | |
| −/+ in the editor correct the count and log nothing | ✅ | ✅ | |
| Use part of an item (0.25 / 0.5 / 1), logged | ✅ | ✅ | |
| Delete without logging (for mistakes) | ✅ | ✅ | |
| **Receipts** | | | |
| Photograph a receipt, on-device OCR | ✅ | ❌ | Web pages have no on-device OCR; web reads photos through the user's own API key (next row) |
| Photograph a receipt, read by a cloud model with your own API key (Gemini, OpenAI or Claude) | ❌ | ✅ | Opt-in, off until a key is entered in Settings; key stays in the browser. Android already reads photos on the device with ML Kit and has no `INTERNET` permission by design |
| Paste button and numbered steps on the receipt screen | ❌ | ✅ | Android scans with the camera directly, so it has no paste step |
| Store parsers: H-Mart, T&T, Trader Joe's, Whole Foods, Costco, Uwajimaya, Asian Family Market, generic | ✅ | ✅ | Same code and fixtures; Costco instant savings come off the item's price |
| PCC parser | ⏳ | ⏳ | Waiting on real receipt text |
| Review lines before adding (keep, rename, category, storage area) | ✅ | ✅ | |
| Share or export the receipt's OCR text | ✅ | ✅ | Same text format |
| Remember renamed receipt lines per store, apply them on the next receipt | ✅ | ✅ | Kept in backups (`names`), both directions |
| Built-in Chinese names for common produce (莴笋, 豆苗…) when the app is in Chinese | ✅ | ✅ | Same table; a web test compares the two |
| AI Chinese-name suggestions on the review screen, with your own API key | ❌ | ✅ | Opt-in, needs the key from photo reading; sends item names only. Android has no `INTERNET` permission by design, so it relies on the two rows above |
| **History** | | | |
| Whole consumption log, no cap | ✅ | ✅ | |
| Grouped by Monday-start week with eaten / thrown subtotals | ✅ | ✅ | |
| Filter: all / eaten / thrown out | ✅ | ✅ | |
| Waste summary for the last 30 days | ✅ | ✅ | |
| Undo any single entry | ✅ | ✅ | |
| **Data** | | | |
| Backup export and import (merge or replace) | ✅ | ✅ | Same JSON format, both directions |
| Reminder banner when there is no backup from the last 14 days | ✅ | ✅ | Uninstalling Android, or clearing Safari data, deletes everything |
| **Other** | | | |
| Daily expiry notification | ✅ | ❌ | Web push needs a server; the app talks to none |
| Printable zone labels (A4, ten cards a page) | ✅ | ✅ | Both make the same PDF file; web hands it to the share sheet (Print, Save to Files), since iPhone home-screen apps ignore `window.print()` |
| English and Chinese, with a per-app language choice | ✅ | ✅ | Android 13+: Settings › Apps › Fridge › Language; web: its own Settings |
| Light and dark theme, Morandi palette | ✅ | ✅ | |
| Works offline, no network access | ✅ | ✅ | Web: except the opt-in receipt photo reading above |
