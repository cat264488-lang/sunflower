#!/usr/bin/env python3
"""
Генерує структуру "Велика комора" (data/fermebos/structures/wheat_barn.nbt) - 80 x 80 блоків (~5x5 чанків).

Склад: комора 31x41 блок із двосхилим дахом, центральна скриня з Українською пшеницею, статуя поряд,
скриня з матигою, горище з драбинами, стійла, сінні тюки, ліхтарі; силос; огороджений двір,
дві ділянки з пшеницею та водою, стежки, криниця.
Формат NBT - стандартний структурний шаблон Minecraft (DataVersion 3700 = 1.20.4).
"""
import gzip
import os
import struct

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
OUT = os.path.join(ROOT, "src/main/resources/data/fermebos/structures/wheat_barn.nbt")

SX, SY, SZ = 80, 34, 80
F = 6  # рівень поверхні (верх ґрунту) у шаблоні; start_height = -6 вирівнює його з поверхнею світу

blocks = {}  # (x,y,z) -> (name, tuple(sorted(props.items())))
nbt_extra = {}  # (x,y,z) -> dict (block entity)


def put(x, y, z, name, **props):
    if 0 <= x < SX and 0 <= y < SY and 0 <= z < SZ:
        blocks[(x, y, z)] = ("minecraft:" + name if ":" not in name else name, tuple(sorted(props.items())))


def air(x, y, z):
    put(x, y, z, "air")


def fill(x0, y0, z0, x1, y1, z1, name, **props):
    for x in range(min(x0, x1), max(x0, x1) + 1):
        for y in range(min(y0, y1), max(y0, y1) + 1):
            for z in range(min(z0, z1), max(z0, z1) + 1):
                put(x, y, z, name, **props)


def hollow(x0, y0, z0, x1, y1, z1, name, **props):
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1):
                if x in (x0, x1) or y in (y0, y1) or z in (z0, z1):
                    put(x, y, z, name, **props)


def get(x, y, z):
    return blocks.get((x, y, z), (None, ()))[0]


# =============================================================== ґрунт під усім
def ground_patch(x0, z0, x1, z1, top="grass_block", depth=6):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            for y in range(0, F):
                put(x, y, z, "dirt")
            put(x, F, z, top)


def clear_above(x0, z0, x1, z1, h=4):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            for y in range(F + 1, F + 1 + h):
                if (x, y, z) not in blocks:
                    air(x, y, z)


# ============================================================= ГОЛОВНА КОМОРА
BX0, BX1 = 25, 55      # 31 блок завширшки (вісь X), центр x=40
BZ0, BZ1 = 20, 60      # 41 блок завдовжки (вісь Z), центр z=40
CX, CZ = 40, 40
WALL_H = 9             # висота стін над підлогою
# профіль даху (гамбрель): висота верху даху над підлогою залежно від відстані від осі
ROOF = {16: 9, 15: 10, 14: 12, 13: 14, 12: 16, 11: 17, 10: 18, 9: 18, 8: 19, 7: 19,
        6: 20, 5: 20, 4: 21, 3: 21, 2: 22, 1: 22, 0: 22}


