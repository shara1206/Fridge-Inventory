package com.sharawang.fridge.data.names

import com.sharawang.fridge.data.local.Store
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NameMemoryTest {

    @Test
    fun `a rename is remembered per store despite spacing and case`() {
        val memory = NameMemory.learn(
            emptyMap(),
            Store.TT,
            listOf("VDH UPGRADED VERS INST RC NDL" to " 螺蛳粉 ")
        )
        assertEquals("螺蛳粉", NameMemory.lookup(memory, Store.TT, "vdh  upgraded vers inst rc ndl"))
        assertNull(NameMemory.lookup(memory, Store.HMART, "VDH UPGRADED VERS INST RC NDL"))
    }

    @Test
    fun `keeping the receipt name forgets an earlier rename`() {
        val memory = NameMemory.learn(
            mapOf("TT|PEA TIPS" to "豌豆"),
            Store.TT,
            listOf("PEA TIPS" to "pea tips")
        )
        assertTrue(memory.isEmpty())
    }

    @Test
    fun `own renames win over the starter table, which only applies in Chinese`() {
        assertEquals("莴笋", NameMemory.suggest(emptyMap(), Store.TT, "LETTUCE STEM", chinese = true))
        assertNull(NameMemory.suggest(emptyMap(), Store.TT, "LETTUCE STEM", chinese = false))
        val own = mapOf("ASIAN_FAMILY_MARKET|DESSERT TOFU" to "甜豆花")
        assertEquals(
            "甜豆花",
            NameMemory.suggest(own, Store.ASIAN_FAMILY_MARKET, "Dessert Tofu", chinese = true)
        )
        assertEquals("豆腐花", NameMemory.suggest(own, Store.OTHER, "DESSERT TOFU", chinese = true))
        assertNull(NameMemory.suggest(emptyMap(), Store.OTHER, "PEA TIPS SALAD", chinese = true))
    }

    @Test
    fun `list form round-trips and drops blanks`() {
        val memory = mapOf("TT|LETTUCE STEM" to "莴笋", "COSTCO|PERSIMMONS" to "柿子")
        assertEquals(memory, NameMemory.fromList(NameMemory.toList(memory)))
        assertTrue(
            NameMemory.fromList(listOf(RememberedName(Store.TT, " ", "x"))).isEmpty()
        )
    }
}
