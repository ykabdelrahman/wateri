"""Open water. The original eight keys are kept for profile and backup compatibility."""
from .art import Art, INK, FOAM, GOLD, PEACH, SHINE, WHITE, oval, pair


def whale():
    a = Art("female0", "STANDARD",
            "M27 144C27 92 64 59 121 59C173 59 204 89 219 133Q234 157 260 128"
            "C262 189 209 222 132 222C67 222 27 196 27 144Z", "61D8F4", habitat="COVE", water=(62, 219))
    b, c, f = a.back, a.coat, a.front
    # Bow-shaped flukes, a little lower on the left.
    with b.sway(246, 134, 6):
        b.shape("37BADC", "M246 153Q234 141 228 113C202 102 199 73 208 72Q237 72 246 96"
                "C251 75 280 67 284 74C287 93 276 112 260 116L260 151Z")
        b.line("M270 84Q262 88 259 95", 6, SHINE)
    # The two jets have different weights, three free droplets complete the spout.
    b.line("M119 67C117 37 84 18 77 31Q71 40 86 41M119 64C122 24 148 13 151 24Q154 31 144 32", 12, INK)
    b.line("M119 67C117 37 84 18 77 31Q71 40 86 41M119 64C122 24 148 13 151 24Q154 31 144 32", 5, "27BEDD")
    b.dots("27BEDD", (108, 15, 6), (165, 41, 5), (63, 48, 4))
    c.fill("30B5E3", "M14 138Q71 211 172 181Q222 167 198 78L287 85L270 242L16 240Z")
    c.fill(FOAM, "M12 185C66 138 131 156 162 178Q198 203 249 171L224 235H16Z")
    c.line("M74 176Q67 193 81 212M101 174Q96 201 110 224M128 179Q129 206 142 222", 4, "F0DCC2")
    c.dots("7FE9FB", (184, 119, 5), (198, 130, 4), (184, 136, 3))
    f.line("M56 103Q66 86 89 80", 9, SHINE)
    f.dots(SHINE, (103, 77, 4))
    with f.sway(171, 169, -8):
        f.shape("38BDDE", "M180 164C194 159 211 173 207 191C204 207 170 201 162 178", 5)
        f.line("M191 176L196 182", 5, SHINE)
    f.eyes(71, 133, 10, axis=113)
    f.blush(56, 150, 13, axis=113)
    f.shape(INK, "M98 143Q113 148 128 143Q126 165 113 165Q100 165 98 143Z", 3)
    f.fill(PEACH, "M103 156Q113 150 123 156Q113 171 103 156Z")
    return a


def axolotl():
    a = Art("female1", "STANDARD", "M50 111C50 60 94 39 150 39C206 39 250 60 250 111"
            "Q250 151 219 163Q245 226 150 226Q55 226 81 163Q50 151 50 111Z", "FFB8C7", habitat="POND", water=(42, 223))
    b, c, f = a.back, a.coat, a.front
    with b.sway(150, 105, 3):
        b.shape("FA6687", pair("M76 80C52 27 19 27 27 50Q29 61 48 78C0 55 0 103 43 100"
                               "C2 120 31 152 67 117Z"))
        b.line(pair("M45 53L66 78M26 87L54 93M38 121L58 107"), 5, "FF9AAE")
    b.shape("FF97AF", pair("M95 175Q58 206 77 222Q91 232 115 208Z"))
    c.fill("FFDBD5", "M65 110C73 50 227 50 235 110Q235 149 194 155Q242 228 150 229"
           "Q58 228 106 155Q65 149 65 110Z")
    c.dots("FA7899", (134, 57, 5, 7), (151, 54, 4, 6), (166, 58, 3, 5))
    f.line("M83 76Q91 66 105 62", 7, SHINE)
    f.eyes(103, 103, 10, wink=True)
    f.blush(87, 120)
    f.line("M134 113Q141 125 150 115Q159 125 166 113", 5)
    f.shape("FF9BB4", pair("M79 152Q68 180 89 186Q108 187 106 162"), 5)
    f.line(pair("M87 185L88 179M96 185L96 179"), 3)
    with f.sway(207, 57, -12):
        f.star(207, 57, 16)
    return a