def build_barn():
    ground_patch(BX0 - 1, BZ0 - 1, BX1 + 1, BZ1 + 1, top="coarse_dirt")
    # підлога: дошки + сіно
    for x in range(BX0, BX1 + 1):
        for z in range(BZ0, BZ1 + 1):
            pat = (x + z) % 5 == 0
            put(x, F, z, "hay_block" if (pat and abs(x - CX) > 4) else "spruce_planks", **({"axis": "y"} if pat and abs(x - CX) > 4 else {}))
    # повітря всередині (до даху) та стіни
    for x in range(BX0 - 1, BX1 + 2):
        for z in range(BZ0, BZ1 + 1):
            dx = abs(x - CX)
            if dx > 16:
                continue
            top = F + ROOF[dx]
            bottom = F + ROOF[dx + 1] if dx < 16 else top  # дах без щілин між сходинками
            for y in range(F + 1, top + 1):
                inside = (BX0 <= x <= BX1)
                wall = (x in (BX0, BX1)) and y <= F + WALL_H
                if y >= bottom:
                    put(x, y, z, "dark_oak_planks")
                elif inside and not wall:
                    air(x, y, z)
                elif wall:
                    put(x, y, z, "spruce_planks")
            # софіт (виступ даху)
            if dx == 16:
                put(x, top, z, "dark_oak_slab", type="top")
    # торцеві стіни (z = BZ0 / BZ1) - до лінії даху
    for z in (BZ0, BZ1):
        for x in range(BX0, BX1 + 1):
            dx = abs(x - CX)
            top = F + ROOF[dx]
            for y in range(F + 1, top):
                put(x, y, z, "spruce_planks")
    # каркас: стовпи з темного дуба
    for z in range(BZ0, BZ1 + 1, 5):
        for x in (BX0, BX1):
            for y in range(F + 1, F + WALL_H + 1):
                put(x, y, z, "dark_oak_log", axis="y")
    for x in range(BX0, BX1 + 1, 5):
        for z in (BZ0, BZ1):
            dx = abs(x - CX)
            for y in range(F + 1, F + ROOF[dx]):
                put(x, y, z, "dark_oak_log", axis="y")
    # балки по периметру
    for z in range(BZ0, BZ1 + 1):
        for x in (BX0, BX1):
            put(x, F + WALL_H, z, "dark_oak_log", axis="z")
    for x in range(BX0, BX1 + 1):
        for z in (BZ0, BZ1):
            put(x, F + 1, z, "stripped_dark_oak_log", axis="x")
    # складові ворота на обох торцях (відкритий проріз 9x8) з білою "хрестовиною"
    for z in (BZ0, BZ1):
        for x in range(CX - 4, CX + 5):
            for y in range(F + 1, F + 9):
                air(x, y, z)
        for x in (CX - 5, CX + 5):
            for y in range(F + 1, F + 10):
                put(x, y, z, "dark_oak_log", axis="y")
        for x in range(CX - 5, CX + 6):
            put(x, F + 9, z, "dark_oak_log", axis="x")
        # дзеркальні вікна над воротами
        for x in range(CX - 3, CX + 4):
            if (x - CX) % 2 == 0:
                put(x, F + 11, z, "glass_pane", east="false", west="false", north="false", south="false")
        # ґанок з доріжкою
        step = -1 if z == BZ0 else 1
        for k in range(1, 7):
            for x in range(CX - 3, CX + 4):
                put(x, F, z + step * k, "dirt_path")
    # вікна по довгих стінах
    for z in range(BZ0 + 3, BZ1, 5):
        for x in (BX0, BX1):
            for y in (F + 4, F + 5):
                put(x, y, z, "glass_pane", east="false", west="false", north="true", south="true")
            put(x, F + 4, z + 1, "spruce_planks")
    # --- інтер'єр
    interior_barn()


