#!/usr/bin/env python3
"""Генерує текстури сутностей і Java-клас GeneratedLayers.java."""
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
from modelspec import *  # noqa

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
TEX_ENTITY = os.path.join(ROOT, "src/main/resources/assets/fermebos/textures/entity")
JAVA_OUT = os.path.join(ROOT, "src/main/java/com/example/examplemod/client/model/GeneratedLayers.java")
os.makedirs(TEX_ENTITY, exist_ok=True)

# =====================================================================  BOSS
def build_guardian():
    return Model("guardian", 128, 128, [
        Part("head", (0, -12, 0), cubes=[Cube(-5, -10, -5, 10, 10, 10, "head")]),
        Part("hat", (0, -21, 0), cubes=[
            Cube(-10, -1, -10, 20, 2, 20, "hatbrim"),
            Cube(-5, -8, -5, 10, 8, 10, "hatcrown")]),
        Part("body", (0, 8, 0), cubes=[Cube(-8, -20, -4.5, 16, 20, 9, "body")]),
        Part("right_arm", (-10.5, -10, 0), cubes=[Cube(-2.5, -2, -2.5, 5, 18, 5, "arm")]),
        Part("left_arm", (10.5, -10, 0), cubes=[Cube(-2.5, -2, -2.5, 5, 18, 5, "arm")]),
        Part("right_leg", (-4, 8, 0), cubes=[Cube(-3, 0, -3, 6, 16, 6, "leg")]),
        Part("left_leg", (4, 8, 0), cubes=[Cube(-3, 0, -3, 6, 16, 6, "leg")]),
        Part("scythe", (-5, -8, 6), cubes=[
            Cube(-1, -22, -1, 2, 44, 2, "handle"),
            Cube(-1, -26, -1, 10, 3, 2, "blade"),
            Cube(8, -24, -1, 5, 3, 2, "blade"),
            Cube(12, -21, -1, 3, 4, 2, "blade")]),
    ])


def paint_guardian(phase):
    m = build_guardian()
    seed = 7

    def painter(part, c, face, lx, ly, fw, fh):
        s = c.style
        if s == "head":
            return paint_head(face, lx, ly, fw, fh, phase)
        if s == "hatbrim":
            return paint_brim(face, lx, ly, fw, fh, phase, big=True)
        if s == "hatcrown":
            return paint_crown(face, lx, ly, fw, fh, phase)
        if s == "body":
            return paint_body(face, lx, ly, fw, fh, phase)
        if s == "arm":
            return paint_limb(face, lx, ly, fw, fh, phase, "arm", part.name)
        if s == "leg":
            return paint_limb(face, lx, ly, fw, fh, phase, "leg", part.name)
        if s == "handle":
            return paint_handle(face, lx, ly, fw, fh, phase)
        if s == "blade":
            return paint_blade(face, lx, ly, fw, fh, phase, c)
        return (255, 0, 255, 255)

    return m.paint(painter)


def poison_speck(lx, ly, seed, density=0.06):
    r = Noise.h(lx, ly, 9, seed)
    if r < density:
        return GREEN if r < density / 2 else GREEN_D
    return None


def paint_head(face, lx, ly, fw, fh, phase):
    col = hay_pixel(lx, ly, 11)
    if face == "front":
        # ґудзикові очі + зшитий рот, як у опудала
        if phase == 1:
            if ly in (3, 4) and (lx in (2, 3) or lx in (6, 7)):
                return EYE + (255,)
            if ly == 3 and lx in (2, 7):
                return (255, 170, 60, 255)  # теплий відблиск
            if ly == 7 and 2 <= lx <= 7:
                return ROPE_DARK + (255,)
            if ly in (6, 8) and lx in (2, 4, 5, 7):
                return ROPE_DARK + (255,)
            if ly == 2 and lx in (1, 2, 7, 8):  # брови
                return HAY_DARK + (255,)
        else:
            # фаза 2: світяться зелені очі, гнівні брови, зубата посмішка
            if ly in (3, 4) and (lx in (2, 3) or lx in (6, 7)):
                return (150, 255, 90, 255) if not (ly == 4 and lx in (3, 6)) else (20, 70, 10, 255)
            if (ly == 2 and lx in (3, 4)) or (ly == 2 and lx in (5, 6)):
                return RED_D + (255,)
            if ly == 1 and lx in (2, 7):
                return RED_D + (255,)
            if ly == 7 and 2 <= lx <= 7:
                return (30, 10, 10, 255)
            if ly == 8 and lx in (2, 4, 5, 7):
                return (30, 10, 10, 255)
            if ly == 6 and lx in (3, 6):
                return (240, 240, 220, 255)
            sp = poison_speck(lx, ly, 3, 0.10)
            if sp:
                return sp + (255,)
    if face == "top" and phase == 2:
        sp = poison_speck(lx, ly, 4, 0.10)
        if sp:
            return sp + (255,)
    return col + (255,)


