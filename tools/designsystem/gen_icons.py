#!/usr/bin/env python3
"""Generates Wateri's drink/cup icon vector drawables (24dp, 1.8 stroke, round caps).

Run from the repo root:  python3 tools/designsystem/gen_icons.py
Output: core/designsystem/src/main/res/drawable/drink_<key>.xml. Licence: same as the repo (own work).
"""
import pathlib

OUT = pathlib.Path("core/designsystem/src/main/res/drawable")
STROKE = "1.8"


def rr(x, y, w, h, r):
    return (f"M{x + r},{y}H{x + w - r}A{r},{r} 0,0 1,{x + w},{y + r}V{y + h - r}"
            f"A{r},{r} 0,0 1,{x + w - r},{y + h}H{x + r}A{r},{r} 0,0 1,{x},{y + h - r}"
            f"V{y + r}A{r},{r} 0,0 1,{x + r},{y}Z")


def circ(cx, cy, r):
    return f"M{cx - r},{cy}A{r},{r} 0,1 0,{cx + r},{cy}A{r},{r} 0,1 0,{cx - r},{cy}Z"


def wave(x1, x2, y, n=3):
    """A gentle water surface: n crests between x1 and x2 — the motif shared by every vessel."""
    seg = (x2 - x1) / (2 * n)
    d = f"M{x1:.2f},{y}q{seg / 2:.2f},-1 {seg:.2f},0"
    for _ in range(2 * n - 1):
        d += f"t{seg:.2f},0"
    return d


MUG = rr(4, 7, 12, 14, 2.5)
MUG_HANDLE = "M16,10H17.5A2.5,2.5 0,0 1,20 12.5V13.5A2.5,2.5 0,0 1,17.5 16H16"
STEAM = ["M8,2.5c-0.9,0.9 0.9,1.6 0,2.5", "M12,2.5c-0.9,0.9 0.9,1.6 0,2.5"]
TAPER = "M6,7L7.6,20.2A1,1 0,0 0,8.6 21H15.4A1,1 0,0 0,16.4 20.2L18,7"
STRAIGHT = "M6.5,5V19A2,2 0,0 0,8.5 21H15.5A2,2 0,0 0,17.5 19V5"
DOME_CUP = ["M7,9.5L8.3,21H15.7L17,9.5", "M6,9.5H18", "M7.5,9.5A4.5,4 0,0 1,16.5 9.5"]

