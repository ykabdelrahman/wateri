"""Visitors to the lagoon, from a snorkelling kitten to a moon explorer."""
from .art import Art, PEACH, INK, FOAM, WHITE, SHINE, GOLD, oval, pair


def kitten():
    a = Art("animal0", "ANIMALS", "M64 81Q44 1 76 16L124 46Q150 40 176 46L224 16Q256 1 236 81"
            "Q264 138 214 159Q250 224 150 225Q49 224 86 159Q36 138 64 81Z", "FFB660", habitat="ISLAND", water=(17, 222))
    b, c, f = a.back, a.coat, a.front
    with b.sway(209, 196, -8):
        b.line("M195 196C264 219 275 172 262 151", 28)
        b.line("M195 196C264 219 275 172 262 151", 17, "F89651")
    c.fill(FOAM, "M70 159Q61 132 124 113Q154 85 175 114Q232 124 236 144L238 227L96 240Z")
    c.fill("CE6B3E", "M121 32Q141 87 141 31L150 34Q171 90 172 35Z")
    f.fill(PEACH, pair("M75 68L73 31L102 53Z"))
    f.shape("44D1C1", "M231 92Q267 94 261 65L260 31L274 31L275 66Q279 107 233 111Z")
    f.shape("FF7056", "M256 31V18H278V31Z", 4)
    f.shape("7ADCEE", "M67 94Q66 62 99 65L202 65Q236 65 233 97Q226 132 174 117Q151 98 126 117Q70 131 67 94Z")
    f.eyes(108, 93, 10)
    f.line("M81 90L92 78M93 91L100 83M166 92L182 75", 5, SHINE)
    f.line(pair("M90 121L44 111M93 133L49 138"), 4)
    f.fill(INK, "M141 122Q150 118 159 122L150 131Z")
    f.line("M136 134Q143 141 150 131Q157 141 164 134", 4)
    f.shape("FFB660", pair("M89 154C70 171 107 192 117 177Q124 167 116 161"))
    return a


def corgi():
    a = Art("animal1", "ANIMALS", "M48 133Q49 114 64 85C49 45 53 5 79 17Q102 25 116 56"
            "Q150 46 184 56Q206 9 229 17Q255 19 237 85Q252 102 252 133Q258 202 150 206Q42 202 48 133Z", "F0A250",
            habitat="ISLAND", water=(19, 188))
    b, c, f = a.back, a.coat, a.front
    c.fill(FOAM, "M34 138Q73 147 114 124Q140 113 134 45H166Q157 120 194 127Q226 142 267 135L259 208H40Z")
    c.dots(FOAM, (99, 92, 11, 5), (199, 92, 11, 5))
    f.fill("FF9682", pair("M77 79Q46 3 106 60Z"))
    f.eyes(101, 115, 10)
    f.blush(82, 133)
    with f.sway(150, 152, 11):
        f.shape("F67A88", "M135 152Q135 184 150 182Q166 182 165 152Z", 4)
        f.line("M150 156V168", 3, "DC4960")
    f.line("M114 145Q132 167 150 143Q168 167 186 145M150 145V136", 5)
    f.shape(INK, "M134 133Q133 122 150 122Q167 122 166 133Q150 154 134 133Z", 2)
    f.line("M144 128L149 128", 4, SHINE)
    f.shape(FOAM, "M59 166Q150 216 241 166Q286 227 150 228Q14 226 59 166Z")
    f.fill("F34E50", pair("M58 174Q44 188 62 204L88 180ZM113 191L105 222L129 225L136 194Z"))
    f.shape(FOAM, pair("M78 164Q69 199 94 196Q118 195 114 173"))
    f.line(pair("M90 193L90 186M99 194L99 186"), 3)
    return a


def penguin():
    a = Art("animal2", "ANIMALS", "M150 11C228 11 225 106 240 151C255 201 215 218 150 218"
            "C85 218 45 201 60 151C75 106 72 11 150 11Z", "385578", habitat="POLAR", water=(14, 215))
    b, c, f = a.back, a.coat, a.front
    b.shape("F4AB4B", oval(100, 216, 35, 14) + oval(200, 216, 35, 14))
    with b.sway(76, 109, 8):
        b.shape("395A82", "M81 93Q40 93 26 54Q13 37 15 65Q9 127 64 142Z")
    b.shape("395A82", "M223 107C282 143 274 208 235 170Z")
    c.fill("FFFEF7", "M87 87C82 41 135 31 150 68C165 31 218 41 213 87Q214 143 235 183"
           "Q234 218 150 219Q66 218 65 183Q86 143 87 87Z")
    f.eyes(117, 85, 8, wink=True)
    f.blush(106, 100, 10)
    f.shape(GOLD, "M134 95Q150 79 166 95Q154 115 134 95Z", 4)
    f.shape("FC7369", "M71 110Q150 144 229 110L235 137Q149 181 65 137Z")
    f.shape("EB564E", "M108 141Q148 169 111 202L78 193Q110 169 90 135Z")
    f.line("M98 157L120 163M90 183L112 191M175 129L182 147M202 122L213 139", 6, FOAM)
    f.line("M118 32Q129 24 147 25", 6, "7094B6")
    return a


