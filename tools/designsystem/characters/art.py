"""Drawing helpers for the companions. Coordinates are in a 300 by 240 artboard.

The coat and moving water share a mask. Fins, hats, whiskers and faces can cross it.
Colour literals are RRGGBB, or AARRGGBB with opacity. No gradients are baked into the art.
"""
from contextlib import contextmanager
from dataclasses import dataclass
import re

INK = "123653"
WHITE = "FFFFFF"
FOAM = "FFFDF4"
PEACH = "FF8990"
GOLD = "FFBD44"
SHINE = "BFFFFFFF"


def oval(x, y, rx, ry=None):
    ry = ry or rx
    return f"M{x-rx:g} {y:g}A{rx:g} {ry:g} 0 1 1 {x+rx:g} {y:g}A{rx:g} {ry:g} 0 1 1 {x-rx:g} {y:g}Z"


def mirror(d, axis=150):
    """Reflect an absolute M/L/C/Q path or series of paths, e.g. pinnae or flippers."""
    assert not re.search("[^MLCQZ0-9 .-]", d), d
    x = True

    def coord(m):
        nonlocal x
        x = not x
        return m[0] if x else f"{2*axis-float(m[0]):g}"

    return re.sub(r"-?\d+(?:\.\d+)?", coord, d)


def pair(d, axis=150):
    return d + mirror(d, axis)


@dataclass
class Layer:
    d: str
    color: str
    width: float = 0
    blink: float = 0
    sway: tuple = ()


class Paint(list):
    @contextmanager
    def sway(self, x, y, degrees):
        """Move a fin, tail or accessory around its attachment point without moving the fill mask."""
        start = len(self)
        yield
        for part in self[start:]:
            assert not part.sway
            part.sway = (x, y, degrees)

    def fill(self, color, d):
        self.append(Layer(d, color))

    def line(self, d, width=5, color=INK):
        self.append(Layer(d, color, width))

    def shape(self, color, d, width=5, edge=INK):
        self.fill(color, d)
        self.line(d, width, edge)

    def dots(self, color, *points):
        self.fill(color, "".join(oval(*p) for p in points))

    def eyes(self, x, y, radius=10, axis=150, wink=False, color=INK):
        """Left eye centre, reflection axis. Only these paths move during a blink."""
        both = [x] if wink else [x, 2*axis-x]
        self.append(Layer("".join(oval(xx, y, radius, radius*1.15) for xx in both), color, blink=y))
        self.append(Layer("".join(oval(xx-radius*.25, y-radius*.4, radius*.32) for xx in both), WHITE, blink=y))
        if wink:
            xx = 2*axis-x
            self.line(f"M{xx-10} {y+2}Q{xx} {y-11} {xx+10} {y+2}", 6, color)

    def blush(self, x, y, w=13, axis=150, color=PEACH):
        self.dots(color, (x, y, w, w*.55), (2*axis-x, y, w, w*.55))

    def star(self, x, y, r, color=GOLD, width=4):
        pts = [(0, -1), (.34, -.39), (1, -.23), (.55, .27), (.64, .97),
               (0, .68), (-.64, .97), (-.55, .27), (-1, -.23), (-.34, -.39)]
        d = "M" + "L".join(f"{x+u*r:g} {y+v*r:g}" for u, v in pts) + "Z"
        self.shape(color, d, width)


class Art:
    def __init__(self, key, category, mask, color, *, habitat, water):
        # Visible vertical range in artboard units. A saucer, goggles or a float
        # can cover part of the mask. Bezier controls also overstate its size.
        self.water_top, self.water_bottom = water
        assert 0 <= self.water_top < self.water_bottom <= 240
        self.id = key
        self.habitat = habitat
        self.category = category
        self.outline = mask
        self.back = Paint()
        self.coat = Paint()
        self.coat.fill(color, mask)
        self.front = Paint()
        self.front.line(mask, 5.5)
