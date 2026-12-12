package com.sharawang.fridge.receipt.parser

import com.sharawang.fridge.data.local.Store

/**
 * Uwajimaya receipts: department headings ("DELI", "GROCERY") and the UPC on its own line
 * under each item, neither with a price, then an amount "DUE" that repeats the total.
 */
class UwajimayaParser : LineBasedParser() {

    override val store = Store.UWAJIMAYA

    override fun matches(rawText: String): Boolean = rawText.uppercase().contains("UWAJIMAYA")

    override val extraNoise = listOf(
        Regex("""\bDUE\b"""),
        Regex("""\bUSD\b""")
    )

    // The price is printed between the name and the UPC line under it, so OCR can put it on
    // the UPC's row: `ONIGIRI, TUNA MAYO` / `20905200000  2.49 TF`. Move it up to the name.
    override fun preprocess(lines: List<String>): List<String> {
        val out = mutableListOf<String>()
        for (line in lines) {
            val upc = UPC_PRICE.matchEntire(line)
            val previous = out.lastOrNull()
            if (upc != null && previous != null && trailingPriceCents(previous) == null) {
                out[out.lastIndex] = "$previous  ${upc.groupValues[1]}"
            } else {
                out.add(line)
            }
        }
        return out
    }

    private companion object {
        val UPC_PRICE =
            Regex("""^\d{8,14}\s+([$]?\d{1,3}(?:,\d{3})*\.\d{2}\s*[A-Za-z]{0,2})$""")
    }
}