ICONS = {
    "small_water": ["M6.5,8L7.8,20.2A1,1 0,0 0,8.8 21H15.2A1,1 0,0 0,16.2 20.2L17.5,8", wave(7.1, 16.9, 13)],
    "large_cup": ["M5,3L7,20.1A1,1 0,0 0,8 21H16A1,1 0,0 0,17 20.1L19,3", wave(5.7, 18.3, 9)],
    "glass": [STRAIGHT, wave(6.5, 17.5, 10)],
    "bottle": [rr(10, 2, 4, 2.5, 0.6),
               "M10,4.5V6C10,7.2 7,8 7,10V19.5A1.5,1.5 0,0 0,8.5 21H15.5A1.5,1.5 0,0 0,17 19.5V10C17,8 14,7.2 14,6V4.5",
               wave(7, 17, 13.5)],
    "mug": [MUG, MUG_HANDLE, wave(4, 16, 11)],
    "coffee": [MUG, MUG_HANDLE] + STEAM,
    "espresso": ["M5,9H16V12A5.5,5.5 0,0 1,5 12Z", "M16,10H17A2,2 0,0 1,17 14H15.6", "M3,20.5H19",
                 "M10.5,3c-0.9,0.9 0.9,1.6 0,2.5"],
    "tea": ["M4,10H17V13A6.5,6.5 0,0 1,4 13Z", "M17,11.2H18A2.2,2.2 0,0 1,18 15.6H16.4", "M3,21.5H19",
            "M10.5,10L13,5.5", rr(12.5, 2.5, 3.2, 3, 0.6)],
    "green_tea": ["M5,19C5,10 11,5 19,5C19,13 14,19 5,19Z", "M5,19L13.5,10.5"],
    "juice": ["M6,8L7.5,21H16.5L18,8Z", "M14,8L16,2.5H18.5", wave(6.6, 17.4, 12.5)],
    "smoothie": DOME_CUP + ["M13,6.2L15,2"],
    "milk": ["M9,2.5H15V5C15,6 17,7 17,9V19.5A1.5,1.5 0,0 1,15.5 21H8.5A1.5,1.5 0,0 1,7 19.5V9C7,7 9,6 9,5Z",
             "M9,5H15", wave(7, 17, 12.5)],
    "carton": ["M7,9L9,4H15L17,9V21H7Z", "M7,9H17", "M9,4L11.5,9", "M10.5,4V2.5H13V4"],
    "soda": ["M10,2.5H14V5C14,7 16.5,7.5 16.5,10C16.5,12 15,12.5 15,14C15,15.5 16.5,16 16.5,18V19.5"
             "A1.5,1.5 0,0 1,15 21H9A1.5,1.5 0,0 1,7.5 19.5V18C7.5,16 9,15.5 9,14C9,12.5 7.5,12 7.5,10"
             "C7.5,7.5 10,7 10,5Z"],
    "can": [rr(7, 3.5, 10, 17.5, 1.8), "M7,6.8H17", "M7,17.7H17"],
    "beer": [rr(5, 8, 10, 13, 1.5),
             "M15,10.5H16.5A2.5,2.5 0,0 1,19 13V14.5A2.5,2.5 0,0 1,16.5 17H15",
             "M5,8C5,5 7,4.5 8.5,5.5C9.5,3.5 12.5,3.5 13,5.5C14.5,4.8 16,6 15,8", "M8.5,11.5V18", "M11.5,11.5V18"],
    "wine": ["M7.5,3H16.5L17,8A5,5 0,0 1,7 8Z", "M12,13V20", "M8.5,21H15.5", wave(7.2, 16.8, 7, 2)],
    "champagne": ["M9.5,2.5H14.5V9A2.5,3 0,0 1,9.5 9Z", "M12,12V20", "M9,21H15", circ(12, 6.5, 0.6),
                  circ(11.2, 9.2, 0.5)],
    "cocktail": ["M4,4H20L12,13Z", "M12,13V20.5", "M8,21H16", "M15.5,2L11.5,8"],
    "liquor": ["M5,7L6,20A1,1 0,0 0,7 21H17A1,1 0,0 0,18 20L19,7", "M5.6,13.5H18.4", rr(8.5, 9.5, 4, 4, 0.8)],
    "energy": ["M13,2.5L5.5,13.5H11.5L10.5,21.5L18.5,10H12.5Z"],
    "sports": ["M11,2.5H13V4.5", "M8.5,4.5H15.5L16,7H8Z",
               "M8,7V9C7,9.5 7,10.5 7,11.5V19.5A1.5,1.5 0,0 0,8.5 21H15.5A1.5,1.5 0,0 0,17 19.5V11.5"
               "C17,10.5 17,9.5 16,9V7", "M7,13.5H17", "M7,16.5H17"],
    "thermos": [rr(8, 3, 8, 3, 0.8), rr(7, 6, 10, 15, 2.5), "M7,10H17"],
    "shot": ["M7,6H17L15.5,20H8.5Z", "M7.6,11H16.4"],
    "pitcher": ["M7.5,3.5H15L14.5,7V19.5A1.5,1.5 0,0 1,13 21H7.5A1.5,1.5 0,0 1,6 19.5V8L4.8,4.5Z",
                "M14.5,8.5H16.5A2.5,2.5 0,0 1,19 11V14A2.5,2.5 0,0 1,16.5 16.5H14.5", wave(6, 14.5, 11, 2)],
    "water": ["M12,3C12,3 5.5,10 5.5,14.5A6.5,6.5 0,0 0,18.5 14.5C18.5,10 12,3 12,3Z", "M9,15A3,3 0,0 0,12 18"],
    "coconut": [circ(12, 13.5, 7.5), "M7.5,7.8C9.5,9.3 14.5,9.3 16.5,7.8", "M14,9L16.5,2.5"],
    "soup": ["M3.5,11A8.5,8.5 0,0 0,20.5 11Z", "M9,21H15", "M9,3.5c-0.9,0.9 0.9,1.6 0,2.5",
             "M13,3.5c-0.9,0.9 0.9,1.6 0,2.5"],
    "hot_chocolate": [MUG, MUG_HANDLE, rr(6.5, 3.5, 3, 3, 0.8), rr(10.5, 4, 3, 3, 0.8)],
    "sparkling": [STRAIGHT, wave(6.5, 17.5, 8), circ(10, 16.5, 0.8), circ(13.5, 13.5, 0.8), circ(11, 11.5, 0.6)],
    "lemonade": ["M6,8V19A2,2 0,0 0,8 21H16A2,2 0,0 0,18 19V8", "M14,8A3.5,3.5 0,0 1,21 8Z", wave(6, 18, 12.5)],
    "iced": [STRAIGHT, rr(8.2, 11, 4, 4, 0.8), rr(11.8, 14.5, 4, 4, 0.8), "M14,8.5L16,2.5"],
    "boba": DOME_CUP + ["M12.5,5.8L14.5,1.8", circ(10, 18.5, 0.9), circ(12.2, 18.5, 0.9), circ(14.2, 18.3, 0.9),
                        circ(11.1, 16.4, 0.9)],
    "protein_shake": [rr(8.5, 2.5, 7, 2.5, 0.6), "M7.5,5H16.5L15.5,21H8.5Z", "M8,9H16", "M15.1,12.5H13.3",
                      "M14.9,15H13.3", "M14.7,17.5H13.3"],
}

HEADER = ('<?xml version="1.0" encoding="utf-8"?>\n<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
          '    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">\n')


def main():
    for key, paths in ICONS.items():
        body = "".join(
            f'  <path android:pathData="{d}" android:strokeColor="#FF000000" android:strokeWidth="{STROKE}"\n'
            f'      android:strokeLineCap="round" android:strokeLineJoin="round" />\n' for d in paths)
        (OUT / f"drink_{key}.xml").write_text(HEADER + body + "</vector>\n")
    print(f"{len(ICONS)} icons")


if __name__ == "__main__":
    main()