def interior_barn():
    # горище по боках (платформа заввишки F+6) вздовж довгих стін, ширина 5
    for z in range(BZ0 + 1, BZ1):
        for x in list(range(BX0 + 1, BX0 + 6)) + list(range(BX1 - 5, BX1)):
            put(x, F + 6, z, "spruce_planks")
            if (z % 6) == 0:
                put(x, F + 6, z, "hay_block", axis="y")
    # перила горища та опорні стовпи
    for z in range(BZ0 + 1, BZ1):
        for x in (BX0 + 6, BX1 - 6):
            put(x, F + 7, z, "spruce_fence", north="true", south="true", east="false", west="false", waterlogged="false")
    for z in range(BZ0 + 5, BZ1, 10):
        for x in (BX0 + 6, BX1 - 6):
            for y in range(F + 1, F + 7):
                put(x, y, z, "dark_oak_log", axis="y")
    # драбини на горище (до стін)
    for (x, face) in ((BX0 + 1, "east"), (BX1 - 1, "west")):
        z = BZ0 + 8
        for y in range(F + 1, F + 7):
            put(x, y, z, "ladder", facing=face, waterlogged="false")
            if face == "east":
                put(x - 1, y, z, "spruce_planks")
            else:
                put(x + 1, y, z, "spruce_planks")
        air(x, F + 6, z)
    # сіно на горищі
    for z in range(BZ0 + 12, BZ1 - 10, 3):
        for x in (BX0 + 2, BX1 - 2):
            put(x, F + 7, z, "hay_block", axis="y")
            put(x, F + 8, z, "hay_block", axis="x")
    # стійла вздовж стін під горищем
    for z in range(BZ0 + 12, BZ1 - 8, 6):
        for x0, x1 in ((BX0 + 1, BX0 + 5), (BX1 - 5, BX1 - 1)):
            for x in range(x0, x1 + 1):
                put(x, F + 1, z + 4, "spruce_fence", north="false", south="false", east="true", west="true", waterlogged="false")
            put(x0 if x0 < CX else x1, F + 1, z + 1, "hay_block", axis="y")
            put(x1 if x0 < CX else x0, F + 1, z + 2, "barrel", facing="up", open="false")
    # центральний п'єдестал із сіна (3x3) під скриню; статуя поряд
    for x in range(CX - 1, CX + 2):
        for z in range(CZ - 1, CZ + 2):
            put(x, F, z, "hay_block", axis="y")
    put(CX, F + 1, CZ, "chest", facing="south", type="single", waterlogged="false")
    nbt_extra[(CX, F + 1, CZ)] = {"id": "minecraft:chest", "LootTable": "fermebos:chests/barn_center"}
    # статуя з пшениці: 2 блоки, поруч зі скринею, повернена до скрині
    put(CX + 4, F, CZ, "hay_block", axis="y")
    put(CX + 4, F + 1, CZ, "fermebos:wheat_statue", facing="west", half="lower", state="0")
    put(CX + 4, F + 2, CZ, "fermebos:wheat_statue", facing="west", half="upper", state="0")
    for dx, dz in ((3, -1), (3, 1), (5, -1), (5, 1)):
        put(CX + dx, F + 1, CZ + dz, "lantern", hanging="false")
    for dz in (-1, 0, 1):
        put(CX + 3, F, CZ + dz, "hay_block", axis="y")
        put(CX + 5, F, CZ + dz, "hay_block", axis="y")
    # скриня з матигою у кутку стійл
    put(BX0 + 2, F + 1, BZ1 - 3, "chest", facing="east", type="single", waterlogged="false")
    nbt_extra[(BX0 + 2, F + 1, BZ1 - 3)] = {"id": "minecraft:chest", "LootTable": "fermebos:chests/barn_storage"}
    put(BX0 + 2, F + 1, BZ1 - 4, "barrel", facing="up", open="false")
    put(BX0 + 2, F + 1, BZ1 - 2, "barrel", facing="up", open="false")
    # ліхтарі на ланцюгах
    for z in range(BZ0 + 6, BZ1, 8):
        for x in (CX - 8, CX, CX + 8):
            top = F + ROOF[abs(x - CX)]
            for y in range(top - 3, top):
                put(x, y, z, "chain", axis="y")
            put(x, top - 4, z, "lantern", hanging="true")
    # тюки сіна біля воріт
    for (x, z) in ((BX0 + 2, BZ0 + 2), (BX1 - 2, BZ0 + 2), (BX0 + 2, BZ1 - 6), (BX1 - 2, BZ1 - 6)):
        put(x, F + 1, z, "hay_block", axis="y")
        put(x, F + 2, z, "hay_block", axis="x")
        put(x + (1 if x < CX else -1), F + 1, z, "hay_block", axis="z")