def turtle():
    a = Art("female2", "STANDARD",
            "M68 99Q73 42 148 41Q226 44 230 104Q265 130 252 176C232 243 61 252 44 174Q33 143 68 99Z",
            "97DFA3", habitat="COVE", water=(44, 227))
    b, c, f = a.back, a.coat, a.front
    with b.sway(64, 162, 7):
        b.shape("63BF91", "M64 149C-8 177 5 215 33 208Q59 198 84 173Z")
        b.line("M31 190L43 180", 5, "359479")
    with b.sway(234, 143, -7):
        b.shape("7FD596", "M230 130C245 67 294 68 284 103C272 135 251 155 233 157Z")
        b.line("M248 120L261 103", 5, "359479")
        b.line("M259 99L267 93", 7, SHINE)
    b.shape("42A684", "M50 139Q43 27 140 22C209 8 250 59 246 145Z")
    b.line("M88 62L115 28L149 51L187 26L205 55", 6, "207369")
    b.shape("52A987", pair("M82 184Q65 232 89 228Q114 226 119 209Z"))
    c.fill("FFF0B4", "M12 126C69 183 244 177 284 106L270 242H20Z")
    c.line("M74 174Q135 203 229 175M120 159L117 186L143 235M179 159L184 188L164 223", 4, "E7BF81")
    c.dots("5CC197", (123, 61, 6), (137, 55, 4), (135, 69, 3))
    f.line("M86 79Q92 68 106 63", 7, SHINE)
    f.eyes(110, 102, 11, axis=153)
    f.line("M139 119Q156 131 169 115")
    f.blush(94, 121, 12)
    f.dots("308C77", (150, 105, 2), (158, 105, 2))
    return a


def jelly():
    a = Art("female3", "STANDARD",
            "M37 133C40 60 89 23 150 23C211 23 260 60 263 133Q261 168 223 159"
            "Q201 185 171 162Q150 185 129 162Q99 185 77 159Q39 168 37 133Z", "BFAAFF", habitat="REEF", water=(26, 170))
    b, c, f = a.back, a.coat, a.front
    for d, color in [("M75 145C32 158 103 197 65 204M225 145C208 179 263 172 232 207", "9D80DD"),
                     ("M106 150C81 178 144 192 106 220M194 150C158 167 214 212 183 218", "F69BCC"),
                     ("M151 154C177 204 137 191 142 224", "8DCEFD")]:
        with b.sway(150, 149, 3 if color == "9D80DD" else -4):
            b.line(d, 22)
            b.line(d, 12, color)
    c.fill("EBC4FF", "M26 106C60 73 126 73 150 85Q230 60 278 105V185H26Z")
    c.fill("8165C5", "M34 132Q41 149 74 144Q97 163 125 149Q147 166 175 148Q200 162 222 145"
           "Q247 151 267 126V186H30Z")
    c.dots("9B78DC", (168, 48, 7), (188, 57, 5), (162, 63, 3))
    f.line("M81 71Q91 54 117 46", 10, SHINE)
    f.line(pair("M91 104Q102 120 114 104"), 7)
    f.blush(83, 124, 14)
    f.line("M141 117Q150 126 159 117", 4)
    f.star(222, 60, 16, "FFCE57")
    f.star(242, 80, 8, "FFF3AB", 3)
    return a


def puffer():
    a = Art("male0", "STANDARD", oval(151, 122, 102, 96), "FFCC51", habitat="REEF", water=(29, 215))
    b, c, f = a.back, a.coat, a.front
    # Spines are grouped in the back plane, with a smaller dotted pattern on the face.
    with b.sway(54, 126, 9):
        b.shape("F39A35", "M56 108Q10 75 14 109Q5 123 17 133Q14 166 58 139Z")
        b.line("M25 123L43 122M26 102L45 111M28 142L44 132", 4, "FFE296")
    b.shape("F59938", pair("M55 96Q19 55 74 61L96 71L110 54Q83 4 125 34L136 43Z"
                           "M51 131Q9 164 67 157L95 184L141 204Q116 254 103 201Q40 224 72 172Z"))
    b.shape(GOLD, "M131 42Q150 -22 169 42Z")
    c.fill("FFF3C6", "M37 124C114 185 148 115 272 144V240H33Z")
    c.fill("F59E3E", "M37 113L46 43L121 12L226 31Q143 20 37 113Z")
    c.dots("F08B38", (108, 80, 8), (124, 65, 5), (158, 53, 5), (174, 67, 7), (189, 53, 4), (149, 72, 3))
    f.line("M78 84Q87 65 108 56", 7, SHINE)
    f.eyes(137, 113, 12, axis=180)
    f.blush(121, 133, 12, axis=180)
    f.shape("FF8755", "M166 123Q157 114 169 111Q201 106 193 121L191 124Q198 140 176 138Q155 136 166 123Z", 4)
    f.line("M174 123L182 123", 3)
    with f.sway(91, 147, -10):
        f.shape("F8A037", "M94 139Q48 119 59 145Q56 172 91 154", 5)
        f.line("M69 143L79 146", 4, "FFF5A5")
    return a


