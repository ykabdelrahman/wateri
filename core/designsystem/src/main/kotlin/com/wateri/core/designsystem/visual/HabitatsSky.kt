package com.wateri.core.designsystem.visual

/** A sea on a tiny planet, with floating islands and quartz spires along the water. */
internal val orbit by lazy {
    Scenery(
        day = WaterPalette(0xFFE5C9FF, 0xFF9BDFFF, 0xFF828EEC, 0xFF6559C5),
        night = WaterPalette(0xFF604996, 0xFF5966BE, 0xFF473F9A, 0xFF211F59),
        shore = listOf(
            Detail(
                0xFFFFFFFF,
                0xFFFFE8C7,
                "M17 50L35 27L23 55Q18 60 17 50ZM302 80L344 34L311 84Q304 89 302 80Z " +
                    "M351 113L376 89L355 117Q349 118 351 113Z",
            ),
            Detail(
                0xFFFFFBFF,
                0xFFFFFFFF,
                "M45 111Q55 112 55 101Q55 112 65 111Q55 114 55 121Q55 113 45 111Z " +
                    "M373 26L377 36L386 40L377 44L373 54L369 44L360 40L369 36Z " +
                    "M104 81L106 88L113 90L106 92L104 99L102 92L95 90L102 88Z",
            ),
            Detail(
                0xFF8A6BBE,
                0xFF37366A,
                "M0 101L37 86L71 96L28 122L19 117L6 117ZM329 122L360 106L398 120L377 143L346 140Z",
            ),
            Detail(
                0xFFAF8ADD,
                0xFF5951A5,
                "M0 101L36 92L28 122ZM329 122L358 114L377 143L346 140Z",
            ),
            Detail(
                0xFFFFDAC9,
                0xFFFFA5CC,
                "M0 101L37 84L71 96L30 107ZM329 122L360 106L398 120L367 128Z",
            ),
            Detail(
                0xFF9A88E2,
                0xFF49468E,
                "M0 155L37 132L58 157L98 113L133 162H292L325 146L372 159L400 130V173H0Z",
            ),
            Detail(
                0xFFFFAECD,
                0xFF7755A1,
                "M0 152L41 130L7 161L98 113L63 167H0ZM330 170L400 138V168L371 162Z",
            ),
        ),
        foreground = listOf(
            Detail(
                0xFF594EAE,
                0xFF2B2567,
                "M0 251L23 192L45 239L76 220L104 268L154 290H0ZM400 227L379 174L360 227L320 209L302 257L261 290H400Z",
            ),
            Detail(
                0xFFAF8FFF,
                0xFF7160BD,
                "M0 235L23 192L33 231L26 277ZM32 254L76 220L70 257L43 290ZM400 227L379 174L369 201L377 257Z " +
                    "M352 246L320 209L320 252L374 290Z",
            ),
            Detail(
                0xFFFFC7E9,
                0xFFE79DFF,
                "M0 235L23 192L21 227ZM32 254L76 220L56 252ZM385 216L379 174L369 201ZM352 246L320 209L328 233Z",
            ),
            Detail(
                0xFF54D2E5,
                0xFF449DCF,
                "M0 219L36 260L40 290H0ZM78 290L88 257L130 230L134 268L120 290ZM400 213L374 239L363 290H400Z " +
                    "M335 290L310 242L271 236L280 276L291 290Z",
            ),
            Detail(
                0xFFAFFBFF,
                0xFF84F7FC,
                "M0 219L36 260L14 253ZM78 290L88 257L130 230L115 257ZM400 213L374 239L363 290L389 244Z " +
                    "M335 290L310 242L271 236L302 259Z",
            ),
            Detail(
                0xFFFFF7C2,
                0xFFFFF2B6,
                "M38 189L43 201L53 205L43 208L38 219L35 208L23 205L35 201ZM329 190L331 198L340 201L331 204 " +
                    "L329 212L326 204L317 201L326 198ZM69 264L73 273L82 276L73 279L69 288L66 279L57 276L66 273Z",
            ),
        ),
    )
}