def bear():
    a = Art("animal3", "ANIMALS", "M59 107Q57 29 150 29Q243 29 241 107Q245 144 215 161"
            "Q229 229 150 225Q71 229 85 161Q55 144 59 107Z", "F2F6FF", habitat="POLAR", water=(32, 219))
    b, c, f = a.back, a.coat, a.front
    b.shape(WHITE, oval(84, 54, 31) + oval(216, 54, 31))
    b.dots("F7AAAD", (84, 54, 18), (216, 54, 18))
    c.fill("CDE5F4", "M57 133Q150 170 242 133L241 234H60Z")
    f.shape("FF947B", "M66 90Q59 34 136 25L145 31Q132 40 127 51Q81 63 84 96Z", 4)
    f.shape("FE6761", oval(62, 108, 28, 34))
    f.dots("FFAF91", (57, 101, 17, 20))
    f.eyes(119, 96, 9, axis=160)
    f.blush(108, 115, 11, axis=160)
    f.dots("F4DEC6", (160, 122, 35, 24))
    f.dots(INK, (160, 111, 15, 10))
    f.line("M160 117V125Q151 137 143 127M160 125Q172 137 178 127", 4)
    f.shape(FOAM, "M89 157Q45 164 71 193Q94 206 115 182M208 166C254 129 262 177 227 196L205 196")
    with f.sway(203, 198, 3):
        f.shape(GOLD, "M186 172Q127 178 124 204Q123 231 154 230L193 225L213 181Z")
        f.shape("F29140", oval(205, 201, 24, 29))
        f.line("M133 201L171 194", 6, SHINE)
    return a


def diver():
    a = Art("robot0", "OTHER", "M55 99Q55 31 150 31Q245 31 245 99V173Q245 217 150 217Q55 217 55 173Z", "FCC24D",
            habitat="REEF", water=(34, 214))
    b, c, f = a.back, a.coat, a.front
    b.shape("27748C", "M114 60V20Q150 10 186 20V60ZM36 70H73V139H36ZM264 70H227V139H264Z")
    b.shape("F79634", pair("M49 72Q27 70 27 101Q27 135 49 129Z"))
    b.shape(INK, oval(96, 212, 31, 16)+oval(204, 212, 31, 16))
    b.line("M78 163Q29 167 26 130", 20)
    b.line("M78 163Q29 167 26 130", 10, "78B6C4")
    with b.sway(233, 162, -14):
        b.line("M228 158Q281 175 265 198", 20)
        b.line("M228 158Q281 175 265 198", 10, "78B6C4")
    c.fill("ED8046", "M41 137Q150 177 256 137L250 242H44Z")
    f.shape(INK, "M73 102Q73 56 150 56Q227 56 227 102Q227 148 150 148Q73 148 73 102Z")
    f.line("M94 85Q106 73 123 73", 6, "3D7A98")
    f.eyes(115, 105, 10, color="65EFF5")
    f.line("M138 113Q149 125 162 113", 5, "81FFDB")
    f.dots(INK, (78, 161, 5), (222, 161, 5))
    f.shape("DCA95C", oval(150, 183, 23))
    f.shape("74F0DD", oval(150, 183, 14), 4)
    f.dots(WHITE, (147, 179, 5))
    f.line("M127 25H172M33 101V95", 4, SHINE)
    return a


def comet():
    a = Art("alien0", "OTHER", "M64 107C53 56 100 39 150 39C200 39 247 56 236 107L222 181"
            "Q164 238 78 181Z", "87EACA", habitat="ORBIT", water=(42, 156))
    b, c, f = a.back, a.coat, a.front
    b.dots("80FFFFFF", (150, 124, 106))
    b.line(oval(150, 124, 106), 5)
    b.line("M120 60L105 25M180 60L195 25", 7)
    with b.sway(105, 19, 15):
        b.star(105, 19, 14)
    with b.sway(195, 19, -15):
        b.star(195, 19, 14)
    c.fill("54BFAF", "M50 97Q130 173 241 110L238 226H58Z")
    f.eyes(105, 98, 20)
    f.blush(85, 123, 10)
    f.line("M141 115Q147 124 160 115", 4)
    f.line("M103 70Q118 58 141 58", 6, SHINE)
    f.shape("826BC9", "M18 158Q149 188 282 158Q239 227 150 227Q62 227 18 158Z")
    f.shape("C4ADFC", "M55 128Q-44 151 64 181Q150 200 236 181Q344 151 245 128Q264 161 150 158Q35 158 55 128Z")
    f.dots("FFDB74", (150, 205, 9), (97, 198, 7), (203, 198, 7))
    f.line("M50 157Q64 165 89 166", 6, SHINE)
    return a


def bottle():
    a = Art("bottle0", "OTHER", "M111 39L189 39L189 68C261 95 242 181 225 210Q217 229 150 229"
            "Q83 229 75 210C58 181 39 95 111 68Z", "AAF0F4", habitat="ORBIT", water=(60, 226))
    b, c, f = a.back, a.coat, a.front
    b.shape("BB794D", "M103 18Q150 5 197 18L190 55H110Z")
    b.line("M118 20L120 25M135 18L135 23M180 22L182 27", 4, "7A4536")
    c.fill("72D6E5", "M51 121Q100 234 198 194Q222 184 233 108L257 239H53Z")
    c.dots(WHITE, (146, 188, 7), (130, 175, 4), (183, 95, 6))
    f.shape("75CBD7", "M105 33H195Q215 45 195 57H105Q85 45 105 33Z")
    f.line("M108 42H136M86 127Q91 110 106 99", 7, SHINE)
    f.line("M115 68Q140 93 189 72", 5, "BB7149")
    with f.sway(188, 75, 12):
        f.star(199, 88, 21, "FFD255")
    with f.sway(109, 189, -20):
        f.star(109, 189, 17, "FFC14D")
    f.eyes(109, 138, 10, wink=True)
    f.line("M134 146Q150 163 166 146", 5)
    f.blush(94, 154, 11)
    f.dots(SHINE, (204, 181, 7), (195, 197, 4))
    return a


CAST = {
    "ANIMALS": [kitten, corgi, penguin, bear],
    "OTHER": [diver, comet, bottle],
}