def shark():
    a = Art("male1", "STANDARD", "M24 132Q22 113 47 93C86 26 181 28 218 108Q229 126 255 99"
            "Q250 202 153 217C83 229 30 195 24 132Z", "719DD5", habitat="COVE", water=(48, 217))
    b, c, f = a.back, a.coat, a.front
    b.shape("527BC3", "M98 54C103 30 167 -12 163 28Q157 50 181 72Z")
    with b.sway(243, 125, -7):
        b.shape("719DD5", "M240 148C233 116 223 50 241 59Q260 70 258 100Q291 82 287 105Q278 128 250 145Z")
        b.line("M241 72Q250 84 249 94", 5, SHINE)
    c.fill("446DA6", "M44 53Q161 89 235 148L244 18H33Z")
    c.fill(FOAM, "M17 128C87 169 163 111 217 163C246 204 139 248 79 232L16 185Z")
    c.line("M168 99Q163 104 164 115M180 103Q175 110 177 119M191 110Q187 117 189 123", 4, "364E8C")
    with f.sway(186, 156, 6):
        f.shape("658ECD", "M185 148C213 131 253 150 236 166Q196 191 178 166")
    f.line("M72 90Q93 72 118 72", 8, SHINE)
    f.eyes(55, 119, 9, axis=99)
    f.blush(46, 135, 10, axis=99)
    f.shape(INK, "M72 143Q96 147 128 138Q126 172 105 175Q82 177 72 143Z", 3)
    f.fill(WHITE, "M77 146Q100 150 123 142L118 154L109 146L103 157L95 148L88 157Z")
    f.fill("FA878D", "M91 166Q99 161 116 164Q108 180 91 166Z")
    return a


def octopus():
    a = Art("male2", "STANDARD", "M59 118C39 57 80 19 150 19C220 19 261 57 241 118Q232 190 150 191"
            "Q68 190 59 118Z", "FF8271", habitat="REEF", water=(22, 179))
    b, c, f = a.back, a.coat, a.front
    with b.sway(150, 137, 4):
        b.shape("E95C60", pair("M108 142Q75 199 43 178Q11 163 18 134C22 117 44 117 45 138Q49 158 83 128Z"))
        b.shape("EE6765", pair("M89 143C83 175 36 178 40 199C44 222 96 203 116 176Z"))
        b.dots("FFC6A5", (35, 157, 6), (50, 170, 5), (265, 157, 6), (250, 170, 5))
    c.fill("FFC1A5", "M64 123Q144 147 239 127L230 201H52Z")
    c.dots("F15D5C", (189, 62, 10), (170, 54, 6), (194, 81, 5))
    f.shape("FF9075", pair("M92 153C74 183 58 229 93 221Q117 218 127 185"))
    f.shape("FF8269", pair("M130 161Q107 221 128 229Q154 238 150 184"))
    f.line("M84 75Q91 56 115 46", 10, SHINE)
    f.eyes(102, 102, 10)
    f.blush(86, 116, color="FE5364")
    f.shape("FFAF82", oval(150, 119, 24, 21))
    f.dots(INK, (150, 119, 10, 9))
    f.line("M138 111L145 107", 4, SHINE)
    return a


def manta():
    a = Art("male3", "STANDARD",
            "M14 99Q4 65 31 80Q68 105 95 62C114 36 154 31 190 52Q236 84 270 51Q296 33 287 72"
            "Q260 164 189 171Q160 205 119 183Q33 185 14 99Z", "78CED3", habitat="COVE", water=(42, 189))
    b, c, f = a.back, a.coat, a.front
    with b.sway(146, 162, 4):
        b.line("M145 159C168 239 224 246 241 193", 13)
        b.line("M145 159C168 239 224 246 241 193", 5, "427DBC")
    c.fill("5394C1", "M1 53Q58 188 127 148Q255 141 288 41L297 190L56 194Z")
    c.fill("E6FFF6", "M48 183C72 102 103 85 165 86Q204 88 242 161L173 212L45 202Z")
    c.dots(WHITE, (254, 92, 6), (239, 113, 4), (235, 88, 3), (49, 119, 6), (65, 130, 4), (72, 107, 3))
    f.shape("62BCD1", "M93 63Q79 32 92 22Q101 18 117 46M180 48Q199 2 213 16Q220 22 202 61")
    f.line("M119 66Q134 55 151 57", 6, SHINE)
    f.eyes(114, 114, 9, axis=151)
    f.line("M139 125Q150 139 164 124", 5)
    f.blush(100, 129, 12)
    f.line("M123 155L129 153M124 164L130 162M178 151L184 152M179 159L185 160", 3, "5DA7AD")
    return a


CAST = {"STANDARD": [whale, axolotl, turtle, jelly, puffer, shark, octopus, manta]}
