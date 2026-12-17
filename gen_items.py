#!/usr/bin/env python3
"""Генерує 2D-текстури: предмети, шари броні, GUI смуги боса, іконка ефекту."""
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
from PIL import Image
from modelspec import *  # noqa

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
TEX = os.path.join(ROOT, "src/main/resources/assets/fermebos/textures")
for sub in ("item", "gui", "models/armor", "mob_effect"):
    os.makedirs(os.path.join(TEX, sub), exist_ok=True)

OUTLINE = (84, 54, 16, 255)
GOLD = [(244, 208, 96), (232, 188, 66), (214, 164, 44)]


def new(w=16, h=16):
    return Image.new("RGBA", (w, h), (0, 0, 0, 0))


def mask_from(rows):
    return {(x, y) for y, row in enumerate(rows) for x, ch in enumerate(row) if ch != "."}


def outline(img, color=OUTLINE):
    px = img.load()
    w, h = img.size
    add = []
    for y in range(h):
        for x in range(w):
            if px[x, y][3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < w and 0 <= ny < h and px[nx, ny][3] > 0 and px[nx, ny] != color:
                        add.append((x, y))
                        break
    for p in add:
        px[p] = color


def shaded_fill(img, mask, base_shades, seed=1, hi=1.12, lo=0.78):
    """Заливка маски зі світлом зліва-зверху та тінню справа-знизу."""
    px = img.load()
    for (x, y) in mask:
        c = pick(base_shades, Noise.h(x, y, 0, seed))
        up = (x, y - 1) not in mask
        left = (x - 1, y) not in mask
        down = (x, y + 1) not in mask
        right = (x + 1, y) not in mask
        if up or left:
            c = shade(c, hi)
        if down or right:
            c = shade(c, lo)
        px[x, y] = tuple(min(255, v) for v in c) + (255,)


def save(img, rel):
    img.save(os.path.join(TEX, rel))


def line(p0, p1):
    (x0, y0), (x1, y1) = p0, p1
    pts = []
    dx, dy = abs(x1 - x0), -abs(y1 - y0)
    sx = 1 if x0 < x1 else -1
    sy = 1 if y0 < y1 else -1
    err = dx + dy
    while True:
        pts.append((x0, y0))
        if x0 == x1 and y0 == y1:
            break
        e2 = 2 * err
        if e2 >= dy:
            err += dy
            x0 += sx
        if e2 <= dx:
            err += dx
            y0 += sy
    return pts


# ------------------------------------------------------------------ ears
def ear(grain, grain_hi, grain_lo, stalk, ribbon=False, sparkle=False):
    img = new()
    px = img.load()
    # стебло
    for y in range(8, 16):
        px[8, y] = stalk + (255,)
    px[7, 13] = stalk + (255,)
    px[9, 12] = stalk + (255,)
    # колосся: пари зерен
    for k in range(5):
        y = 8 - 2 * k + 1
        for (x, dy) in ((6, 0), (7, -1), (9, -1), (10, 0)):
            yy = y + dy
            if 0 <= yy < 16:
                px[x, yy] = (grain if k % 2 == 0 else grain_hi) + (255,)
        px[8, y - 1] = grain_lo + (255,)
    # остюки
    for y in range(0, 3):
        px[8, y] = grain_lo + (255,)
    px[7, 1] = grain_hi + (255,)
    px[9, 1] = grain_hi + (255,)
    if ribbon:
        for x in range(5, 12):
            px[x, 12] = (0, 87, 183, 255)
            px[x, 13] = (255, 215, 0, 255)
        px[8, 12] = (255, 236, 120, 255)
        px[8, 13] = (30, 110, 210, 255)
    if sparkle:
        for p in ((3, 3), (13, 5), (2, 9), (13, 10), (11, 1)):
            px[p] = (255, 255, 230, 255)
        for p in ((3, 2), (3, 4), (2, 3), (4, 3)):
            px[p] = (255, 240, 160, 255)
    outline(img, (70, 50, 10, 255) if not sparkle else (90, 60, 10, 255))
    return img


def bread(poison):
    rows = [
        "................",
        "................",
        "................",
        "................",
        "....########....",
        "..############..",
        ".##############.",
        ".##############.",
        ".##############.",
        "..############..",
        "...##########...",
        "................",
        "................",
        "................",
        "................",
        "................",
    ]
    m = mask_from(rows)
    img = new()
    crust = [(160, 108, 52), (148, 98, 44), (172, 120, 60)]
    if poison:
        crust = [(118, 136, 58), (104, 124, 48), (132, 150, 66)]
    shaded_fill(img, m, crust, seed=5)
    px = img.load()
    for x in (5, 8, 11):  # надрізи
        for y in (6, 7):
            px[x, y] = shade(crust[1], 0.65) + (255,)
    if poison:
        for p in ((4, 8), (10, 9), (7, 5), (12, 7), (6, 9)):
            px[p] = (150, 226, 70, 255)
        for p in ((9, 6), (3, 7)):
            px[p] = (60, 112, 36, 255)
    outline(img)
    return img


def ingot():
    rows = [
        "................",
        "................",
        "................",
        "................",
        ".....#########..",
        "....##########..",
        "...###########..",
        "...##########...",
        "..###########...",
        "..##########....",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
    ]
    rows = [r for r in rows]
    # зсунемо вниз для кращого вигляду
    m = {(x, y + 2) for (x, y) in mask_from(rows)}
    img = new()
    shaded_fill(img, m, GOLD, seed=9)
    px = img.load()
    for (x, y) in m:  # соломинки
        if Noise.h(x, y, 3, 4) > 0.8:
            px[x, y] = (255, 236, 140, 255)
    outline(img)
    return img


def chestplate():
    rows = [
        "................",
        ".####......####.",
        ".#####....#####.",
        ".##############.",
        ".##############.",
        "..############..",
        "..############..",
        "..############..",
        "..############..",
        "..############..",
        "..############..",
        "...##########...",
        "................",
        "................",
        "................",
        "................",
    ]
    return armor_icon(rows, [6, 9])


def leggings():
    rows = [
        "................",
        "................",
        "..############..",
        "..############..",
        "..############..",
        "..############..",
        "..####....####..",
        "..####....####..",
        "..####....####..",
        "..####....####..",
        "..####....####..",
        "..###......###..",
        "................",
        "................",
        "................",
        "................",
    ]
    return armor_icon(rows, [3])


def boots():
    rows = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "..####....####..",
        "..####....####..",
        "..####....####..",
        ".#####....#####.",
        ".######..######.",
        ".######..######.",
        "................",
        "................",
        "................",
        "................",
    ]
    return armor_icon(rows, [8])


