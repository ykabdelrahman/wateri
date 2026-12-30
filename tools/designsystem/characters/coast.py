"""Tide pools, river banks and the deep."""
from .art import Art, FOAM, INK, WHITE, GOLD, PEACH, SHINE, oval, pair


def crab():
    a = Art("beach0", "BEACH", "M49 146C49 108 94 90 150 90C206 90 251 108 251 146"
            "Q251 209 150 209Q49 209 49 146Z", "FF785F", habitat="ISLAND", water=(93, 206))
    b, c, f = a.back, a.coat, a.front
    # Two waving claws and a low, wide body.
    with b.sway(150, 142, 3):
        b.line(pair("M85 146Q25 146 45 74"), 22)
        b.line(pair("M85 146Q25 146 45 74"), 12, "CC4345")
        b.shape("FA6B57", pair("M64 81C23 115 -11 55 22 18Q29 13 41 42Q44 17 61 17Q89 47 64 81Z"))
        b.line(pair("M22 41Q15 57 26 66"), 6, SHINE)
    for d in ("M77 158Q21 147 20 183", "M88 176Q38 185 46 214", "M123 194Q80 207 96 225"):
        b.line(pair(d), 17)
        b.line(pair(d), 8, "E65649")
    b.line(pair("M112 110L102 69"), 19)
    b.line(pair("M112 110L102 69"), 10, "FA634E")
    b.shape(FOAM, oval(101, 64, 26) + oval(199, 64, 26))
    b.eyes(108, 65, 13)
    c.fill("FFAE76", "M49 186Q144 134 251 176L214 221H62Z")
    c.dots("FF997C", (131, 108, 5), (149, 103, 4), (166, 109, 6))
    f.line("M72 132L87 120", 7, SHINE)
    f.line("M130 131Q142 151 167 127")
    f.blush(100, 148, 14, color="FF515B")
    return a


def coconut():
    a = Art("beach1", "BEACH", "M45 145C45 100 81 70 150 68C219 70 251 102 251 145"
            "C251 197 207 227 149 227C91 227 45 197 45 145Z", "A9D35B", habitat="ISLAND", water=(91, 224))
    b, c, f = a.back, a.coat, a.front
    c.fill("76B858", "M44 91Q62 203 140 192Q236 197 247 98L257 230H40Z")
    c.line("M83 166Q86 195 108 208M124 187L129 209M167 187L163 212M217 166Q217 190 192 205", 4, "518D52")
    f.shape(FOAM, oval(146, 79, 72, 24))
    f.dots("A15C36", (146, 79, 49, 13))
    with f.sway(155, 75, 5):
        f.line("M155 76L187 21L222 16", 18)
        f.line("M155 76L187 21L222 16", 9, WHITE)
        f.line("M162 58L165 65M171 45L174 52M192 21L196 22M207 18L210 19", 6, "FF7569")
    f.shape("368767", "M109 77Q84 22 25 27Q49 80 109 77Z")
    f.line("M54 43L98 71", 4, "A2D565")
    f.shape("FF8576", "M75 70C42 59 60 39 77 45C67 16 108 13 105 40C130 23 144 56 119 62"
            "C137 83 111 97 101 80C96 108 58 88 75 70Z", 4)
    f.dots(GOLD, (96, 61, 11))
    f.shape(INK, pair("M62 116Q93 106 133 118Q132 154 98 152Q65 155 62 116Z"))
    f.line("M128 122Q150 111 172 122M62 118L49 113M238 118L248 112", 7)
    f.line(pair("M85 139L103 117M97 143L116 119"), 5, "649EC9")
    f.shape(WHITE, "M124 163Q155 166 178 157Q155 190 124 163Z", 4)
    return a


def gull():
    a = Art("beach2", "BEACH", "M77 101Q81 39 137 33Q206 22 219 114Q228 154 268 168"
            "Q234 221 135 211C62 206 48 159 77 101Z", FOAM, habitat="ISLAND", water=(50, 210))
    b, c, f = a.back, a.coat, a.front
    b.shape(GOLD, "M96 196Q81 202 78 222Q79 234 112 220L132 199ZM169 200Q153 217 163 227"
            "Q177 231 199 218L202 203Z")
    c.fill("A8CEEB", "M122 207Q174 187 208 110Q219 141 270 146V224H109Z")
    c.fill("E2F4FA", "M44 138Q82 198 184 208L174 222H40Z")
    with f.sway(181, 143, 8):
        f.shape("6489BC", "M173 136Q199 119 251 164Q237 175 221 170Q205 187 183 174Q162 161 173 136Z")
        f.line("M204 151L221 163M195 157L207 168", 4, "B1D7EE")
    f.eyes(94, 87, 8, axis=127)
    f.blush(84, 101, 10, axis=127)
    f.shape(GOLD, "M100 100Q126 81 151 102Q131 123 100 100Z", 4)
    f.line("M107 102L144 102", 3, "B36535")
    f.shape("E84956", "M72 114Q140 138 220 108L222 124Q150 169 68 129Z")
    f.shape("FF6567", "M181 134Q237 114 251 136L237 146L248 156Q227 163 181 134Z")
    f.shape("F0F9FF", "M113 33C94 8 138 4 154 17C183 8 204 30 181 42L160 53L112 48Z")
    f.shape("3974C6", "M103 34Q145 24 184 41L179 57Q144 43 102 49Z", 4)
    f.dots(GOLD, (142, 40, 5))
    return a


