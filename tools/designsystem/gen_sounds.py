#!/usr/bin/env python3
"""Synthesizes Wateri's five UI sounds as 16-bit mono WAV (own work, same licence as the repo: MIT).

Run from the repo root:  python3 tools/designsystem/gen_sounds.py
Output: core/designsystem/src/main/res/raw/sound_{pour,splash,win,click,undo}.wav
Deterministic (fixed seeds), pure Python, no dependencies.
"""
import math
import pathlib
import random
import struct
import wave

RATE = 22050
OUT = pathlib.Path("core/designsystem/src/main/res/raw")


def blank(seconds):
    return [0.0] * int(RATE * seconds)


def add_tone(buf, start, dur, f0, f1, amp, decay, harmonics=((1, 1.0),)):
    """Sine sweep f0→f1 with exponential decay, mixed into buf from `start` seconds."""
    n0, n = int(start * RATE), int(dur * RATE)
    phase = 0.0
    for i in range(n):
        if n0 + i >= len(buf):
            break
        t = i / RATE
        f = f0 + (f1 - f0) * (i / n)
        phase += 2 * math.pi * f / RATE
        env = math.exp(-t * decay) * min(1.0, i / (0.004 * RATE))
        buf[n0 + i] += amp * env * sum(a * math.sin(phase * h) for h, a in harmonics)


def add_noise(buf, start, dur, amp, decay, cutoff_start, cutoff_end, seed):
    """Low-passed noise whose cutoff glides from cutoff_start to cutoff_end (a 'shh' of water)."""
    rnd = random.Random(seed)
    n0, n = int(start * RATE), int(dur * RATE)
    y = 0.0
    for i in range(n):
        if n0 + i >= len(buf):
            break
        cutoff = cutoff_start + (cutoff_end - cutoff_start) * (i / n)
        k = 1 - math.exp(-2 * math.pi * cutoff / RATE)
        y += k * (rnd.uniform(-1, 1) - y)
        env = math.exp(-(i / RATE) * decay) * min(1.0, i / (0.01 * RATE))
        buf[n0 + i] += amp * env * y


def bubbles(buf, start, dur, count, seed, lo=320, hi=760, amp=0.35):
    rnd = random.Random(seed)
    for _ in range(count):
        t = start + rnd.uniform(0, dur)
        f = rnd.uniform(lo, hi)
        add_tone(buf, t, 0.05, f, f * rnd.uniform(1.6, 2.2), amp * rnd.uniform(0.5, 1), 55)


def write(name, buf, gain=0.85):
    peak = max(1e-6, max(abs(s) for s in buf))
    fade = int(0.01 * RATE)
    for i in range(fade):
        buf[-1 - i] *= i / fade
    data = b"".join(struct.pack("<h", int(32767 * gain * s / peak)) for s in buf)
    with wave.open(str(OUT / f"sound_{name}.wav"), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(data)


def main():
    OUT.mkdir(parents=True, exist_ok=True)

    pour = blank(0.7)
    add_noise(pour, 0.0, 0.7, 0.5, 2.5, 900, 1800, seed=1)
    bubbles(pour, 0.05, 0.55, 14, seed=2)
    write("pour", pour)

    splash = blank(0.45)
    add_noise(splash, 0.0, 0.45, 0.9, 9, 4200, 600, seed=3)
    add_tone(splash, 0.06, 0.09, 380, 1150, 0.5, 30)
    add_tone(splash, 0.14, 0.08, 520, 1400, 0.35, 34)
    write("splash", splash)

    win = blank(1.1)
    bell = ((1, 1.0), (2, 0.35), (3, 0.12))
    for i, f in enumerate((1046.5, 1318.5, 1568.0, 2093.0)):
        add_tone(win, i * 0.09, 0.8, f, f, 0.45, 4.5, bell)
    write("win", win, gain=0.75)

    click = blank(0.05)
    add_tone(click, 0.0, 0.05, 2200, 1500, 0.8, 140)
    add_noise(click, 0.0, 0.02, 0.4, 260, 6000, 3000, seed=4)
    write("click", click, gain=0.6)

    undo = blank(0.3)
    add_tone(undo, 0.0, 0.14, 784.0, 760.0, 0.6, 18, ((1, 1.0), (2, 0.2)))
    add_tone(undo, 0.1, 0.2, 523.3, 500.0, 0.6, 14, ((1, 1.0), (2, 0.2)))
    write("undo", undo, gain=0.7)
    print("ok")


if __name__ == "__main__":
    main()
