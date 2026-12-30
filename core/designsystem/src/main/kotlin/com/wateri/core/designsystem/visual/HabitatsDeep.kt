package com.wateri.core.designsystem.visual

/** A sheltered reef seen from below the surface. The open centre leaves room for the swimmer. */
internal val reef by lazy {
    Scenery(
        day = WaterPalette(0xFF5AC9E1, 0xFF49B9DC, 0xFF2D89C0, 0xFF345599),
        night = WaterPalette(0xFF204873, 0xFF1D426B, 0xFF152F5E, 0xFF151A40),
        shore = listOf(
            Detail(
                0x99F7FFFF,
                0x332CB3E8,
                "M0 16Q74 -2 147 16T279 18Q352 -4 400 13V26Q314 19 240 40Q180 47 115 29Q42 11 0 25Z",
            ),
            Detail(
                0x53FAFFFF,
                0x195ECFFA,
                "M50 11L86 16L31 169H0V125ZM97 20L115 24L73 162H44ZM201 41L261 32L205 172L132 164Z " +
                    "M297 25L312 20L274 167H253ZM330 14L363 10L341 167H281Z",
            ),
            Detail(
                0xFF328EB7,
                0xFF163561,
                "M0 86Q32 83 36 117Q60 103 65 145Q100 137 152 174L0 183ZM400 112Q340 91 333 138Q290 121 289 174H400Z",
            ),
            Detail(
                0xFF256B9E,
                0xFF133053,
                "M0 120Q31 110 40 154Q68 141 87 178H0ZM400 92Q370 100 375 141Q359 117 350 153Q327 145 315 178H400Z",
            ),
            Detail(
                0xBF2988AB,
                0xBD52ACCD,
                "M42 64Q59 50 73 63Q58 76 42 67L34 73V56ZM17 80Q27 71 39 80Q28 89 17 83L10 87V74Z " +
                    "M57 92Q70 79 81 92Q70 102 57 95L50 99V86Z " +
                    "M349 88Q327 70 304 88Q331 104 349 91L361 98V78ZM379 63Q361 49 348 64Q364 75 379 66L386 72V56Z",
            ),
            Detail(
                0xFFE5FFFF,
                0xFF9AE1F6,
                "M43 32a7 7 0 1 1 14 0a7 7 0 1 1 -14 0M29 43a4 4 0 1 1 8 0a4 4 0 1 1 -8 0 " +
                    "M319 42a7 7 0 1 1 14 0a7 7 0 1 1 -14 0M335 32a4 4 0 1 1 8 0a4 4 0 1 1 -8 0",
            ),
            Detail(
                0xFFB3EAF3,
                0xFF326697,
                "M48 34a4 4 0 1 1 8 0a4 4 0 1 1 -8 0M324 44a4 4 0 1 1 8 0a4 4 0 1 1 -8 0",
            ),
        ),
        foreground = listOf(
            Detail(
                0xFF31497F,
                0xFF0C1E3C,
                "M0 168Q12 160 25 200Q56 193 61 227Q99 231 132 290H0ZM400 133Q377 131 373 172Q343 173 356 211 " +
                    "Q315 203 301 268Q268 260 233 290H400Z",
            ),
            Detail(
                0xFF26C3C7,
                0xFF2EA6AB,
                "M22 273C8 230 58 234 15 189Q56 202 35 246Q66 193 57 158Q99 167 60 222Q106 189 82 173 " +
                    "C128 188 88 233 54 250L51 290ZM374 276Q358 250 370 224Q383 199 370 183Q399 172 388 211 " +
                    "Q381 235 388 253Q384 205 400 207V290Z",
            ),
            Detail(
                0xFF8079E8,
                0xFF5463BC,
                "M0 213Q16 212 24 257Q37 234 56 247Q86 228 85 256Q102 234 118 256L130 290H0Z " +
                    "M400 244Q392 217 372 239Q359 225 336 245Q307 205 284 253Q263 246 238 290H400Z",
            ),
            Detail(
                0xFFFF8D89,
                0xFFEF859B,
                "M329 290Q350 259 326 241Q304 227 315 216Q319 209 335 227Q321 188 334 187Q345 184 346 229 " +
                    "Q356 200 363 209Q373 217 350 245Q343 263 365 251Q382 238 385 250Q387 257 360 270L352 290Z " +
                    "M12 290Q20 265 4 251Q-3 244 2 235Q11 231 23 250Q23 225 33 224Q47 224 36 255Q65 238 65 251 " +
                    "Q65 260 41 269L33 290Z",
            ),
            Detail(
                0xFFFFC14F,
                0xFFFBB963,
                "M58 256Q61 248 76 254Q77 231 86 236L91 252Q113 243 109 256L96 266Q107 288 95 285L80 275 " +
                    "Q60 293 64 277L70 267Q56 263 58 256Z",
            ),
            Detail(
                0xFFFFF2BF,
                0xFFFFE9B2,
                "M76 261a4 4 0 1 1 8 0a4 4 0 1 1 -8 0M89 260a2 2 0 1 1 4 0a2 2 0 1 1 -4 0 " +
                    "M83 269a2 2 0 1 1 4 0a2 2 0 1 1 -4 0M311 250a4 4 0 1 1 8 0a4 4 0 1 1 -8 0",
            ),
        ),
    )
}

