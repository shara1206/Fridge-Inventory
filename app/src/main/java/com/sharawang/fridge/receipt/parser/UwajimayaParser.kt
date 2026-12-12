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
}
