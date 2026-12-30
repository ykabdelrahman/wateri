package com.wateri.core.designsystem.visual

/** Sheltered turquoise water with coral and forested hills. */
internal val cove by lazy {
    Scenery(
        day = WaterPalette(0xFFF2FFFF, 0xFF89E5ED, 0xFF46C4DC, 0xFF238AC7),
        night = WaterPalette(0xFF35638A, 0xFF3887AB, 0xFF1B547F, 0xFF103753),
        shore = listOf(
            Detail(
                0xFFACE2E2,
                0xFF244C71,
                "M0 121Q24 103 63 132Q91 131 123 160L236 157Q278 120 314 138Q340 116 371 129L400 125V193H0Z",
            ),
            Detail(
                0xFF68C4BB,
                0xFF183C5F,
                "M0 112Q41 100 84 163L138 178H291Q313 154 343 150Q381 115 400 117V188H0Z",
            ),
            Detail(
                0xFFFADE9B,
                0xFF397795,
                "M0 154Q82 147 121 172H283Q337 148 400 160V195H0Z",
            ),
        ),
        foreground = listOf(
            Detail(
                0xFF208BAF,
                0xFF1E6481,
                "M0 286V189Q9 191 11 219Q37 180 25 228C25 245 53 203 51 235Q51 251 24 266L99 290Z " +
                    "M400 282V206Q371 202 373 243Q333 180 347 237Q372 268 304 288Z",
            ),
            Detail(
                0xFF116F91,
                0xFF0E405F,
                "M0 205Q26 207 25 252Q26 224 68 220Q69 240 46 260Q72 245 94 286L87 290H0Z " +
                    "M400 179Q371 191 385 237Q357 192 356 235Q360 249 375 256Q328 229 313 290H400Z",
            ),
            Detail(
                0xFFFF987E,
                0xFFAA7082,
                "M33 292C53 257 19 265 19 248Q19 238 33 250Q23 218 38 224Q42 226 44 249Q62 231 59 245 " +
                    "C57 260 43 249 54 279L52 292ZM376 290Q379 256 395 252Q400 240 380 245Q389 199 374 211 " +
                    "Q370 215 368 236C361 216 346 225 355 238Q374 249 362 290Z",
            ),
        ),
    )
}

/** A freshwater valley framed by reeds, lily pads and water lilies. */
internal val pond by lazy {
    Scenery(
        day = WaterPalette(0xFFFFF5CE, 0xFF8DE6CE, 0xFF4AC3C4, 0xFF258FAD),
        night = WaterPalette(0xFF3B727F, 0xFF429AA0, 0xFF205C79, 0xFF0C3A53),
        shore = listOf(
            Detail(
                0xFFB7E1BE,
                0xFF27536A,
                "M0 109Q26 97 69 108Q141 61 221 122Q264 94 311 114Q349 98 400 90V188H0Z",
            ),
            Detail(
                0xFF71C6A0,
                0xFF1E515D,
                "M0 87Q30 79 73 137Q99 112 167 158H283Q359 87 400 118V189H0Z",
            ),
            Detail(
                0xFF3B997A,
                0xFF153D4B,
                "M0 120Q8 94 19 117Q28 94 35 126Q60 112 65 135Q85 122 96 148L163 161H278Q303 130 323 146 " +
                    "Q338 118 359 129Q360 106 375 114Q393 87 400 113V181H0Z",
            ),
            Detail(
                0xFFACD66C,
                0xFF54887D,
                "M0 143Q46 135 102 157L137 165H276Q348 132 400 147V184H0Z",
            ),
            Detail(
                0xFF6BB557,
                0xFF26605C,
                "M0 162Q50 142 101 170H309Q364 145 400 153V186H0Z",
            ),
        ),
        foreground = listOf(
            Detail(
                0xFF238563,
                0xFF145266,
                "M0 290V202Q15 211 22 249Q14 203 31 183Q37 219 29 247Q44 211 57 218Q41 254 46 290Z " +
                    "M400 290V209Q383 230 385 262Q379 214 364 201Q357 225 369 245Q348 222 337 235L360 290Z",
            ),
            Detail(
                0xFF9ECF52,
                0xFF5A9C89,
                "M8 288Q20 242 11 209L15 210Q26 245 14 290ZM390 290Q374 233 390 205L393 207Q383 231 395 290Z",
            ),
            Detail(
                0xFFD58635,
                0xFFCB8A65,
                "M7 209L3 188Q1 176 10 178Q15 178 17 193L19 207Q21 221 13 221Q8 221 7 209Z " +
                    "M383 206L389 181Q393 170 400 177L394 207Q390 219 383 213Z",
            ),
            Detail(
                0x55271546,
                0x77081B36,
                "M0 269Q17 248 101 268Q140 290 0 293ZM301 268Q320 246 400 256V289Q295 282 301 268Z",
            ),
            Detail(
                0xFF65B64B,
                0xFF277972,
                "M0 253Q41 237 104 261L52 264L93 280Q32 294 0 278ZM400 248Q341 239 299 263L350 261L325 276 " +
                    "Q376 290 400 270Z",
            ),
            Detail(
                0xFFB3E46C,
                0xFF59AA9A,
                "M0 253Q41 237 104 261Q33 252 0 266ZM400 248Q341 239 299 263Q367 247 400 259Z",
            ),
            Detail(
                0xFFEE79A0,
                0xFFDE81AC,
                "M54 264Q28 262 29 240Q37 239 47 247Q42 236 56 223Q68 232 65 247Q75 239 86 240Q82 262 54 264Z " +
                    "M361 257Q340 252 339 235L354 240Q351 229 360 222Q370 231 369 241L383 234Q381 255 361 257Z",
            ),
            Detail(
                0xFFFFD7DC,
                0xFFFFBBD0,
                "M35 246Q55 246 55 262Q41 259 35 246ZM56 261Q58 244 78 245Q71 259 56 261Z " +
                    "M344 240Q359 241 360 255Q347 251 344 240ZM360 255Q361 242 378 240Q372 252 360 255Z",
            ),
            Detail(
                0xFFFFCE52,
                0xFFFFD087,
                "M49 252Q48 245 56 236Q64 245 62 252L56 261ZM355 249L360 234L366 248L360 254Z",
            ),
        ),
    )
}

