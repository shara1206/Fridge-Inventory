package com.sharawang.fridge.receipt.parser

import com.sharawang.fridge.data.local.Store

/**
 * T&T Supermarket receipts: bilingual item lines (Chinese name next to the English one),
 * Canadian tax codes after the price, item codes at the front.
 *
 * The Chinese half of the name is kept — it is often the more recognisable half.
 *
 * US stores (e.g. Bellevue) print an "FP" flag before each price and put weighed or
 * multi-buy items on two lines, with the price on the second one:
 * `LOTUS ROOT` / `1.22 lb @ $1.98/lb  FP $2.42`. A card slip follows a row of `=`.
 */
class TtParser : LineBasedParser() {

    override val store = Store.TT

    override fun matches(rawText: String): Boolean {
        val upper = rawText.uppercase()
        return upper.contains("T&T") || upper.contains("T & T") ||
            upper.contains("TNT SUPERMARKET") || rawText.contains("大統華")
    }

    override val extraNoise = listOf(
        Regex("""\bGST\b|\bPST\b|\bHST\b|\bQST\b"""),
        Regex("""\bAIR\s?MILES\b|\bT&T\s?REWARD"""),
        Regex("""\bCAD\b|\bDEPOSIT\b|\bENVIRO\b|\bECO\s?FEE\b"""),
        Regex("""\bDEBIT\s?CARD\b|\bINTERAC\b"""),
        Regex("""\bUSD\b|\bAMOUNT\b""")
    )

    override val extraAbbreviations = mapOf(
        "CHOY" to "Choy", "BOKCHY" to "Bok Choy", "GAILAN" to "Gai Lan",
        "YUCHOI" to "Yu Choy", "TOFU" to "Tofu", "DOUFU" to "Tofu",
        "WNTN" to "Wonton", "DMPL" to "Dumpling", "BBQ" to "BBQ",
        "SHTKE" to "Shiitake", "SHIITK" to "Shiitake", "LTS" to "Lotus",
        "PORKBLY" to "Pork Belly", "FSH" to "Fish", "STMD" to "Steamed",
        "INST" to "Instant", "VERS" to "Version", "IC" to "Ice Cream",
        "ICECREAM" to "Ice Cream", "PEATIPS" to "Pea Tips"
    )

    /**
     * Item codes at T&T can be 5–13 digits and sometimes trail the Chinese name. US receipts
     * also leave an "FP" flag before the price and may start a name with "(SALE)".
     */
    override fun stripCodes(name: String): String =
        super.stripCodes(name.replace(SALE_PREFIX, ""))
            .replace(Regex("""\s+\d{5,}\s*"""), " ")
            .replace(FP_FLAG, "")
            .trim()

    /**
     * Stops at the card slip (it repeats the total as "AMOUNT USD$ ..."), and turns
     * `NAME` / `1.22 lb @ $1.98/lb  FP $2.42` into `NAME  FP $2.42` / `1.22 lb @ $1.98/lb`,
     * the shape the base parser already reads as "item, then its weight".
     */
    override fun preprocess(lines: List<String>): List<String> {
        val out = mutableListOf<String>()
        for (line in lines) {
            if (CARD_SLIP_RULE.matches(line)) break
            val priced = PRICED_MULTIPLIER.matchEntire(line)
            val previous = out.lastOrNull()
            if (priced != null && multiplierQuantity(line) != null &&
                previous != null && trailingPriceCents(previous) == null &&
                multiplierQuantity(previous) == null
            ) {
                out[out.lastIndex] = "$previous  ${priced.groupValues[2]}"
                out.add(priced.groupValues[1])
            } else {
                out.add(line)
            }
        }
        return out
    }

    private companion object {
        val SALE_PREFIX = Regex("""^\(SALE\)\s*""", RegexOption.IGNORE_CASE)
        val FP_FLAG = Regex("""\s+FP$""")
        val CARD_SLIP_RULE = Regex("""^=[=\s]{4,}$""")
        val PRICED_MULTIPLIER =
            Regex("""^(.*@\s*\S+)\s+((?:FP\s+)?[$]?\d{1,3}(?:,\d{3})*\.\d{2}\s*[A-Za-z]?)$""")
    }
}
