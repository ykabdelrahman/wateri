#!/usr/bin/env python3
"""Generates Wateri's two Lottie animations (own work, same licence as the repo).

Run from the repo root:  python3 tools/designsystem/gen_lottie.py
Output: core/designsystem/src/main/res/raw/lottie_confetti.json and lottie_shine.json.
"""
import json
import math
import pathlib
import random

OUT = pathlib.Path("core/designsystem/src/main/res/raw")
FR, FRAMES, SIZE = 60, 120, 400
COLORS = ["#3498DB", "#5BB8F5", "#2ECC71", "#FFC94D", "#FF7A9A", "#9C86FF"]
LINEAR_IN, LINEAR_OUT = {"x": [1], "y": [1]}, {"x": [0], "y": [0]}


def rgba(hex_color, a=1):
    h = hex_color.lstrip("#")
    return [int(h[i:i + 2], 16) / 255 for i in (0, 2, 4)] + [a]


def static(v):
    return {"a": 0, "k": v}


def animated(samples):
    """samples: list of (frame, value list). Linear interpolation between samples."""
    keys = [{"t": t, "s": v, "i": LINEAR_IN, "o": LINEAR_OUT} for t, v in samples[:-1]]
    keys.append({"t": samples[-1][0], "s": samples[-1][1]})
    return {"a": 1, "k": keys}


def transform(**kw):
    return {"o": kw.get("o", static(100)), "r": kw.get("r", static(0)), "p": kw.get("p", static([0, 0, 0])),
            "a": static([0, 0, 0]), "s": kw.get("s", static([100, 100, 100]))}


def group(items):
    tr = {"ty": "tr", "p": static([0, 0]), "a": static([0, 0]), "s": static([100, 100]), "r": static(0),
          "o": static(100)}
    return {"ty": "gr", "it": items + [tr]}


def fill(color, a=1):
    return {"ty": "fl", "c": static(rgba(color, a)), "o": static(100), "r": 1}


def layer(index, name, shapes, ks, op=FRAMES):
    return {"ddd": 0, "ind": index, "ty": 4, "nm": name, "sr": 1, "ks": ks, "ao": 0, "shapes": shapes,
            "ip": 0, "op": op, "st": 0, "bm": 0}


def comp(name, layers):
    return {"v": "5.7.4", "fr": FR, "ip": 0, "op": FRAMES, "w": SIZE, "h": SIZE, "nm": name, "ddd": 0,
            "assets": [], "layers": layers}


def confetti():
    rnd = random.Random(7)
    layers = []
    for i in range(60):
        angle = rnd.uniform(-0.75, 0.75)
        speed = rnd.uniform(0.9, 1.7)
        vx, vy = math.sin(angle) * speed * 0.55, -math.cos(angle) * speed * 1.25
        x0, spin, color = 0.5 + rnd.uniform(-0.15, 0.15), rnd.uniform(-720, 720), rnd.choice(COLORS)
        pos = []
        for f in range(0, FRAMES + 1, 12):
            t = f / FRAMES
            pos.append((f, [round(SIZE * (x0 + vx * t), 1), round(SIZE * (0.72 + vy * t + 1.6 * t * t), 1), 0]))
        rot = [(0, [0]), (FRAMES, [round(spin)])]
        opa = [(0, [100]), (int(FRAMES * 0.75), [100]), (FRAMES, [0])]
        if rnd.random() < 0.3:
            shape = {"ty": "el", "d": 1, "s": static([9, 9]), "p": static([0, 0])}
        else:
            shape = {"ty": "rc", "d": 1, "s": static([8, 13]), "p": static([0, 0]), "r": static(1.5)}
        ks = transform(p=animated(pos), r=animated(rot), o=animated(opa))
        layers.append(layer(i + 1, f"piece{i}", [group([shape, fill(color)])], ks))
    return comp("wateri_confetti", layers)


def shine():
    c = SIZE / 2
    rays = []
    for i in range(12):
        a = math.radians(i * 30)
        w = math.radians(5)
        r0, r1 = 70, 190
        pts = [[r0 * math.cos(a - w), r0 * math.sin(a - w)], [r1 * math.cos(a), r1 * math.sin(a)],
               [r0 * math.cos(a + w), r0 * math.sin(a + w)]]
        path = {"ty": "sh", "ks": static({"c": True, "v": pts, "i": [[0, 0]] * 3, "o": [[0, 0]] * 3})}
        rays.append(group([path, fill("#FFC94D", 1)]))
    spin = transform(p=static([c, c, 0]), r=animated([(0, [0]), (FRAMES, [30])]),
                     o=animated([(0, [55]), (FRAMES // 2, [90]), (FRAMES, [55])]))
    glow_shape = group([{"ty": "el", "d": 1, "s": static([150, 150]), "p": static([0, 0])}, fill("#FFE7A3", 0.6)])
    glow = transform(p=static([c, c, 0]),
                     s=animated([(0, [92, 92, 100]), (FRAMES // 2, [108, 108, 100]), (FRAMES, [92, 92, 100])]))
    return comp("wateri_shine", [layer(1, "glow", [glow_shape], glow), layer(2, "rays", rays, spin)])


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for name, data in (("lottie_confetti", confetti()), ("lottie_shine", shine())):
        (OUT / f"{name}.json").write_text(json.dumps(data, separators=(",", ":")))
    print("ok")


if __name__ == "__main__":
    main()