def armor_icon(rows, rope_rows):
    m = mask_from(rows)
    img = new()
    shaded_fill(img, m, GOLD, seed=13)
    px = img.load()
    for (x, y) in m:
        if x % 3 == 0 and Noise.h(x, y, 1, 2) > 0.45:
            px[x, y] = shade(GOLD[2], 0.92) + (255,)
        if y in rope_rows:
            px[x, y] = ROPE + (255,)
    outline(img)
    return img


def hat_icon():
    rows = [
        "................",
        "................",
        "......####......",
        ".....######.....",
        ".....######.....",
        ".....######.....",
        "....########....",
        ".##############.",
        "################",
        ".##############.",
        "..############..",
        "................",
        "................",
        "................",
        "................",
        "................",
    ]
    m = mask_from(rows)
    img = new()
    shaded_fill(img, m, STRAW_HAT, seed=3)
    px = img.load()
    for x in range(4, 12):
        if (x, 6) in m:
            px[x, 6] = HAT_BAND + (255,)
    for x in range(5, 11):
        px[x, 5] = shade(HAT_BAND, 1.2) + (255,)
    outline(img)
    return img


def sheaf(poison):
    rows = [
        "................",
        "..#...#..#...#..",
        "...#..#..#..#...",
        "...##.####.##...",
        "....########....",
        "....########....",
        "....########....",
        ".....######.....",
        "....########....",
        "...##########...",
        "..############..",
        "..##.######.##..",
        "..#...#..#...#..",
        "................",
        "................",
        "................",
    ]
    m = mask_from(rows)
    img = new()
    cols = HAY if not poison else [(150, 190, 70), (130, 170, 56), (170, 210, 84), (100, 150, 44)]
    shaded_fill(img, m, cols, seed=21)
    px = img.load()
    for x in range(4, 12):
        if (x, 6) in m:
            px[x, 6] = ROPE + (255,)
    if poison:
        for p in ((5, 9), (10, 10), (8, 3), (7, 11)):
            px[p] = (170, 255, 90, 255)
    outline(img)
    return img