def frog():
    a = Art("relaxed0", "RELAXED", "M34 133Q29 59 150 58Q271 59 266 133Q257 210 150 207Q43 210 34 133Z",
            "96DD83", habitat="POND", water=(61, 204))
    b, c, f = a.back, a.coat, a.front
    b.shape("45B890", "M156 204L235 178C326 192 271 224 159 227C-2 232 -30 174 106 180Z")
    b.line("M98 200L53 210M181 207L192 222M113 211L107 224", 4, "30846B")
    c.fill("EDFAC0", "M17 160Q146 100 274 159V232H20Z")
    c.dots("63B875", (144, 83, 5), (160, 79, 4), (164, 89, 3))
    for x in (88, 212):
        f.shape("95DC87", oval(x, 73, 40))
        f.dots(FOAM, (x, 73, 31))
    f.eyes(95, 75, 17)
    f.blush(62, 127, 13)
    f.line("M100 119C115 141 184 141 199 119", 5)
    f.dots(INK, (141, 109, 3), (158, 109, 3))
    f.shape("80D988", pair("M63 166Q33 185 59 199Q72 198 75 193Q88 203 98 190Q109 192 111 181L103 169"))
    f.line(pair("M75 193L77 186M97 190L95 183"), 4)
    with f.sway(209, 44, -9):
        f.shape("F484AD", "M209 47Q176 40 169 14Q183 11 194 21L209 6L224 22Q238 10 249 20Q242 43 209 47Z", 4)
        f.dots(GOLD, (209, 34, 12, 7))
    return a


def capybara():
    a = Art("relaxed1", "RELAXED", "M66 98C73 51 116 53 160 54C208 56 213 86 224 128"
            "C241 137 266 210 221 222Q143 237 64 219Q34 204 51 159C24 129 44 96 66 98Z", "E3A570",
            habitat="POND", water=(57, 226))
    b, c, f = a.back, a.coat, a.front
    b.shape("8E5C40", oval(90, 71, 16, 19))
    c.fill("F7C994", "M58 140Q101 175 119 153Q187 105 232 228H50Z")
    c.fill("995B49", "M33 86C137 68 132 177 40 167Z")
    f.shape("B76D4C", oval(195, 70, 18))
    f.line("M190 66Q198 63 200 72", 4)
    f.line("M59 112Q65 108 73 110M132 105L158 106", 7)
    f.line("M65 113L64 134L57 141M65 134L86 140", 4)
    f.dots("EF8D77", (151, 125, 17, 9))
    f.line("M193 150Q229 197 188 189L177 177M79 170Q84 213 106 179")
    f.line("M142 81L147 75M154 82L158 77M226 174L234 181", 4, "A06942")
    with f.sway(139, 56, 7):
        f.shape("FF9630", oval(139, 36, 31, 25))
        f.shape("6AB76B", "M140 19Q158 -3 176 15Q165 28 140 19Z", 4)
        f.line("M120 33L126 26", 6, SHINE)
    return a


def otter():
    a = Art("relaxed2", "RELAXED", "M59 90Q66 26 147 26Q234 24 241 97Q242 127 213 146"
            "Q264 227 153 227Q31 225 87 146Q54 126 59 90Z", "AC7957", habitat="POND", water=(29, 224))
    b, c, f = a.back, a.coat, a.front
    b.shape("734632", oval(72, 64, 22) + oval(229, 64, 22))
    with b.sway(90, 173, -6):
        b.shape("915539", "M99 166C21 157 -16 233 102 215Z")
    c.fill("FFE0B0", "M54 106Q110 67 150 97Q218 54 246 108L225 139Q150 194 75 137Z")
    c.dots("FFD597", (151, 213, 58, 50))
    f.eyes(104, 93, 10)
    f.shape(INK, "M133 101Q149 95 167 101Q161 118 150 117Q139 118 133 101Z", 2)
    f.line("M150 115L150 123Q138 136 128 124M150 123Q161 135 172 124", 4)
    f.blush(87, 116)
    f.line(pair("M100 119L48 108M101 128L50 136"), 3)
    with f.sway(150, 192, 6):
        f.shape("F9B3BC", "M135 205Q93 166 115 165Q111 147 130 149Q139 130 150 148Q168 131 174 150"
                "Q193 147 188 166Q209 177 162 205Z", 4)
        f.line("M132 162L144 190M150 158L150 191M170 161L156 190", 4, "C76785")
    f.shape("86503E", pair("M88 150Q155 152 127 184Q112 201 78 180"))
    f.line("M95 62Q105 54 119 52", 7, "D8A680")
    return a


