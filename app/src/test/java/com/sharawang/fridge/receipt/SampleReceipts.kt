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

    // Real receipts from Bellevue / Kirkland, read from photos (Dec 2026). Card, member,
    // approval and reference numbers edited.

    val H_MART_BELLEVUE = """
        H MART
        100 108th Ave NE 108 & Main
        Bellevue, WA. 98004
        TEL (425) 990-8000
        Your Cashier was Cashier7
        BEEF SHORT RIB FOR  18.31 F
        BEEF SHORT RIB FOR  18.17 F
        TS SOYBEAN PUDDING  4.99 F
        CC SUNFLOWER SEED  2.98 F
        Regular Price 4.49 , You saved 1.51
        CC SUNFLOWER SEED  2.98 F
        Regular Price 4.49 , You saved 1.51
        SR)TRADIONAL TOFU  1.79 F
        SR) COCONUT TOFU D  1.79 F
        RFC FZ BEEF TENDON  7.99 F
        GW.FZ BEEF MEAT BA  7.99 F
        SR) MAN EGG TUBE 8  3.29 F
        SR) MAN EGG TUBE 8  3.29 F
        BCD) SOON TOFU SOU  3.49 F
        CC SUNFLOWER SEED  2.98 F
        Regular Price 4.49 , You saved 1.51
        PROD)LARGE AVOCADO  2.99 F
        TAX  0.00
        **** BALANCE  83.03
        Visa Credit - H
        ACCOUNT NUMBER: ************1234
        APPROVAL CODE: 000000
        SEQUENCE NUMBER: 1802
        TOTAL AMOUNT: $83.03
        RESPONSE CODE: APPROVED
        10/27/26 07:10pm 107 1
        Visa  83.03
        CHANGE  0.00
        TOTAL NUMBER OF ITEMS SOLD =  14
        By Shopping at HMART you saved:
        on 3 Great Buy Items, 4.53
        And overall, you SAVED 4.53 Today!!
        THANK YOU FOR SHOPPING AT HMART
        10/27/26 07:10pm 502 1 304 107
        RETURN POLICY
        Returns must be made within 7 days of
        the original purchase date on the
        receipt. Meat, fish, produce and dairy
        products must be returned within
        2 hours. Products must be in original
        condition for return. Original receipt
        is required for all returns.
        00000000000000000000000
        ** Thank You and please come again **
    """.trimIndent()

    val UWAJIMAYA = """
        UWAJIMAYA
        UWAJIMAYA BELLEVUE
        699 120th AVE NE
        BELLEVUE, WA 98005
        Phone: (425)747-9012
        WWW.UWAJIMAYA.COM
        OPEN DAILY: 9:00 AM - 9:00 PM
        NOW HIRING
        WWW.UWAJIMAYA.COM/CAREERS
        DELI
        ONIGIRI, TUNA MAYO  2.49 TF
        20905200000
        DELI COLD CASE
        NOBO SAKE ONIGIRI  3.49 F
        451151750418
        GROCERY
        HOUSE GELATIN COOKNG  3.79 F
        490240233306
        INA ORANGE JELLY MIX  6.69 F
        490113888313
        SUBTOTAL  4  16.46
        SALES TAX  .26
        TOTAL  16.72
        DUE  16.72
        *VISA*  16.72
        EPS Response Desc APPROVED
        10/27/2026  13:42:09
        CHASE VISA  Entry Method:Cntctless
        CARD #:  XXXXXXXXXXXX1234
        PURCHASE  - APPROVED
        AUTH CODE:000000
        Mode:  Issuer
        AID:  A0000000031010
        TVR:  0000000000
        IAD:  06021203A00000
        TSI:  0000  ARC:  00
        TC:  0000000000000000
        MID: 000000  TID: 001  RRN: 000000
        Total:  USD$ 16.72
        CHANGE DUE  .00
        CREDIT/EXCHANGE WITHIN 7 DAYS OF
        PURCHASE FOR FOOD ITEMS, 30 DAYS FOR
        NONFOOD ITEMS WHICH ARE UNUSED AND
        ACCOMPANIED WITH RECEIPT.
        NO RETURNS FOR SPECIFIED ITEMS.
        ALL ALCOHOL SALES ARE FINAL.
        SEE STORE FOR MORE DETAILS.
        THANK YOU
        FOR SHOPPING!
        RESTROOM CODE: 0000
        10/27/2026  61 201  1:42 PM
        61-000000
    """.trimIndent()

    val COSTCO = """
        COSTCO
        WHOLESALE
        Kirkland #08
        8629 120th Avenue NE
        Kirkland, WA 98033
        SELF-CHECKOUT
        FB Member 111111111111
        1895187 GLAD TAKEAWY  11.99 A
        0000394310 / 1895187  3.00-A
        E  112218 HAAGEN DAZS  12.99
        1274752 OADWMN50+300  19.99 A
        0000393454 / 1274752  4.00-A
        1274751 OADMNS50+300  19.99 A
        0000393455 / 1274751  4.00-A
        1957823 SR VITAMIN B  23.99 A
        2848101 CASCSHNBOOST  17.99 A
        0000395341 / 2848101  4.00-A
        E  1450796 BARE CHCK CH  17.99
        E  8595 PERSIMMONS  11.99
        SUBTOTAL  121.92
        TAX  8.21
        **** TOTAL  130.13
        XXXXXXXXXXXX1234  H
        AID: A0000000031010
        Seq# 000000  App#: 000000
        Visa  Resp: APPROVED
        APPROVED - Purchase
        AMOUNT: $130.13
        Visa  130.13
        CHANGE  0.00
        A 10.400% TAX  8.21
        TOTAL TAX  8.21
        TOTAL NUMBER OF ITEMS SOLD =  8
        INSTANT SAVINGS  $ 15.00
        10/20/2026 14:33 8 201 129 701
        21000820101292610000000
        OP#: 701 Name: SCO
        Thank You! Please Come Again
        Items Sold: 8
        FB 10/20/2026 14:33
    """.trimIndent()

    // Asian Family Market Bellevue, Dec 2026: quantity first, promo lines under sale items,
    // category headings, a wrapped name and a "T" flag before the price.
    val ASIAN_FAMILY_MARKET = """
        ASIAN 百家
        FAMILY MARKET
        百味相伴·家不再远
        A JOURNEY TO ASIA
        Bellevue | (425)-643-8558
        www.asianfamilymkt.com
        Lane 5
        Cashier: HONG L.
        Dec 11, 2026 07:56 PM
        CHIPS NUTS
        1  RICE CRACKERS FIVE SPICE FLAVOR  $2.99
        Regular Price $3.99
        Promotional Price ($1.00 Off) $2.99
        1  RICE CRACKERS SPICY FLAVOR  $2.99
        Regular Price $3.99
        Promotional Price ($1.00 Off) $2.99
        COOKIE PUFFED
        1  LONGJING GREEN TEA CAKE  $9.99
        1  MUNG BEAN CAKE LONGJING GREEN TEA  $9.99
        FLAVOR
        COOLER FOOD
        1  DESSERT TOFU  $1.79
        FROZEN FOOD
        2  COOKED BEEF MEATBALLS  $13.18
        $6.59 each
        HERB MIX TEA CANDY
        1  INSTANT SOFT TOFU POWDER  $4.99
        INSTANT NOODLE
        13 INSTANT RICE NOODLES  $38.87
        $2.99 each
        Regular Price $55.77
        Promotional Price ($1.30 Off) $38.87
        PEARS
        1  PEAR 21TH CENTURY 4CT PACK 35941  $4.49
        SNACK MEAT FLOSS
        1  SPICY SOYBEAN SNACK  $1.99
        1  ORIGINAL FLV JUICY STINKY TOFU  $4.99
        1  KONJAC SNACK SESAME PASTE FLAVOR  $5.49
        SOFT DRINK TAX
        1  JASMINE HONEY TEA  T $13.99
        Regular Price $25.35
        Promotional Price ($11.36 Off) $13.99
        Sales Tax - Bellevue
        1  TANGERINE PEEL & PLUM  T $13.99
        Regular Price $25.35
        Promotional Price ($11.36 Off) $13.99
        Sales Tax - Bellevue
        Savings & Rewards
        Reward Points Earned  129
        Promotions  $41.62
        Overall Savings  $41.62
    """.trimIndent()
}
