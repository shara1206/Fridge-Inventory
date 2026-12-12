package com.sharawang.fridge.receipt.parser

import com.sharawang.fridge.data.local.Store

/**
 * Costco receipts: an "E" tax-exempt flag and the item number before a short name, and
 * instant savings on their own line under the item, "0000394310 / 1895187  3.00-A", naming
 * the item number they come off.
 */
class CostcoParser : LineBasedParser() {

    override val store = Store.COSTCO

    override fun matches(rawText: String): Boolean = rawText.uppercase().contains("COSTCO")

    override val extraNoise = listOf(
        Regex("""\bAMOUNT\b"""),
        Regex("""\bSEQ\s?#|\bOP\s?#|\bAPP\s?#""")
    )

    override val extraAbbreviations = mapOf(
        "CHCK" to "Chicken",
        "TAKEAWY" to "Takeaway"
    )

    override fun stripCodes(name: String): String =
        super.stripCodes(name.replace(TAX_FLAG, "").replace(ITEM_NUMBER, ""))

    // Takes each instant saving off the item it names, so the list shows what was paid, and
    // drops the saving line.
    override fun preprocess(lines: List<String>): List<String> {
        val out = mutableListOf<String>()
        for (line in lines) {
            val saving = INSTANT_SAVINGS.matchEntire(line)
            if (saving == null) {
                out.add(line)
                continue
            }
            val itemNumber = saving.groupValues[1]
            val index = out.indexOfLast {
                it.replace(TAX_FLAG, "").split(Regex("""\s+""")).first() == itemNumber
            }
            if (index < 0) continue
            val price = trailingPriceCents(out[index]) ?: continue
            val off = toCents(saving.groupValues[2]) ?: continue
            val paid = (price - off).coerceAtLeast(0)
            out[index] = "${stripPrice(out[index]).trimEnd()}  ${formatCents(paid)}"
        }
        return out
    }

    private fun formatCents(cents: Int): String =
        "${cents / 100}.${(cents % 100).toString().padStart(2, '0')}"

    private companion object {
        val INSTANT_SAVINGS =
            Regex("""^\d{6,}\s*/\s*(\d{3,})\s+(\d{1,3}(?:,\d{3})*\.\d{2})-\s*[A-Za-z]?$""")
        val TAX_FLAG = Regex("""^E\s+""")
        val ITEM_NUMBER = Regex("""^\d{3,}\s+""")
    }
}
