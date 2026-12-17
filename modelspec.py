#!/usr/bin/env python3
"""
Єдине джерело правди для 3D-моделей мода.

З цього опису генеруються:
  * Java-код LayerDefinition (src/main/java/.../client/model/*Layers.java)
  * PNG-текстури сутностей (src/main/resources/assets/fermebos/textures/entity/*.png)

Розкладка UV - стандартна для Minecraft (box UV):
    top    (u+d,       v      ) w x d
    bottom (u+d+w,     v      ) w x d
    west   (u,         v+d    ) d x h   (-X)
    front  (u+d,       v+d    ) w x h   (-Z)
    east   (u+d+w,     v+d    ) d x h   (+X)
    back   (u+2d+w,    v+d    ) w x h   (+Z)
"""
import math
import random
from dataclasses import dataclass, field
from PIL import Image


@dataclass
class Cube:
    x: float
    y: float
    z: float
    w: int
    h: int
    d: int
    style: str = "hay"
    grow: float = 0.0
    u: int = 0
    v: int = 0

    def region_size(self):
        return (2 * (self.d + self.w), self.d + self.h)


@dataclass
class Part:
    name: str
    pivot: tuple = (0.0, 0.0, 0.0)
    rot: tuple = (0.0, 0.0, 0.0)
    cubes: list = field(default_factory=list)


class Model:
    def __init__(self, name, tex_w, tex_h, parts):
        self.name = name
        self.tex_w = tex_w
        self.tex_h = tex_h
        self.parts = parts
        self._pack()

    def all_cubes(self):
        for p in self.parts:
            for c in p.cubes:
                yield p, c

    def _pack(self):
        items = [(p, c) for p, c in self.all_cubes()]
        items.sort(key=lambda pc: -pc[1].region_size()[1])
        x = y = shelf_h = 0
        for p, c in items:
            rw, rh = c.region_size()
            if x + rw > self.tex_w:
                x = 0
                y += shelf_h
                shelf_h = 0
            c.u, c.v = x, y
            x += rw
            shelf_h = max(shelf_h, rh)
            if y + rh > self.tex_h:
                raise ValueError(f"{self.name}: texture {self.tex_w}x{self.tex_h} too small")

    # ------------------------------------------------------------------ Java
    def java_layer_body(self, indent="        "):
        lines = []
        for p in self.parts:
            cubes = ""
            for c in p.cubes:
                cubes += (f"\n{indent}        .texOffs({c.u}, {c.v})"
                          f".addBox({fl(c.x)}, {fl(c.y)}, {fl(c.z)}, {fl(c.w)}, {fl(c.h)}, {fl(c.d)}"
                          + (f", new CubeDeformation({fl(c.grow)})" if c.grow else "") + ")")
            px, py, pz = p.pivot
            rx, ry, rz = p.rot
            if (rx, ry, rz) == (0, 0, 0):
                pose = f"PartPose.offset({fl(px)}, {fl(py)}, {fl(pz)})"
            else:
                pose = (f"PartPose.offsetAndRotation({fl(px)}, {fl(py)}, {fl(pz)}, "
                        f"{fl(rx)}, {fl(ry)}, {fl(rz)})")
            lines.append(f'{indent}root.addOrReplaceChild("{p.name}", CubeListBuilder.create(){cubes},\n'
                         f'{indent}        {pose});')
        return "\n".join(lines)

    # --------------------------------------------------------------- Texture
    def paint(self, painter):
        """painter(part, cube, face, lx, ly, fw, fh) -> (r,g,b,a)"""
        img = Image.new("RGBA", (self.tex_w, self.tex_h), (0, 0, 0, 0))
        px = img.load()
        for p, c in self.all_cubes():
            for face, (rx, ry, rw, rh) in box_regions(c.u, c.v, c.w, c.h, c.d).items():
                for ly in range(rh):
                    for lx in range(rw):
                        col = painter(p, c, face, lx, ly, rw, rh)
                        if col is not None:
                            px[rx + lx, ry + ly] = col
        return img


def fl(v):
    v = float(v)
    s = repr(v)
    if s.endswith(".0"):
        s = s[:-2] + ".0"
    return s + "F"


def box_regions(u, v, w, h, d):
    return {
        "top": (u + d, v, w, d),
        "bottom": (u + d + w, v, w, d),
        "west": (u, v + d, d, h),
        "front": (u + d, v + d, w, h),
        "east": (u + d + w, v + d, d, h),
        "back": (u + 2 * d + w, v + d, w, h),
    }


# ----------------------------------------------------------------- Colours
HAY = [(238, 199, 66), (246, 214, 92), (226, 182, 50), (210, 163, 38)]
HAY_DARK = (170, 124, 24)
ROPE = (128, 88, 44)
ROPE_DARK = (92, 62, 30)
STRAW_HAT = [(234, 200, 108), (222, 186, 92), (244, 214, 128), (200, 164, 74)]
HAT_BAND = (116, 70, 34)
RED = (206, 44, 44)
RED_D = (150, 28, 34)
BLUE = (44, 88, 212)
BLUE_D = (28, 56, 150)
GREEN = (116, 214, 62)
GREEN_D = (58, 140, 40)
WOOD = [(150, 104, 56), (132, 90, 46), (166, 118, 66)]
STEEL = [(176, 184, 192), (150, 158, 168), (206, 212, 220), (120, 128, 138)]
EYE = (34, 20, 10)


def hash_rand(*args):
    return random.Random(hash(args) & 0xFFFFFFFF)


class Noise:
    """Детермінований шум (не залежить від PYTHONHASHSEED)."""

    @staticmethod
    def h(a, b, c=0, seed=0):
        n = (a * 374761393 + b * 668265263 + c * 2147483647 + seed * 1274126177) & 0xFFFFFFFF
        n = (n ^ (n >> 13)) * 1274126177 & 0xFFFFFFFF
        return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def pick(shades, r):
    return shades[min(int(r * len(shades)), len(shades) - 1)]


def hay_pixel(lx, ly, seed):
    """Соломяна текстура з вертикальними пасмами."""
    streak = Noise.h(lx, 0, 0, seed)
    r = Noise.h(lx, ly // 3, 1, seed)
    base = pick(HAY, 0.55 * streak + 0.45 * r)
    if Noise.h(lx, ly, 2, seed) > 0.93:
        return HAY_DARK
    return base


def shade(col, f):
    return tuple(max(0, min(255, int(c * f))) for c in col)


def tint(col, other, t):
    return tuple(int(col[i] * (1 - t) + other[i] * t) for i in range(3))