/** A midnight aurora, snow caps and the break in a shelf of floating ice. */
internal val polar by lazy {
    Scenery(
        day = WaterPalette(0xFFF5F2FF, 0xFF92E2F3, 0xFF57B3E4, 0xFF4684C9),
        night = WaterPalette(0xFF327B94, 0xFF509FB0, 0xFF305C95, 0xFF152D5B),
        shore = listOf(
            Detail(
                0x00FFFFFF,
                0x804AE2CC,
                "M0 55Q14 25 50 42Q112 84 155 21Q197 -24 263 44Q186 12 172 60Q118 127 46 78Q23 58 0 92Z",
            ),
            Detail(
                0x00FFFFFF,
                0x6056F8B7,
                "M0 72Q17 44 48 62Q112 107 167 45Q190 12 237 34Q192 21 174 67Q112 133 48 82Q21 63 0 96Z",
            ),
            Detail(
                0xFFA1CDEE,
                0xFF465D96,
                "M0 116L36 73L82 131L120 90L163 144H309L351 107L372 117L400 101V188H0Z",
            ),
            Detail(
                0xFF8BBBDD,
                0xFF2C497C,
                "M0 104L43 123L78 80L132 158L220 174L302 128L348 82L400 139V189H0Z",
            ),
            Detail(
                0xFFFFFFFF,
                0xFFD7F4FF,
                "M16 97L36 73L55 97L38 92L33 98L30 91ZM40 126L78 80L107 122L82 110L61 123L59 115Z " +
                    "M307 123L348 82L382 119L354 111L342 116L329 108Z",
            ),
            Detail(
                0xFF5898CD,
                0xFF243863,
                "M0 116L47 128L62 156L147 182H0ZM400 102L352 141L316 151L294 177H400Z",
            ),
            Detail(
                0xFFE3FBFF,
                0xFF9AE6F8,
                "M0 113L48 128L20 126L0 137ZM400 102L349 143L317 152L365 149L385 121L400 119Z " +
                    "M0 150L32 142L70 152L105 155L122 166H0ZM311 167L355 152L395 151L400 159V170Z",
            ),
            Detail(
                0xFFFFFFFF,
                0xFFFFFFFF,
                "M6 75a3 3 0 1 1 6 0a3 3 0 1 1 -6 0M65 54a4 4 0 1 1 8 0a4 4 0 1 1 -8 0 " +
                    "M95 72a2 2 0 1 1 4 0a2 2 0 1 1 -4 0M289 87a4 4 0 1 1 8 0a4 4 0 1 1 -8 0 " +
                    "M368 45a3 3 0 1 1 6 0a3 3 0 1 1 -6 0M385 75a4 4 0 1 1 8 0a4 4 0 1 1 -8 0",
            ),
        ),
        foreground = listOf(
            Detail(
                0xFF57A4D3,
                0xFF206592,
                "M0 190L58 188L79 203L57 225L0 214ZM322 194L382 182L400 200L343 208Z",
            ),
            Detail(
                0xFFEBFFFF,
                0xFF8FCFEE,
                "M0 184L44 182L79 203L42 210L0 198ZM322 194L353 179L389 182L400 190L361 196Z",
            ),
            Detail(
                0xFFB7EFF9,
                0xFF529DC8,
                "M0 241L51 239L132 265L170 290H0ZM400 217L352 202L327 238L282 256L234 290H400Z",
            ),
            Detail(
                0xFFF6FFFF,
                0xFFDBF7FF,
                "M0 228L75 224L132 265L49 272L0 260ZM274 267L302 240L350 212L385 230L400 211V251L338 270Z",
            ),
            Detail(
                0xFF78BFEB,
                0xFF357DB4,
                "M132 265L113 290H68L49 272ZM350 212L325 241L302 240ZM400 251V290H372L339 270Z",
            ),
            Detail(
                0xFFC8E8F4,
                0xFF7EB8DB,
                "M35 230L73 245L55 246L89 265L71 261L45 245L68 244ZM337 269L347 253L379 246L357 255L350 265Z",
            ),
        ),
    )
}