def paint_brim(face, lx, ly, fw, fh, phase, big=True):
    # плетіння солом'яного капелюха
    weave = ((lx // 2 + ly // 2) % 2 == 0)
    col = STRAW_HAT[0] if weave else STRAW_HAT[1]
    if Noise.h(lx, ly, 5, 21) > 0.9:
        col = STRAW_HAT[3]
    if face == "bottom":
        col = shade(col, 0.72)
    if face in ("west", "east", "front", "back"):
        col = shade(col, 0.85)
        if phase == 2 and (lx // 2) % 2 == 0:
            col = RED if (lx // 2) % 4 == 0 else BLUE
    if phase == 2 and face == "top":
        # синьо-червоне кільце на крислах
        cx = fw / 2 - 0.5
        cy = fh / 2 - 0.5
        dist = max(abs(lx - cx), abs(ly - cy))
        if 7 <= dist <= 8:
            col = RED if (lx + ly) % 4 < 2 else BLUE
        sp = poison_speck(lx, ly, 6, 0.04)
        if sp:
            col = sp
    return col + (255,)


def paint_crown(face, lx, ly, fw, fh, phase):
    weave = ((lx // 2 + ly // 2) % 2 == 0)
    col = STRAW_HAT[0] if weave else STRAW_HAT[2]
    if face == "top":
        col = shade(col, 1.05) if weave else col
        return tuple(min(255, c) for c in col) + (255,)
    if face == "bottom":
        return shade(col, 0.7) + (255,)
    # стрічка біля основи кришки (нижні 2 рядки бічних граней, ly 8-9 рівні висоті 8 + d... )
    # висота бічних граней = 8, ly - від 0 до 7
    if ly >= 6:
        if phase == 1:
            return HAT_BAND + (255,)
        return (RED if (lx % 4) < 2 else BLUE) + (255,)
    return col + (255,)


def paint_body(face, lx, ly, fw, fh, phase):
    col = hay_pixel(lx, ly, 31)
    if face in ("front", "back", "west", "east"):
        # мотузяний пояс
        if face in ("front", "back"):
            if ly in (13, 14):
                col = ROPE if ly == 13 else ROPE_DARK
                if face == "front" and 6 <= lx <= 9 and ly in (13, 14):
                    col = (236, 198, 60)  # пряжка
        else:
            if ly in (13, 14):
                col = ROPE if ly == 13 else ROPE_DARK
        # латки з сіна
        if face == "front" and 2 <= lx <= 5 and 3 <= ly <= 6:
            col = shade(HAY[2], 0.9)
            if lx in (2, 5) or ly in (3, 6):
                col = ROPE
        if phase == 2:
            col = paint_body_p2(face, lx, ly, fw, fh, col)
    elif face == "top" or face == "bottom":
        col = shade(col, 0.9)
    return col + (255,)


def paint_body_p2(face, lx, ly, fw, fh, col):
    # червоні й сині візерунки по подолу та на грудях
    if face in ("front", "back"):
        cx = fw // 2
        # ромб на грудях
        dx = abs(lx - (cx - 0.5))
        dy = abs(ly - 7)
        if face == "front" and dx + dy <= 4.5 and ly >= 3 and ly <= 11:
            if dx + dy <= 1.5:
                return RED
            if dx + dy <= 3:
                return BLUE
            return RED_D if (lx + ly) % 2 else BLUE_D
        # зиґзаґ по подолу
        if ly >= 16:
            zz = (lx + (ly % 2)) % 4
            return (RED if zz < 2 else BLUE)
    if face in ("west", "east"):
        if ly >= 16:
            return RED if (lx + ly) % 4 < 2 else BLUE
        if ly in (4, 5):
            return BLUE if lx % 2 == 0 else RED
    sp = poison_speck(lx, ly, 8, 0.07)
    if sp:
        return sp
    # зелені патьоки зверху вниз
    if face in ("front", "back") and ly < 12 and Noise.h(lx, 0, 4, 77) > 0.82 and ly < 3 + int(Noise.h(lx, 1, 4, 77) * 9):
        return GREEN if ly % 3 else GREEN_D
    return col


def paint_limb(face, lx, ly, fw, fh, phase, kind, pname):
    col = hay_pixel(lx, ly, 41 if kind == "arm" else 51)
    if face in ("top", "bottom"):
        return shade(col, 0.9) + (255,)
    cuff_rows = (14, 15, 16) if kind == "arm" else (12, 13)
    if ly in cuff_rows:
        if phase == 1:
            col = ROPE if ly % 2 == 0 else ROPE_DARK
        else:
            col = RED if (lx + ly) % 4 < 2 else BLUE
    if kind == "leg" and ly >= 14:
        col = shade(ROPE, 0.8 if ly == 15 else 0.95)  # шнуровані "чоботи" з мотузок
    if phase == 2:
        sp = poison_speck(lx, ly, 12 if kind == "arm" else 13, 0.08)
        if sp:
            col = sp
        if kind == "arm" and ly < 6 and Noise.h(lx, 3, 3, 91) > 0.55:
            col = GREEN if ly % 2 else GREEN_D
    return col + (255,)


def paint_handle(face, lx, ly, fw, fh, phase):
    r = Noise.h(lx, ly, 1, 5)
    col = pick(WOOD, r)
    if phase == 2 and ly % 8 < 3:
        col = RED if (ly // 8) % 2 == 0 else BLUE
    return col + (255,)


def paint_blade(face, lx, ly, fw, fh, phase, c):
    if phase == 1:
        col = pick(STEEL, Noise.h(lx, ly, 2, 9))
        if face in ("top", "bottom") or ly == 0:
            col = STEEL[2]
        return col + (255,)
    # фаза 2: синьо-червона коса із зеленим сяйвом по лезу
    half = fh / 2
    col = BLUE if ly < half else RED
    if (lx + ly) % 5 == 0:
        col = BLUE_D if ly < half else RED_D
    if face in ("top", "bottom"):
        col = GREEN
    if lx == 0 or ly == fh - 1:
        col = GREEN if (lx + ly) % 2 else (190, 255, 120)
    return col + (255,)


# ====================================================================  MINION
def build_minion():
    return Model("minion", 64, 32, [
        Part("body", (0, 20, 0), cubes=[Cube(-5, -10, -5, 10, 10, 10, "block")]),
        Part("right_arm", (-6.5, 12, 0), cubes=[Cube(-1.5, 0, -1.5, 3, 8, 3, "mlimb")]),
        Part("left_arm", (6.5, 12, 0), cubes=[Cube(-1.5, 0, -1.5, 3, 8, 3, "mlimb")]),
        Part("right_leg", (-2.5, 20, 0), cubes=[Cube(-1.5, 0, -1.5, 3, 4, 3, "mlimb")]),
        Part("left_leg", (2.5, 20, 0), cubes=[Cube(-1.5, 0, -1.5, 3, 4, 3, "mlimb")]),
    ])


def paint_minion():
    m = build_minion()

    def painter(part, c, face, lx, ly, fw, fh):
        col = hay_pixel(lx, ly, 61)
        if c.style == "block":
            # як блок сіна: дві мотузяні смуги
            if face in ("front", "back", "west", "east"):
                if ly in (1, 2) or ly in (7, 8):
                    col = ROPE if ly in (1, 7) else ROPE_DARK
            if face == "front":
                # великі очі
                if ly in (3, 4, 5) and lx in (2, 3, 4, 6, 7, 8) and not (ly == 3 and lx in (4, 6)):
                    white = (250, 250, 240)
                    pupil = (30, 20, 10)
                    col = pupil if (ly in (4, 5) and lx in (3, 7)) else white
                if ly == 2 and lx in (2, 3, 7, 8):
                    col = (110, 66, 24)  # злі брови
                if ly == 7 and 3 <= lx <= 7:
                    col = (80, 50, 24)  # рот
            if face in ("top", "bottom"):
                col = shade(col, 0.92)
        else:
            if face in ("top", "bottom"):
                col = shade(col, 0.88)
            elif part.name.endswith("arm") and ly >= 6:
                col = ROPE
            elif part.name.endswith("leg") and ly >= 3:
                col = ROPE_DARK
        return col + (255,)

    return m.paint(painter)


# ====================================================================  STATUE
def build_statue():
    return Model("statue", 128, 64, [
        Part("base", (0, 24, 0), cubes=[
            Cube(-7, -2, -7, 14, 2, 14, "stone"),
            Cube(-4, -14, -2, 3, 12, 4, "sleg"),
            Cube(1, -14, -2, 3, 12, 4, "sleg")]),
        Part("torso", (0, 24, 0), cubes=[Cube(-5, -26, -3, 10, 12, 6, "storso")]),
        Part("arms", (0, 24, 0), cubes=[
            Cube(-9, -25, -2, 4, 11, 4, "sarm"),
            Cube(5, -25, -2, 4, 11, 4, "sarm"),
            Cube(-3, -22, -6, 6, 9, 4, "sheaf")]),
        Part("head", (0, 24, 0), cubes=[
            Cube(-4, -34, -4, 8, 8, 8, "shead"),
            Cube(-4, -39, -4, 8, 5, 8, "scrown"),
            Cube(-8, -35, -8, 16, 1, 16, "sbrim")]),
    ])


def paint_statue():
    m = build_statue()

    def painter(part, c, face, lx, ly, fw, fh):
        s = c.style
        gold = hay_pixel(lx, ly, 71)
        if s == "stone":
            r = Noise.h(lx, ly, 1, 3)
            base = (150, 120, 70) if r > 0.5 else (136, 106, 60)
            if lx % 4 == 0 or ly % 4 == 0:
                base = shade(base, 0.85)
            return base + (255,)
        if s == "shead":
            if face == "front":
                if ly in (3, 4) and lx in (2, 5):
                    return EYE + (255,)
                if ly == 6 and 2 <= lx <= 5:
                    return ROPE_DARK + (255,)
            return gold + (255,)
        if s == "scrown":
            return paint_crown(face, lx, min(ly, 5) + 1, fw, fh, 1)
        if s == "sbrim":
            return paint_brim(face, lx, ly, fw, fh, 1)
        if s == "storso":
            if face in ("front", "back", "east", "west") and ly in (8, 9):
                return (ROPE if ly == 8 else ROPE_DARK) + (255,)
            return gold + (255,)
        if s == "sheaf":
            if ly in (2, 3):
                return ROPE + (255,)
            return pick(HAY, Noise.h(lx, ly // 2, 4, 5)) + (255,)
        return gold + (255,)

    return m.paint(painter)


# ================================================================  HAT (armor)
def build_hat():
    return Model("hat", 64, 64, [
        Part("head", (0, 0, 0), cubes=[
            Cube(-8, -7, -8, 16, 1, 16, "hatbrim", grow=0.0),
            Cube(-4.5, -11, -4.5, 9, 5, 9, "hatcrown", grow=0.0)]),
    ])


def paint_hat():
    m = build_hat()

    def painter(part, c, face, lx, ly, fw, fh):
        if c.style == "hatbrim":
            return paint_brim(face, lx, ly, fw, fh, 1)
        return paint_crown(face, lx, min(ly, 7), fw, fh, 1)

    return m.paint(painter)


# =====================================================================  Java
def emit_java():
    g, mi, st, ha = build_guardian(), build_minion(), build_statue(), build_hat()
    java = f'''package com.example.examplemod.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * УВАГА: цей файл згенерований скриптом tools/gen_models.py.
 * Не редагуйте вручну - змініть tools/gen_models.py і запустіть його знову,
 * тоді модель і текстура завжди залишаться узгодженими.
 */
public final class GeneratedLayers {{
    private GeneratedLayers() {{}}

    public static LayerDefinition guardian() {{
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
{g.java_layer_body()}
        return LayerDefinition.create(mesh, {g.tex_w}, {g.tex_h});
    }}

    public static LayerDefinition minion() {{
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
{mi.java_layer_body()}
        return LayerDefinition.create(mesh, {mi.tex_w}, {mi.tex_h});
    }}

    public static LayerDefinition statue() {{
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
{st.java_layer_body()}
        return LayerDefinition.create(mesh, {st.tex_w}, {st.tex_h});
    }}

    /** Капелюх, який надягається на голову (модель шолома). */
    public static LayerDefinition hat() {{
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
{ha.java_layer_body()}
        return LayerDefinition.create(mesh, {ha.tex_w}, {ha.tex_h});
    }}
}}
'''
    os.makedirs(os.path.dirname(JAVA_OUT), exist_ok=True)
    with open(JAVA_OUT, "w", encoding="utf-8") as f:
        f.write(java)


def main():
    paint_guardian(1).save(os.path.join(TEX_ENTITY, "field_guardian_phase1.png"))
    paint_guardian(2).save(os.path.join(TEX_ENTITY, "field_guardian_phase2.png"))
    paint_minion().save(os.path.join(TEX_ENTITY, "hay_minion.png"))
    paint_statue().save(os.path.join(TEX_ENTITY, "wheat_statue.png"))
    hat_dir = os.path.join(ROOT, "src/main/resources/assets/fermebos/textures/models/armor")
    os.makedirs(hat_dir, exist_ok=True)
    paint_hat().save(os.path.join(hat_dir, "boss_hat_layer_1.png"))
    emit_java()
    print("models + textures generated")


if __name__ == "__main__":
    main()