def lantern():
    a = Art("business0", "BUSINESS", "M38 145C31 69 171 27 213 113Q250 176 194 213"
            "C153 246 28 230 38 145Z", "7E96D4", habitat="REEF", water=(68, 226))
    b, c, f = a.back, a.coat, a.front
    with b.sway(200, 148, -6):
        b.shape("5A6BC0", "M184 140C221 126 281 56 281 113L264 138Q306 215 216 171L193 180Z")
        b.line("M234 141L258 121M238 150L263 156", 5, "A6D2FF")
    with b.sway(141, 73, 4):
        b.line("M141 80C143 2 64 -7 52 51", 12)
        b.line("M141 80C143 2 64 -7 52 51", 4, "78DFE1")
        b.dots("65FFCA54", (51, 52, 38))
        b.shape("FFCF5A", oval(51, 52, 25))
        b.dots("FFFAB0", (48, 50, 16))
        b.dots(WHITE, (42, 45, 6))
    c.fill("9DDAEE", "M29 164Q112 121 230 186L202 248H31Z")
    c.dots("AFF6F0", (170, 108, 6), (189, 122, 6), (196, 140, 4), (174, 130, 3))
    f.eyes(74, 130, 14, axis=112)
    f.line("M64 109Q73 99 83 103", 5)
    f.blush(64, 151, 10, axis=112)
    f.shape(INK, "M86 162Q107 141 135 158Q153 189 120 195Q79 199 86 162Z", 4)
    f.fill(WHITE, "M88 164L97 157L98 171ZM119 155L132 159L123 169ZM106 191L120 190L112 178Z")
    f.shape("A59AEC", "M186 151Q250 145 225 174Q228 202 184 177")
    f.line("M195 165L214 171", 4, "F2DAFF")
    return a


def squid():
    a = Art("business1", "BUSINESS", "M64 120C84 57 134 7 156 11Q203 21 232 114Q244 181 146 182"
            "Q49 175 64 120Z", "FAB5B2", habitat="REEF", water=(14, 179))
    b, c, f = a.back, a.coat, a.front
    b.shape("EF7484", "M148 24Q84 23 52 77Q35 114 99 101L189 92Q254 120 245 88Q216 30 148 24Z")
    b.line("M70 75Q80 56 103 49M211 58L226 79", 7, SHINE)
    with b.sway(150, 156, 4):
        b.line("M79 155C8 173 24 217 42 201M194 153Q229 192 267 142", 22)
        b.line("M79 155C8 173 24 217 42 201M194 153Q229 192 267 142", 12, "ED7988")
    for x, y in [(89, 201), (123, 223), (155, 211), (190, 219)]:
        d = f"M{x} 151Q{x-24} 184 {x+6} {y}"
        with b.sway(x, 151, 7 if x < 150 else -7):
            b.line(d, 25)
            b.line(d, 15, "F69EAA")
    c.fill("FFE5D2", "M45 145Q117 105 252 157L240 195H56Z")
    f.dots("DE5E75", (136, 68, 5), (152, 59, 7), (171, 69, 4))
    f.line("M98 92L113 73", 8, SHINE)
    f.line("M94 106L120 115L97 124M200 106L174 115L197 124", 6)
    f.shape(INK, "M135 120Q148 124 161 120Q158 147 149 144Q138 145 135 120Z", 3)
    f.dots(PEACH, (148, 137, 7, 5))
    f.blush(92, 136, 12)
    return a


def nautilus():
    a = Art("business2", "BUSINESS", "M22 136C11 68 63 16 128 16C249 16 263 221 139 222Q35 228 22 136Z",
            "FFCC85", habitat="REEF", water=(19, 220))
    b, c, f = a.back, a.coat, a.front
    b.shape("FA8966", "M139 145Q211 62 242 89Q269 106 254 149Q295 165 270 179Q252 210 196 210L111 198Z")
    c.fill("EF7853", "M48 13L116 120L9 67ZM120 6L135 103L168 5ZM201 29L151 118L238 87Z"
           "M7 104L96 139L8 157ZM44 230L108 162L96 243Z")
    c.fill("FFF1CF", "M57 146C57 60 165 40 179 119C195 216 34 243 57 146Z")
    f.line("M203 192C225 117 172 55 109 73C33 89 43 189 113 187C170 186 178 111 134 108"
           "C100 104 85 145 111 148Q128 150 128 134", 6, "903E43")
    f.line("M66 60Q78 42 104 40", 10, SHINE)
    with f.sway(184, 180, -3):
        f.shape("FF9E72", "M158 192Q164 117 202 107Q261 99 261 164Q298 175 276 194Q291 226 242 210"
                "Q207 235 180 214Q140 230 158 192Z")
        f.line("M269 192L251 188M242 210L232 199M180 214L185 203", 4)
        f.eyes(200, 147, 9, axis=220)
        f.line("M212 166Q220 173 228 165", 4)
        f.blush(186, 164, 8, axis=220)
        f.line("M181 145Q184 135 191 131", 4, SHINE)
    return a


CAST = {
    "BEACH": [crab, coconut, gull],
    "RELAXED": [frog, capybara, otter],
    "BUSINESS": [lantern, squid, nautilus],
}