# =================================================================== СИЛОС
def build_silo(cx, cz, r=5, h=22):
    ground_patch(cx - r - 1, cz - r - 1, cx + r + 1, cz + r + 1, top="coarse_dirt")
    for x in range(cx - r, cx + r + 1):
        for z in range(cz - r, cz + r + 1):
            d2 = (x - cx) ** 2 + (z - cz) ** 2
            if d2 <= r * r + 1:
                put(x, F, z, "spruce_planks")
                for y in range(F + 1, F + h):
                    if d2 >= (r - 1) ** 2 + 1:
                        put(x, y, z, "stone_bricks" if (y - F) % 6 else "dark_oak_planks")
                    else:
                        air(x, y, z)
                # купол
                if d2 <= (r - 1) ** 2:
                    put(x, F + h, z, "dark_oak_slab", type="bottom")
    for y in range(F + 1, F + 4):  # двері
        air(cx, y, cz - r)
        air(cx, y, cz - r + 1)
    put(cx, F + h + 1, cz, "lightning_rod", facing="up", powered="false", waterlogged="false")
    for y in range(F + 8, F + 16, 4):
        put(cx + r - 1, y, cz, "glass_pane", east="false", west="false", north="false", south="false")
    put(cx, F + 1, cz, "hay_block", axis="y")
    put(cx, F + 2, cz, "hay_block", axis="y")


# ============================================== ДВІР, ОГОРОЖА, ДІЛЯНКИ, КРИНИЦЯ
def build_yard():
    # стежка від воріт на північ і на південь
    for z in list(range(2, BZ0 - 6)) + list(range(BZ1 + 7, 78)):
        for x in range(CX - 2, CX + 3):
            put(x, F, z, "dirt_path")
            for y in range(F + 1, F + 4):
                air(x, y, z)
    # огорожа двору (дерев'яна), прогалини під стежкою
    def post(x, z):
        for y in range(0, F):
            put(x, y, z, "dirt")
        put(x, F, z, "grass_block")
        put(x, F + 1, z, "spruce_fence", north="false", south="false", east="false", west="false", waterlogged="false")
        put(x, F + 2, z, "air")

    for x in range(8, 73):
        for z in (6, 73):
            if abs(x - CX) > 3:
                post(x, z)
    for z in range(6, 74):
        for x in (8, 72):
            post(x, z)
    # ділянки пшениці з зрошенням (по боках від комори)
    plot(10, 12, 20, 22)       # NW
    plot(10, 58, 20, 68)       # SW
    plot(60, 12, 70, 22)       # NE
    plot(60, 58, 70, 68)       # SE
    # криниця
    well(18, 40)
    # сінні копиці та стежка до криниці
    for x in range(19, BX0 - 1):
        put(x, F, 40, "dirt_path")
    for (x, z) in ((58, 36), (58, 44), (59, 40)):
        put(x, F + 1, z, "hay_block", axis="y")
        put(x, F + 2, z, "hay_block", axis="x")
        put(x - 1, F + 1, z, "hay_block", axis="z")
        put(x, F, z, "coarse_dirt")


def plot(x0, z0, x1, z1):
    ground_patch(x0 - 1, z0 - 1, x1 + 1, z1 + 1)
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            mid = (x0 + x1) // 2
            if x == mid:
                put(x, F, z, "water", level="0")
                continue
            put(x, F, z, "farmland", moisture="7")
            put(x, F + 1, z, "wheat", age=str(7 if (x + z) % 5 else 5))
    for y in range(F + 2, F + 5):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                air(x, y, z)


def well(cx, cz):
    ground_patch(cx - 3, cz - 3, cx + 3, cz + 3, top="coarse_dirt")
    for x in range(cx - 1, cx + 2):
        for z in range(cz - 1, cz + 2):
            put(x, F, z, "cobblestone")
            put(x, F + 1, z, "cobblestone")
    put(cx, F + 1, cz, "water", level="0")
    put(cx, F, cz, "water", level="0")
    for (x, z) in ((cx - 1, cz - 1), (cx + 1, cz - 1), (cx - 1, cz + 1), (cx + 1, cz + 1)):
        for y in range(F + 2, F + 5):
            put(x, y, z, "oak_fence", north="false", south="false", east="false", west="false", waterlogged="false")
    for x in range(cx - 1, cx + 2):
        for z in range(cz - 1, cz + 2):
            put(x, F + 5, z, "oak_slab", type="bottom")


