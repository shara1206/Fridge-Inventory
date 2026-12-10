package com.sharawang.fridge.receipt

/**
 * OCR-style text captured from real receipt layouts (values edited). These are the
 * regression fixtures for the parsers: when a parse goes wrong on a real trip, paste the
 * raw text from the Purchase row in here and fix the parser against it.
 */
object SampleReceipts {

    val H_MART = """
        H MART
        1234 Any Street
        Tel: 703-555-0134
        04/12/2026  14:22
        0000012345678 ORG SPNCH 5OZ        4.99
        0000098765432 PORK BELLY SLICE    12.45
        0.86 lb @ 14.47/lb
        NAPA CABBAGE                       2.57
        TOFU FIRM 19OZ                     2.29
        SUBTOTAL                          22.30
        TAX                                0.89
        TOTAL                             23.19
        VISA ****1234                     23.19
        THANK YOU
    """.trimIndent()

    val TT = """
        T&T SUPERMARKET
        大統華
        Store #124
        2026-04-15
        上海青 SHANGHAI BOK CHOY            3.29 T
        豬肉 PORK BELLY 500G                8.99 T
        凍餃子 FRZN DMPLNG                  6.49
        2 @ 3.25
        GST                                 0.65
        SUBTOTAL                           18.77
        TOTAL                              19.42
        INTERAC DEBIT CARD                 19.42
    """.trimIndent()

    /**
     * T&T US (Bellevue, WA), Dec 2026: section headers, "FP" price prefix, the weight or
     * count line sits under the name and carries the price, then a duplicate card slip after
     * "=====". Member, card, reference and cashier values edited.
     */
    val TT_US = """
        T&T Supermarket US
        Bellevue Store
        12620 SE 41ST PL BELLEVUE WA 98006
        Ph: (425) 555-0100
        12/08/26 2:50:22 PM                     Clerk
        ***600012345                           $0.00
        GROCERY
        VITA CHRYSANTHEMUM TEA               FP $4.99 T
        KONJAC LIANGPI SPICY FLAVOR          FP $2.39
        VDH UPGRADED VERS INST RC NDL        FP $4.99
        FOOD
        RAISIN TRAY BUN                      FP $6.50
        PLAIN TRAY BUN                       FP $5.50
        MANGO COCONUT CREAM BUN              FP $2.50
        CAKE WITH PORK FLUFF                 FP $4.00
        PRODUCE
        LOTUS ROOT
        1.22 lb @ $1.98/lb                   FP $2.42
        (SALE) SING GUA
        0.40 lb @ $0.99/lb                   FP $0.40
        GREEN ONION                          FP $0.59
        LETTUCE STEM
        1.47 lb @ $2.98/lb                   FP $4.38
        PEATIPS
        1.17 lb @ $4.98/lb                   FP $5.83
        KING OYSTER MUSHROOM                 FP $3.99
        EASY OPEN COCONUT
        3 @ 3/$10.00                        FP $10.00
        DELI
        HD DARK CHOCOLATE ICECREAM BAR       FP $5.99
        FIVE RAMS TARO ICE CREAM CONE        FP $9.99
        FIVE RAMS CHOCOLATE IC CONE          FP $9.99
        Points  80                             $0.00
        ------------------------------------------------
        SUB TOTAL                             $84.45
        State Sales Tax                        $0.32
        Local Sales Tax                        $0.19
        ------------------------------------------------
        TOTAL                                 $84.96
        Visa                                  $84.96
        Reference# 000000000000
        Total points in this transaction: 80
        Points balance            : 1000
        Item count: 19
        12/08/26 2:50:22 PM                     Clerk
        Trans:000001             Terminal:000000000-000000
        ================================================
        Transaction Receipt
        T&T Supermarket US
        Bellevue Store
        12620 SE 41ST PL BELLEVUE WA 98006
        CLERK ID: 1
        CREDIT CARD
        SALE
        VISA                    ************0000
        ENTRY LEGEND/MODE: CHIP READ/CONTACT
        DATE: 12/08/2026  TIME: 15:57:09
        INVOICE: 000001
        REFERENCE: 000000000000
        AUTH CODE: 000000
        AMOUNT                      USD$ 84.96
        ==========
        TOTAL                       USD$ 84.96
        APPROVED - THANK YOU
    """.trimIndent()

    val TRADER_JOES = """
        TRADER JOE'S
        Store 546  Cambridge MA
        04/20/26
        ORGANIC BABY SPINACH               2.99
        MANDARIN ORANGE CHICKEN            6.98
        2 @ 3.49
        UNSWT VANILLA ALMOND BEVERAGE      2.79
        ITEMS 4
        SUBTOTAL                          12.76
        TOTAL                             12.76
    """.trimIndent()

    val WHOLE_FOODS = """
        WHOLE FOODS MARKET
        04/22/2026
        365 ORG WHL MILK 1GAL              4.29
        ORG STRWBRY 1LB                    5.99
        AIRCHL CHKN BRST                  11.24
        1.42 lb @ 7.92/lb
        PRIME SAVINGS                     -2.00
        SUBTOTAL                          21.52
        TOTAL                             22.94
    """.trimIndent()

    val UNKNOWN_STORE = """
        CORNER GROCERY
        05/02/2026
        WHOLE MILK 1/2 GAL                 3.49
        BANANAS                            1.18
        TOTAL                              4.67
    """.trimIndent()
}
