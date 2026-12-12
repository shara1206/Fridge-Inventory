package com.sharawang.fridge.receipt.parser

import com.sharawang.fridge.data.local.Store

/**
 * Asian Family Market (百家) receipts: the quantity comes first ("2  COOKED BEEF MEATBALLS
 * $13.18"), a "T" tax flag can sit before the price, items sit under category headings
 * ("FROZEN FOOD"), and a sale item is followed by "$6.59 each", "Regular Price $3.99" and
 * "Promotional Price ($1.00 Off) $2.99" lines. Long names wrap onto a line with no price.
 */
class AsianFamilyMarketParser : LineBasedParser() {

    override val store = Store.ASIAN_FAMILY_MARKET

    override fun matches(rawText: String): Boolean {
        val upper = rawText.uppercase()
        return upper.contains("ASIANFAMILYMKT") || upper.contains("ASIAN FAMILY MARKET") ||
            (upper.contains("ASIAN") && upper.contains("FAMILY MARKET"))
    }

    override val extraNoise = listOf(
        Regex("""\bREGULAR\s?PRICE\b|\bPROMOTIONAL\s?PRICE\b|\bPROMOTIONS?\b"""),
        Regex("""\bEACH\s*$"""),
        Regex("""\bLANE\s+\d""")
    )

    override val extraAbbreviations = mapOf("FLV" to "Flavor")

    /**
     * Turns `2  COOKED BEEF MEATBALLS  $13.18` into `COOKED BEEF MEATBALLS  $13.18` followed by
     * `2 @ 6.59`, the "item, then its count" shape the base parser reads, drops the "T" flag,
     * and joins a wrapped name (`... LONGJING GREEN TEA` / `FLAVOR`) back onto its item.
     */
    override fun preprocess(lines: List<String>): List<String> = splitItems(joinColumns(lines))

    /**
     * The name is always the first line to the right of the quantity. OCR can read the
     * quantity or the price column as a line of its own: `1` / `DESSERT TOFU  $1.79`, or
     * `1  DESSERT TOFU` / `$1.79`. Put those back on one line.
     */
    private fun joinColumns(lines: List<String>): List<String> {
        val out = mutableListOf<String>()
        for (line in lines) {
            val previous = out.lastOrNull()
            if (previous != null && BARE_QTY.matches(previous) && line.first().isLetter()) {
                out[out.lastIndex] = "$previous  $line"
            } else if (previous != null && BARE_PRICE.matches(line) &&
                UNPRICED_ITEM.matches(previous)
            ) {
                out[out.lastIndex] = "$previous  $line"
            } else {
                out.add(line)
            }
        }
        return out
    }

    private fun splitItems(lines: List<String>): List<String> {
        val out = mutableListOf<String>()
        var lastItem = -1 // index in [out] of the item on the line just before this one
        lines.forEachIndexed { i, line ->
            val item = QTY_ITEM.matchEntire(line)
            if (item != null) {
                val quantity = item.groupValues[1].toInt()
                val price = item.groupValues[3]
                out.add("${item.groupValues[2]}  $price")
                lastItem = out.lastIndex
                val cents = toCents(price)
                if (quantity > 1 && cents != null) {
                    val each = cents / quantity
                    out.add("$quantity @ ${each / 100}.${(each % 100).toString().padStart(2, '0')}")
                }
                return@forEachIndexed
            }
            val nextIsItem = lines.getOrNull(i + 1)?.let { QTY_ITEM.matches(it) } == true
            if (lastItem >= 0 && WRAPPED_NAME.matches(line) && !isNoise(line) && !nextIsItem) {
                // A heading is always followed by an item; a wrapped name is not.
                val wrapped = out[lastItem]
                val price = TRAILING_PRICE.find(wrapped)!!.value.trim()
                out[lastItem] = "${stripPrice(wrapped).trimEnd()} $line  $price"
            } else {
                out.add(line)
            }
            lastItem = -1
        }
        return out
    }

    private companion object {
        val QTY_ITEM =
            Regex("""^(\d{1,3})\s+(.*?\S)\s+(?:T\s+)?[$]?(\d{1,3}(?:,\d{3})*\.\d{2})$""")
        val WRAPPED_NAME = Regex("""^[A-Za-z][A-Za-z &'/-]*$""")
        val BARE_QTY = Regex("""^\d{1,3}$""")
        val BARE_PRICE = Regex("""^(?:T\s+)?[$]?\d{1,3}(?:,\d{3})*\.\d{2}$""")
        val UNPRICED_ITEM = Regex("""^\d{1,3}\s+[A-Za-z][^$]*[A-Za-z]$""")
    }
}