# =================================================== З'ЄДНАННЯ ЗАБОРІВ І ВІКОН
def connect_fences():
    """Структурні шаблони не оновлюють форми сусідів - обчислюємо north/south/east/west самі."""
    solid_names = None
    for (x, y, z), (name, props) in list(blocks.items()):
        if name in ("minecraft:spruce_fence", "minecraft:oak_fence", "minecraft:glass_pane"):
            p = dict(props)
            for key, (dx, dz) in (("north", (0, -1)), ("south", (0, 1)), ("east", (1, 0)), ("west", (-1, 0))):
                nb = get(x + dx, y, z + dz)
                connect = False
                if nb is not None:
                    if nb == name or "fence" in nb and name.endswith("fence"):
                        connect = True
                    elif nb not in ("minecraft:air", "minecraft:water", "minecraft:lantern", "minecraft:ladder",
                                    "minecraft:chain", "minecraft:wheat", "minecraft:barrel",
                                    "minecraft:chest", "minecraft:dirt_path") and not nb.endswith("slab") and "fence" not in nb:
                        connect = True
                p[key] = "true" if connect else "false"
            blocks[(x, y, z)] = (name, tuple(sorted(p.items())))


# ====================================================================== NBT
def w_str(s):
    b = s.encode("utf-8")
    return struct.pack(">H", len(b)) + b


def tag_named(tid, name, payload):
    return bytes([tid]) + w_str(name) + payload


def t_int(v):
    return struct.pack(">i", v)


def t_string(s):
    return w_str(s)


def t_list(elem_id, items_payload):
    return bytes([elem_id]) + struct.pack(">i", len(items_payload)) + b"".join(items_payload)


def t_compound(named_tags):
    return b"".join(named_tags) + b"\x00"


def write_nbt():
    palette, index = [], {}
    for _, st in blocks.items():
        if st not in index:
            index[st] = len(palette)
            palette.append(st)
    pal_payload = []
    for name, props in palette:
        tags = [tag_named(8, "Name", t_string(name))]
        if props:
            tags.append(tag_named(10, "Properties", t_compound([tag_named(8, k, t_string(str(v))) for k, v in props])))
        pal_payload.append(t_compound(tags))
    block_payload = []
    for (x, y, z), st in sorted(blocks.items()):
        tags = [tag_named(9, "pos", t_list(3, [t_int(x), t_int(y), t_int(z)])), tag_named(3, "state", t_int(index[st]))]
        extra = nbt_extra.get((x, y, z))
        if extra:
            tags.append(tag_named(10, "nbt", t_compound([tag_named(8, k, t_string(v)) for k, v in extra.items()])))
        block_payload.append(t_compound(tags))
    root = t_compound([
        tag_named(3, "DataVersion", t_int(3700)),
        tag_named(9, "size", t_list(3, [t_int(SX), t_int(SY), t_int(SZ)])),
        tag_named(9, "palette", t_list(10, pal_payload)),
        tag_named(9, "blocks", t_list(10, block_payload)),
        tag_named(9, "entities", t_list(10, [])),
    ])
    data = bytes([10]) + w_str("") + root
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with gzip.GzipFile(OUT, "wb", mtime=0) as f:
        f.write(data)
    return len(blocks), len(palette)


def main():
    build_yard()
    build_silo(66, 40, r=5, h=22)
    build_barn()
    clear_above(BX0 - 8, BZ0 - 8, BX1 + 8, BZ1 + 8, h=1)
    connect_fences()
    n, p = write_nbt()
    print(f"barn: {n} blocks, {p} palette entries, {os.path.getsize(OUT)//1024} KiB")


if __name__ == "__main__":
    main()
