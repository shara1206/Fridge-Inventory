package com.sharawang.fridge.data.names

import com.sharawang.fridge.data.local.Store

/** One remembered rename: this store prints [receiptName], the user calls it [name]. */
data class RememberedName(val store: Store, val receiptName: String, val name: String)

/**
 * Remembers what the user renamed a receipt line to, per store, so the next receipt with the
 * same line comes in already named. Receipts from Chinese supermarkets are English and
 * abbreviated ("VDH UPGRADED VERS INST RC NDL"), and no store publishes a lookup table, so
 * the user's own corrections are the only source that is always right.
 *
 * Pure logic over a plain map; storage lives in [NameMemoryRepository]. Ported to
 * `web/js/names.js`.
 */
object NameMemory {

    /** Receipt printers are not consistent about spacing or case between visits. */
    fun normalize(receiptName: String): String =
        receiptName.trim().replace(Regex("\\s+"), " ").uppercase()

    fun key(store: Store, receiptName: String): String = "${store.name}|${normalize(receiptName)}"

    fun lookup(memory: Map<String, String>, store: Store, receiptName: String): String? =
        memory[key(store, receiptName)]

    /**
     * The user's own rename for this store first; then, for someone using the app in Chinese,
     * the built-in [STARTER] table, which matches the whole receipt name at any store.
     */
    fun suggest(
        memory: Map<String, String>,
        store: Store,
        receiptName: String,
        chinese: Boolean
    ): String? = lookup(memory, store, receiptName)
        ?: if (chinese) STARTER[normalize(receiptName)] else null

    /**
     * Common Chinese-kitchen produce and staples as US receipts print them. Whole-name matches
     * only: a partial match would rename "PEA TIPS SALAD" to something it is not. Kept in step
     * with `STARTER` in `web/js/names.js` (a web test compares the two).
     */
    val STARTER: Map<String, String> = mapOf(
        "LETTUCE STEM" to "莴笋",
        "PEA TIPS" to "豆苗",
        "PEA SHOOTS" to "豆苗",
        "SHANGHAI BOK CHOY" to "上海青",
        "BABY BOK CHOY" to "小白菜",
        "NAPA CABBAGE" to "大白菜",
        "CHOY SUM" to "菜心",
        "GAI LAN" to "芥兰",
        "CHINESE BROCCOLI" to "芥兰",
        "A CHOY" to "油麦菜",
        "YU CHOY" to "油菜",
        "ON CHOY" to "空心菜",
        "WATER SPINACH" to "空心菜",
        "CHINESE CHIVES" to "韭菜",
        "GARLIC CHIVES" to "韭菜",
        "CHINESE EGGPLANT" to "茄子",
        "BITTER MELON" to "苦瓜",
        "WINTER MELON" to "冬瓜",
        "SPONGE GOURD" to "丝瓜",
        "LOOFAH" to "丝瓜",
        "CHAYOTE" to "佛手瓜",
        "LOTUS ROOT" to "莲藕",
        "TARO" to "芋头",
        "DAIKON" to "白萝卜",
        "BEAN SPROUTS" to "豆芽",
        "SOYBEAN SPROUTS" to "黄豆芽",
        "MUNG BEAN SPROUTS" to "绿豆芽",
        "ENOKI MUSHROOM" to "金针菇",
        "KING OYSTER MUSHROOM" to "杏鲍菇",
        "SHIITAKE MUSHROOM" to "香菇",
        "GINGER" to "姜",
        "GREEN ONION" to "葱",
        "SCALLION" to "葱",
        "CILANTRO" to "香菜",
        "FIRM TOFU" to "老豆腐",
        "SOFT TOFU" to "嫩豆腐",
        "DESSERT TOFU" to "豆腐花",
        "PORK BELLY" to "五花肉",
        "BEEF TENDON" to "牛筋",
        "BEEF SHANK" to "牛腱",
        "BEEF MEATBALLS" to "牛肉丸",
        "COOKED BEEF MEATBALLS" to "牛肉丸",
        "FISH BALLS" to "鱼丸",
        "PERSIMMONS" to "柿子",
        "DRAGON FRUIT" to "火龙果",
        "LYCHEE" to "荔枝",
        "LONGAN" to "龙眼"
    )

    /**
     * Folds what the user committed into the memory. A line kept under its receipt name
     * forgets any earlier rename, so typing the English name back is how to undo a wrong one.
     *
     * @param lines receipt name to the name the user saved it under.
     */
    fun learn(
        memory: Map<String, String>,
        store: Store,
        lines: List<Pair<String, String>>
    ): Map<String, String> {
        val out = memory.toMutableMap()
        lines.forEach { (receiptName, saved) ->
            if (normalize(receiptName).isEmpty()) return@forEach
            val name = saved.trim()
            val key = key(store, receiptName)
            if (name.isEmpty() || normalize(name) == normalize(receiptName)) {
                out.remove(key)
            } else {
                out[key] = name
            }
        }
        return out
    }

    fun toList(memory: Map<String, String>): List<RememberedName> =
        memory.mapNotNull { (key, name) ->
            val store = Store.entries.firstOrNull { key.startsWith("${it.name}|") }
                ?: return@mapNotNull null
            RememberedName(store, key.substringAfter('|'), name)
        }.sortedWith(compareBy({ it.store.name }, { it.receiptName }))

    fun fromList(names: List<RememberedName>): Map<String, String> =
        names.filter { normalize(it.receiptName).isNotEmpty() && it.name.isNotBlank() }
            .associate { key(it.store, it.receiptName) to it.name.trim() }
}