def statue_icon():
    img = new()
    px = img.load()
    straw = HAY
    # база
    for x in range(3, 13):
        for y in (14, 15):
            px[x, y] = shade(straw[3], 0.8) + (255,)
    for (x0, x1, y0, y1, c) in [(6, 9, 4, 6, straw[0]), (5, 10, 7, 11, straw[1]),
                                 (3, 4, 7, 10, straw[2]), (11, 12, 7, 10, straw[2]),
                                 (5, 6, 12, 13, straw[2]), (9, 10, 12, 13, straw[2])]:
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                px[x, y] = c + (255,)
    for x in range(2, 14):
        px[x, 3] = STRAW_HAT[0] + (255,)
    for x in range(5, 11):
        px[x, 2] = STRAW_HAT[2] + (255,)
        px[x, 1] = STRAW_HAT[1] + (255,) if 6 <= x <= 9 else px[x, 1]
    px[6, 5] = EYE + (255,)
    px[9, 5] = EYE + (255,)
    for x in range(5, 11):
        px[x, 9] = ROPE + (255,)
    outline(img)
    return img


def scythe(poison):
    img = new()
    px = img.load()
    for i, p in enumerate(line((2, 14), (10, 6))):
        c = pick(WOOD, Noise.h(p[0], p[1], 1, 3))
        if poison and i % 4 < 1:
            c = RED if (i // 4) % 2 == 0 else BLUE
        px[p] = c + (255,)
    blade_outer = [(9, 5), (10, 4), (11, 3), (12, 2), (13, 2), (14, 3), (14, 4)]
    blade_inner = [(10, 5), (11, 4), (12, 3), (13, 3), (13, 4)]
    for i, p in enumerate(blade_outer):
        if poison:
            px[p] = (BLUE if i < 4 else BLUE_D) + (255,)
        else:
            px[p] = STEEL[2] + (255,)
    for i, p in enumerate(blade_inner):
        if poison:
            px[p] = (RED if i < 3 else RED_D) + (255,)
        else:
            px[p] = STEEL[1] + (255,)
    if poison:
        for p in ((12, 1), (15, 4), (9, 4), (14, 5)):
            px[p] = GREEN + (255,)
    outline(img, (60, 44, 20, 255) if not poison else (24, 40, 20, 255))
    return img


def hoe():
    img = new()
    px = img.load()
    for p in line((2, 14), (10, 6)):
        px[p] = pick(WOOD, Noise.h(p[0], p[1], 1, 4)) + (255,)
    # сіно навколо залізної деталі
    for p in ((9, 4), (10, 3), (11, 3), (12, 3), (13, 4), (14, 5), (13, 6), (9, 5), (11, 5), (12, 5)):
        px[p] = pick(HAY, Noise.h(p[0], p[1], 2, 6)) + (255,)
    # залізо в центрі
    for p in ((10, 4), (11, 4), (12, 4), (13, 5), (12, 6)):
        px[p] = STEEL[0 if p[1] == 4 else 1] + (255,)
    # мотузка
    px[9, 6] = ROPE + (255,)
    px[10, 6] = ROPE_DARK + (255,)
    outline(img, (60, 44, 20, 255))
    return img


# ------------------------------------------------------------------ armor
def wheat_pixel(x, y, seed=3):
    shades = GOLD + [(250, 224, 120)]
    c = pick(shades, 0.6 * Noise.h(x, 0, 0, seed) + 0.4 * Noise.h(x, y // 2, 1, seed))
    if (x + y // 3) % 5 == 0:
        c = shade(c, 0.85)
    return c


def paint_region(img, region, fn):
    x0, y0, w, h = region
    px = img.load()
    for ly in range(h):
        for lx in range(w):
            c = fn(lx, ly, w, h)
            if c is not None:
                px[x0 + lx, y0 + ly] = c + (255,)


def armor_layers():
    l1 = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    l2 = Image.new("RGBA", (64, 32), (0, 0, 0, 0))

    def plain(lx, ly, w, h):
        return wheat_pixel(lx, ly)

    def body_fn(lx, ly, w, h):
        if ly in (3, 4):
            return ROPE if ly == 3 else ROPE_DARK
        if ly in (9, 10):
            return ROPE if ly == 9 else ROPE_DARK
        return wheat_pixel(lx, ly)

    def arm_fn(lx, ly, w, h):
        if ly in (8, 9):
            return ROPE if ly == 8 else ROPE_DARK
        return wheat_pixel(lx, ly, 5)

    for name, region in box_regions(16, 16, 8, 12, 4).items():
        paint_region(l1, region, body_fn)
    for name, region in box_regions(40, 16, 4, 12, 4).items():
        paint_region(l1, region, arm_fn)
    for name, region in box_regions(0, 16, 4, 12, 4).items():
        # чоботи: лише нижня частина ноги
        paint_region(l1, region, lambda lx, ly, w, h, n=name: (
            (ROPE_DARK if ly == 8 else wheat_pixel(lx, ly, 7)) if (n == "bottom" or ly >= 8) else None))
    # шар 2: штани
    for name, region in box_regions(0, 16, 4, 12, 4).items():
        paint_region(l2, region, lambda lx, ly, w, h: (ROPE if ly == 0 else wheat_pixel(lx, ly, 9)) if ly != 5 else ROPE_DARK)
    for name, region in box_regions(16, 16, 8, 12, 4).items():
        paint_region(l2, region, lambda lx, ly, w, h, n=name: (
            (ROPE if ly == 8 else ROPE_DARK if ly == 9 else wheat_pixel(lx, ly, 11)) if (n == "bottom" or ly >= 8) else None))
    save(l1, "models/armor/wheatite_layer_1.png")
    save(l2, "models/armor/wheatite_layer_2.png")


# -------------------------------------------------------------------- GUI
def bar_bg(phase):
    img = Image.new("RGBA", (182, 14), (0, 0, 0, 0))
    px = img.load()
    border = (60, 40, 14) if phase == 1 else (24, 52, 18)
    border_hi = (150, 110, 40) if phase == 1 else (70, 130, 50)
    inner = (26, 18, 8) if phase == 1 else (12, 26, 10)
    for y in range(14):
        for x in range(182):
            on_edge = x in (0, 181) or y in (0, 13)
            px[x, y] = (border if on_edge else inner) + (255,)
    for x in range(1, 181):
        px[x, 1] = border_hi + (255,)
    # колоски по краях
    for side in (0, 1):
        bx = 2 if side == 0 else 179
        for y in range(3, 11, 2):
            c = (230, 190, 60) if phase == 1 else (120, 210, 70)
            px[bx, y] = c + (255,)
            px[bx + (1 if side == 0 else -1), y + 1] = c + (255,)
    if phase == 2:
        for x in range(10, 172, 6):
            px[x, 0] = (RED if (x // 6) % 2 else BLUE) + (255,)
            px[x, 13] = (BLUE if (x // 6) % 2 else RED) + (255,)
    return img


def bar_fill(phase):
    img = Image.new("RGBA", (176, 8), (0, 0, 0, 0))
    px = img.load()
    for y in range(8):
        for x in range(176):
            if phase == 1:
                base = (236, 190, 52)
                v = 1.18 if y < 2 else (0.72 if y > 5 else 1.0)
                if (x + y) % 9 == 0:
                    v *= 0.88
            else:
                base = (96, 196, 56)
                v = 1.2 if y < 2 else (0.66 if y > 5 else 1.0)
                if (x // 8) % 4 == 0 and y in (3, 4):
                    base = RED if (x // 32) % 2 == 0 else BLUE
                if (x * 7 + y * 3) % 23 == 0:
                    base = (190, 255, 120)
            px[x, y] = tuple(min(255, int(c * v)) for c in base) + (255,)
    return img


def face(phase):
    img = Image.new("RGBA", (24, 24), (0, 0, 0, 0))
    px = img.load()
    frame = (60, 40, 14) if phase == 1 else (24, 52, 18)
    for y in range(24):
        for x in range(24):
            px[x, y] = (frame if x in (0, 23) or y in (0, 23) else (34, 24, 10) if phase == 1 else (14, 30, 12)) + (255,)
    # обличчя
    for y in range(9, 21):
        for x in range(5, 19):
            px[x, y] = hay_pixel(x, y, 11) + (255,)
    # капелюх
    for x in range(1, 23):
        for y in (8, 9):
            px[x, y] = pick(STRAW_HAT, Noise.h(x, y, 2, 4)) + (255,)
    for x in range(6, 18):
        for y in range(2, 8):
            px[x, y] = pick(STRAW_HAT, Noise.h(x, y, 3, 4)) + (255,)
    for x in range(6, 18):
        px[x, 6] = (HAT_BAND if phase == 1 else (RED if x % 4 < 2 else BLUE)) + (255,)
        px[x, 7] = (HAT_BAND if phase == 1 else (BLUE if x % 4 < 2 else RED)) + (255,)
    if phase == 1:
        for (x, y) in ((8, 12), (9, 12), (8, 13), (9, 13), (14, 12), (15, 12), (14, 13), (15, 13)):
            px[x, y] = EYE + (255,)
        for x in range(8, 16):
            px[x, 17] = ROPE_DARK + (255,)
        for x in (8, 10, 13, 15):
            px[x, 16] = ROPE_DARK + (255,)
            px[x, 18] = ROPE_DARK + (255,)
    else:
        for (x, y) in ((8, 12), (9, 12), (8, 13), (9, 13), (14, 12), (15, 12), (14, 13), (15, 13)):
            px[x, y] = (150, 255, 90, 255)
        px[9, 13] = (20, 70, 10, 255)
        px[14, 13] = (20, 70, 10, 255)
        for x in range(7, 11):
            px[x, 11] = RED_D + (255,)
        for x in range(13, 17):
            px[x, 11] = RED_D + (255,)
        for x in range(8, 16):
            px[x, 17] = (30, 10, 10, 255)
        for x in (9, 11, 12, 14):
            px[x, 16] = (240, 240, 220, 255)
        for p in ((6, 14), (18, 15), (12, 19), (7, 19), (17, 12)):
            px[p] = GREEN + (255,)
    return img


def effect_icon():
    img = Image.new("RGBA", (18, 18), (0, 0, 0, 0))
    px = img.load()
    for y in range(18):
        for x in range(18):
            d = ((x - 8.5) ** 2 + (y - 8.5) ** 2) ** 0.5
            if d < 8.5:
                px[x, y] = (34, 70, 24, 255) if d > 7 else (46, 98, 30, 255)
    for y in range(4, 16):
        px[9, y] = (150, 210, 70, 255)
    for k in range(4):
        y = 5 + k * 2
        for dx in (-2, 2):
            px[9 + dx, y] = (200, 240, 90, 255)
            px[9 + dx // 2, y - 1] = (170, 225, 80, 255)
    for p in ((5, 13), (13, 12), (6, 5), (12, 6)):
        px[p] = (214, 255, 120, 255)
    return img


def main():
    save(ear((226, 186, 56), (246, 214, 96), (176, 126, 24), (200, 160, 40), ribbon=True, sparkle=True),
         "item/ukrainian_wheat.png")
    save(ear((156, 190, 66), (188, 220, 90), (96, 140, 40), (128, 160, 52)), "item/poison_wheat.png")
    save(bread(True), "item/poison_bread.png")
    save(ingot(), "item/wheatite_ingot.png")
    save(chestplate(), "item/wheatite_chestplate.png")
    save(leggings(), "item/wheatite_leggings.png")
    save(boots(), "item/wheatite_boots.png")
    save(hat_icon(), "item/field_guardian_hat.png")
    save(sheaf(False), "item/hay_sheaf.png")
    save(sheaf(True), "item/poison_hay_sheaf.png")
    save(statue_icon(), "item/wheat_statue.png")
    save(scythe(False), "item/field_scythe.png")
    save(scythe(True), "item/field_scythe_poison.png")
    save(hoe(), "item/wheat_hoe.png")
    armor_layers()
    for p in (1, 2):
        save(bar_bg(p), f"gui/boss_bar_bg_p{p}.png")
        save(bar_fill(p), f"gui/boss_bar_fill_p{p}.png")
        save(face(p), f"gui/boss_face_p{p}.png")
    save(effect_icon(), "mob_effect/wheat_blight.png")
    print("items/gui generated")


if __name__ == "__main__":
    main()
