package com.sharawang.fridge.receipt

import com.sharawang.fridge.data.local.Store
import com.sharawang.fridge.receipt.parser.Parsers
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ParserTest {

    private fun parse(raw: String): ParsedReceipt = Parsers.forText(raw).parse(raw)

    private fun names(receipt: ParsedReceipt) = receipt.lines.map { it.name }

    // ---- store detection ---------------------------------------------------

    @Test
    fun `detects each store`() {
        assertEquals(Store.HMART, parse(SampleReceipts.H_MART).store)
        assertEquals(Store.TT, parse(SampleReceipts.TT).store)
        assertEquals(Store.TRADER_JOES, parse(SampleReceipts.TRADER_JOES).store)
        assertEquals(Store.WHOLE_FOODS, parse(SampleReceipts.WHOLE_FOODS).store)
        assertEquals(Store.COSTCO, parse(SampleReceipts.COSTCO).store)
        assertEquals(Store.UWAJIMAYA, parse(SampleReceipts.UWAJIMAYA).store)
        assertEquals(
            Store.ASIAN_FAMILY_MARKET,
            parse(SampleReceipts.ASIAN_FAMILY_MARKET).store
        )
        assertEquals(Store.OTHER, parse(SampleReceipts.UNKNOWN_STORE).store)
    }

    // ---- noise rejection ---------------------------------------------------

    @Test
    fun `drops totals taxes and payment lines`() {
        val receipts = listOf(
            SampleReceipts.H_MART,
            SampleReceipts.TT,
            SampleReceipts.TT_US,
            SampleReceipts.TRADER_JOES,
            SampleReceipts.WHOLE_FOODS,
            SampleReceipts.UNKNOWN_STORE,
            SampleReceipts.H_MART_BELLEVUE,
            SampleReceipts.COSTCO,
            SampleReceipts.UWAJIMAYA,
            SampleReceipts.ASIAN_FAMILY_MARKET
        ).map { parse(it) }

        val forbidden = listOf("total", "tax", "visa", "gst", "savings", "interac", "items")
        receipts.forEach { receipt ->
            names(receipt).forEach { name ->
                forbidden.forEach { word ->
                    assertTrue(
                        "parsed a noise line as an item: '$name'",
                        !name.lowercase().contains(word)
                    )
                }
            }
        }
    }

    // ---- H-Mart ------------------------------------------------------------

    @Test
    fun `hmart strips upc codes and expands abbreviations`() {
        val receipt = parse(SampleReceipts.H_MART)
        assertEquals(4, receipt.lines.size)
        assertTrue(names(receipt).contains("Organic Spinach 5oz"))
        assertTrue(names(receipt).contains("Pork Belly Slice"))
        assertTrue(names(receipt).contains("Napa Cabbage"))
    }

    @Test
    fun `hmart reads date and total`() {
        val receipt = parse(SampleReceipts.H_MART)
        assertEquals(LocalDate.of(2026, 4, 12), receipt.purchasedOn)
        assertEquals(2319, receipt.totalCents)
    }

    @Test
    fun `hmart applies weight line to the preceding item`() {
        val receipt = parse(SampleReceipts.H_MART)
        val porkBelly = receipt.lines.first { it.name.startsWith("Pork Belly") }
        assertEquals(0.86, porkBelly.quantity, 0.001)
        assertEquals(1245, porkBelly.priceCents)
    }

    // ---- T&T ---------------------------------------------------------------

    @Test
    fun `tt keeps chinese names and strips tax flags`() {
        val receipt = parse(SampleReceipts.TT)
        assertEquals(3, receipt.lines.size)
        assertTrue(names(receipt).any { it.contains("上海青") && it.contains("Bok Choy") })
        val bokChoy = receipt.lines.first { it.name.contains("上海青") }
        assertEquals(329, bokChoy.priceCents)
    }

    @Test
    fun `tt reads iso date and count multiplier`() {
        val receipt = parse(SampleReceipts.TT)
        assertEquals(LocalDate.of(2026, 4, 15), receipt.purchasedOn)
        val dumplings = receipt.lines.first { it.name.contains("Dumpling") }
        assertEquals(2.0, dumplings.quantity, 0.001)
    }

    @Test
    fun `tt us reads every item date and total`() {
        val receipt = parse(SampleReceipts.TT_US)
        assertEquals(Store.TT, receipt.store)
        assertEquals(LocalDate.of(2026, 12, 8), receipt.purchasedOn)
        assertEquals(8496, receipt.totalCents)
        assertEquals(17, receipt.lines.size)
        assertEquals(8445, receipt.lines.sumOf { it.priceCents ?: 0 }) // SUB TOTAL
    }

    @Test
    fun `tt us puts weight and multi buy lines on the item above them`() {
        val receipt = parse(SampleReceipts.TT_US)
        val lotus = receipt.lines.first { it.name == "Lotus Root" }
        assertEquals(1.22, lotus.quantity, 0.001)
        assertEquals(242, lotus.priceCents)
        assertEquals(40, receipt.lines.first { it.name == "Sing Gua" }.priceCents)
        val coconut = receipt.lines.first { it.name == "Easy Open Coconut" }
        assertEquals(3.0, coconut.quantity, 0.001)
        assertEquals(1000, coconut.priceCents)
        assertEquals(1.0, receipt.lines.first { it.name == "Green Onion" }.quantity, 0.001)
    }

    @Test
    fun `tt us drops fp flags sale tags and the card slip`() {
        val receipt = parse(SampleReceipts.TT_US)
        assertTrue(names(receipt).contains("Vita Chrysanthemum Tea"))
        assertTrue(names(receipt).contains("Five Rams Chocolate Ice Cream Cone"))
        val unexpected = Regex("""\bFP\b|SALE|Amount|Usd|Points""", RegexOption.IGNORE_CASE)
        names(receipt).forEach { name ->
            assertTrue("unexpected item: '$name'", !unexpected.containsMatchIn(name))
        }
    }

    // ---- Trader Joe's ------------------------------------------------------

    @Test
    fun `trader joes handles two digit year and quantity`() {
        val receipt = parse(SampleReceipts.TRADER_JOES)
        assertEquals(LocalDate.of(2026, 4, 20), receipt.purchasedOn)
        assertEquals(3, receipt.lines.size)
        val chicken = receipt.lines.first { it.name.contains("Chicken") }
        assertEquals(2.0, chicken.quantity, 0.001)
        assertTrue(names(receipt).any { it.startsWith("Unsweetened Vanilla") })
    }

    // ---- Whole Foods -------------------------------------------------------

    @Test
    fun `whole foods keeps 365 brand and drops prime savings`() {
        val receipt = parse(SampleReceipts.WHOLE_FOODS)
        assertEquals(3, receipt.lines.size)
        assertTrue(names(receipt).any { it.startsWith("365 Organic Whole Milk") })
        assertTrue(names(receipt).none { it.contains("Prime") })
        val chicken = receipt.lines.first { it.name.contains("Chicken") }
        assertEquals(1.42, chicken.quantity, 0.001)
    }

    @Test
    fun `hmart skips regular price and savings lines and brand prefixes`() {
        val receipt = parse(SampleReceipts.H_MART_BELLEVUE)
        assertEquals(Store.HMART, receipt.store)
        assertEquals(LocalDate.of(2026, 10, 27), receipt.purchasedOn)
        assertEquals(14, receipt.lines.size)
        val noise = Regex("Regular|Saved|Balance|Great Buy", RegexOption.IGNORE_CASE)
        assertTrue(names(receipt).none { noise.containsMatchIn(it) })
        assertTrue(names(receipt).contains("Large Avocado"))
        assertTrue(names(receipt).contains("Coconut Tofu D"))
        assertEquals(8303, receipt.lines.sumOf { it.priceCents ?: 0 })
    }

    // ---- Costco ------------------------------------------------------------

    @Test
    fun `costco takes instant savings off the item they name`() {
        val receipt = parse(SampleReceipts.COSTCO)
        assertEquals(LocalDate.of(2026, 10, 20), receipt.purchasedOn)
        assertEquals(8, receipt.lines.size)
        fun price(start: String) = receipt.lines.first { it.name.startsWith(start) }.priceCents
        assertEquals(899, price("Glad"))
        assertEquals(1599, price("Oadwmn"))
        assertEquals(1399, price("Cascshnboost"))
        assertEquals(2399, price("SR Vitamin"))
        assertTrue(names(receipt).contains("Persimmons"))
        assertTrue(names(receipt).contains("Haagen Dazs"))
        // What was paid adds up to the printed subtotal.
        assertEquals(12192, receipt.lines.sumOf { it.priceCents ?: 0 })
        assertEquals(13013, receipt.totalCents)
    }

    // ---- Uwajimaya ---------------------------------------------------------

    @Test
    fun `uwajimaya drops the amount due and item codes`() {
        val receipt = parse(SampleReceipts.UWAJIMAYA)
        assertEquals(LocalDate.of(2026, 10, 27), receipt.purchasedOn)
        assertEquals(
            listOf(
                "Onigiri, Tuna Mayo",
                "Nobo Sake Onigiri",
                "House Gelatin Cookng",
                "Ina Orange Jelly Mix"
            ),
            names(receipt)
        )
        assertEquals(1672, receipt.totalCents)
    }

    @Test
    fun `uwajimaya reads a price that OCR put on the UPC row`() {
        val shifted = SampleReceipts.UWAJIMAYA
            .replace(
                "ONIGIRI, TUNA MAYO  2.49 TF\n20905200000",
                "ONIGIRI, TUNA MAYO\n20905200000  2.49 TF"
            )
            .replace(
                "INA ORANGE JELLY MIX  6.69 F\n490113888313",
                "INA ORANGE JELLY MIX\n490113888313  6.69 F"
            )
        assertTrue(shifted != SampleReceipts.UWAJIMAYA)
        val receipt = parse(shifted)
        assertEquals(4, receipt.lines.size)
        assertEquals("Onigiri, Tuna Mayo", receipt.lines[0].name)
        assertEquals(249, receipt.lines[0].priceCents)
        assertEquals(669, receipt.lines[3].priceCents)
    }

    // ---- Asian Family Market ---------------------------------------------

    @Test
    fun `asian family market skips promo lines and reads leading quantities`() {
        val receipt = parse(SampleReceipts.ASIAN_FAMILY_MARKET)
        assertEquals(LocalDate.of(2026, 12, 11), receipt.purchasedOn)
        assertEquals(
            listOf(
                "Rice Crackers Five Spice Flavor",
                "Rice Crackers Spicy Flavor",
                "Longjing Green Tea Cake",
                "Mung Bean Cake Longjing Green Tea Flavor",
                "Dessert Tofu",
                "Cooked Beef Meatballs",
                "Instant Soft Tofu Powder",
                "Instant Rice Noodles",
                "Pear 21th Century 4ct Pack",
                "Spicy Soybean Snack",
                "Original Flavor Juicy Stinky Tofu",
                "Konjac Snack Sesame Paste Flavor",
                "Jasmine Honey Tea",
                "Tangerine Peel & Plum"
            ),
            names(receipt)
        )
        fun line(start: String) = receipt.lines.first { it.name.startsWith(start) }
        assertEquals(2.0, line("Cooked Beef").quantity, 0.0)
        assertEquals(1318, line("Cooked Beef").priceCents)
        assertEquals(13.0, line("Instant Rice").quantity, 0.0)
        assertEquals(3887, line("Instant Rice").priceCents)
        assertEquals(1399, line("Jasmine").priceCents)
        // Promotional prices were paid: regular $171.35 less $41.62 savings.
        assertEquals(12973, receipt.lines.sumOf { it.priceCents ?: 0 })
    }

    @Test
    fun `asian family market rejoins a quantity or price OCR split off the name`() {
        val split = SampleReceipts.ASIAN_FAMILY_MARKET
            .replace("1  DESSERT TOFU  $1.79", "1\nDESSERT TOFU  $1.79")
            .replace("13 INSTANT RICE NOODLES  $38.87", "13 INSTANT RICE NOODLES\n$38.87")
            .replace("1  JASMINE HONEY TEA  T $13.99", "1\nJASMINE HONEY TEA\nT $13.99")
        assertTrue(split != SampleReceipts.ASIAN_FAMILY_MARKET)
        val receipt = parse(split)
        assertEquals(names(parse(SampleReceipts.ASIAN_FAMILY_MARKET)), names(receipt))
        fun line(start: String) = receipt.lines.first { it.name.startsWith(start) }
        assertEquals(179, line("Dessert Tofu").priceCents)
        assertEquals(13.0, line("Instant Rice").quantity, 0.0)
        assertEquals(3887, line("Instant Rice").priceCents)
        assertEquals(1399, line("Jasmine").priceCents)
    }

    @Test
    fun `reads a date written with the month name`() {
        val receipt = parse("CORNER GROCERY\nDecember 3 2026\nBANANAS  1.18")
        assertEquals(LocalDate.of(2026, 12, 3), receipt.purchasedOn)
    }

    // ---- fallback ----------------------------------------------------------

    @Test
    fun `generic parser still reads an unknown receipt`() {
        val receipt = parse(SampleReceipts.UNKNOWN_STORE)
        assertEquals(2, receipt.lines.size)
        assertEquals(467, receipt.totalCents)
        assertNotNull(receipt.purchasedOn)
    }

    @Test
    fun `blank text yields no lines`() {
        assertTrue(parse("").lines.isEmpty())
    }
}