/** Two palms on a warm beach. A tiny boat sits just outside the wake. */
internal val island by lazy {
    Scenery(
        day = WaterPalette(0xFFFFD898, 0xFF7EEAD9, 0xFF34CED0, 0xFF009AB2),
        night = WaterPalette(0xFF555078, 0xFF337D91, 0xFF1B5571, 0xFF163858),
        shore = listOf(
            Detail(
                0xFFF69A76,
                0xFF433D66,
                "M0 117Q21 91 67 125Q107 125 136 160H307Q364 128 400 137V185H0Z",
            ),
            Detail(
                0xFFDB6A55,
                0xFF312E52,
                "M0 121Q43 103 114 160L140 177H0ZM311 176Q370 137 400 143V180Z",
            ),
            Detail(
                0xFFE6994C,
                0xFF58405C,
                "M14 149Q43 121 42 73L47 74Q49 122 29 152ZM0 156Q22 147 16 102H20Q28 146 9 156Z",
            ),
            Detail(
                0xFF168C7A,
                0xFF163B54,
                "M44 79Q5 96 4 114Q-3 77 39 72Q19 59 0 69Q14 44 40 64Q34 39 6 37Q36 24 45 62Q59 28 93 44 " +
                    "Q62 46 50 68Q79 45 99 76Q77 63 52 74Q80 74 74 111Q65 88 47 80Q48 113 29 124Z",
            ),
            Detail(
                0xFF37BCA2,
                0xFF265D76,
                "M47 71Q56 44 88 44Q55 48 47 75ZM45 71Q20 60 0 69Q10 55 45 71Z",
            ),
            Detail(
                0xFF146865,
                0xFF122D49,
                "M18 103Q32 83 56 93Q32 95 23 106Q42 103 45 127Q34 114 20 111Q12 124 0 122V92Q10 92 18 103Z",
            ),
            Detail(
                0xFFFFC566,
                0xFF8C6270,
                "M0 139Q55 128 112 160Q188 183 206 174V188H0Z",
            ),
            Detail(
                0xFFFFE79E,
                0xFFAE8192,
                "M0 145Q74 145 130 167V179H0ZM372 168Q386 152 400 154V175Z",
            ),
        ),
        foreground = listOf(
            Detail(0xFF9F4E4A, 0xFF815976, "M350 172L350 112H353V171ZM321 165H383L371 177H332Z"),
            Detail(0xFFFFFEF1, 0xFFF3E1DD, "M348 119L321 161H348ZM356 127L380 161H356Z"),
            Detail(0xFFFF6B56, 0xFFE18B83, "M352 111L368 115L352 120ZM348 132L343 141H348ZM356 127L380 161H356Z"),
            Detail(0xFFFFAA45, 0xFFC67463, "M0 251Q70 233 146 290H0ZM400 249Q314 262 291 290H400Z"),
            Detail(0xFFFFE592, 0xFF8C6472, "M0 244Q81 249 126 290H0ZM400 252Q312 274 300 290H400Z"),
            Detail(
                0xFF148B76,
                0xFF153B58,
                "M0 290V193Q18 208 18 238Q39 194 52 201Q51 228 28 249Q77 227 87 244Q75 259 51 263Q78 263 92 290Z " +
                    "M400 290V183Q380 204 386 240Q363 204 342 204Q348 238 374 254Q337 232 321 250Q350 258 365 273 " +
                    "Q338 264 325 290Z",
            ),
            Detail(
                0xFF42C491,
                0xFF247586,
                "M0 192Q22 224 16 256ZM27 253Q29 220 52 201Q37 241 27 253ZM42 257Q56 241 87 244Z " +
                    "M389 256Q356 223 342 204Q368 217 389 256ZM367 271L321 250Q355 251 367 271Z",
            ),
            Detail(
                0xFFFF7969,
                0xFFE2767A,
                "M29 252Q18 234 37 235Q44 236 42 251Q58 237 65 254Q66 265 48 264Q61 280 44 284Q34 287 32 271 " +
                    "Q14 288 10 272Q6 264 24 261Q4 256 10 246Q15 237 29 252Z " +
                    "M372 259Q365 241 376 240Q385 240 382 257Q393 247 399 255Q403 265 385 266Q398 278 385 282 " +
                    "Q373 285 373 272Q360 283 355 274Q350 267 365 264Q351 258 358 251Q364 244 372 259Z",
            ),
            Detail(
                0xFFFFD555,
                0xFFFFDD87,
                "M27 260a8 8 0 1 1 16 0a8 8 0 1 1 -16 0M370 264a6 6 0 1 1 12 0a6 6 0 1 1 -12 0",
            ),
        ),
    )
}
