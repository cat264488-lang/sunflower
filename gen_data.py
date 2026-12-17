#!/usr/bin/env python3
"""Генерує JSON-ресурси мода: моделі, blockstate, рецепти, loot-таблиці, біом, структури, переклади."""
import json
import os

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
RES = os.path.join(ROOT, "src/main/resources")
ASSETS = os.path.join(RES, "assets/fermebos")
DATA = os.path.join(RES, "data/fermebos")
MC = os.path.join(RES, "data/minecraft")
M = "fermebos"


def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)
        f.write("\n")


# ============================================================ МОДЕЛІ ПРЕДМЕТІВ
def item_models():
    gen = ["ukrainian_wheat", "poison_wheat", "poison_bread", "wheatite_ingot", "wheatite_chestplate",
           "wheatite_leggings", "wheatite_boots", "field_guardian_hat", "hay_sheaf", "poison_hay_sheaf",
           "wheat_statue"]
    for n in gen:
        w(f"{ASSETS}/models/item/{n}.json",
          {"parent": "minecraft:item/generated", "textures": {"layer0": f"{M}:item/{n}"}})
    for n in ("wheat_hoe", "field_scythe_poison"):
        w(f"{ASSETS}/models/item/{n}.json",
          {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{M}:item/{n}"}})
    # коса: дві форми через предикат fermebos:poison (його реєструє ClientModEvents)
    w(f"{ASSETS}/models/item/field_scythe.json", {
        "parent": "minecraft:item/handheld",
        "textures": {"layer0": f"{M}:item/field_scythe"},
        "overrides": [{"predicate": {f"{M}:poison": 1.0}, "model": f"{M}:item/field_scythe_poison"}],
    })
    for n in ("field_guardian_spawn_egg", "hay_minion_spawn_egg"):
        w(f"{ASSETS}/models/item/{n}.json", {"parent": "minecraft:item/template_spawn_egg"})
    # блок статуї: модель потрібна лише для часток при руйнуванні (малює BlockEntityRenderer)
    w(f"{ASSETS}/blockstates/wheat_statue.json", {"variants": {"": {"model": f"{M}:block/wheat_statue"}}})
    w(f"{ASSETS}/models/block/wheat_statue.json", {"textures": {"particle": "minecraft:block/hay_block_side"}})


# ================================================================== ПЕРЕКЛАДИ
UK = {
    "itemGroup.fermebos": "Українська пшениця",
    "item.fermebos.ukrainian_wheat": "Українська пшениця",
    "item.fermebos.poison_wheat": "Отруйна пшениця",
    "item.fermebos.poison_bread": "Отруйний хліб",
    "item.fermebos.wheatite_ingot": "Злиток пшеніту",
    "item.fermebos.wheatite_chestplate": "Пшенітовий нагрудник",
    "item.fermebos.wheatite_leggings": "Пшенітові штани",
    "item.fermebos.wheatite_boots": "Пшенітові чоботи",
    "item.fermebos.field_scythe": "Коса Охоронця",
    "item.fermebos.field_guardian_hat": "Капелюх Охоронця поля",
    "item.fermebos.wheat_hoe": "Пшенична матига",
    "item.fermebos.hay_sheaf": "Сніп сіна",
    "item.fermebos.poison_hay_sheaf": "Отруйний сніп",
    "item.fermebos.field_guardian_spawn_egg": "Яйце виклику Охоронця поля",
    "item.fermebos.hay_minion_spawn_egg": "Яйце виклику сінного помічника",
    "block.fermebos.wheat_statue": "Статуя з пшениці",
    "entity.fermebos.field_guardian": "Охоронець поля",
    "entity.fermebos.hay_minion": "Сінний помічник",
    "entity.fermebos.hay_bale": "Сніп сіна",
    "entity.fermebos.poison_zone": "Отруйна зона",
    "entity.fermebos.summon_ritual": "Ритуал виклику",
    "effect.fermebos.wheat_blight": "Отруйна пшениця",
    "biome.fermebos.wheat_fields": "Пшеничні поля",
    "key.categories.fermebos": "Українська пшениця",
    "key.fermebos.toggle_scythe": "Змінити форму коси",
    "message.fermebos.statue_needs_wheat": "Статуя чекає на Українську пшеницю...",
    "message.fermebos.statue_used": "Статуя мовчить: Охоронець уже викликаний.",
    "message.fermebos.scythe_normal": "Коса: звичайна форма",
    "message.fermebos.scythe_poison": "Коса: отруйна форма",
    "tooltip.fermebos.scythe.normal": "Звичайна форма: 5 шкоди",
    "tooltip.fermebos.scythe.poison": "Отруйна форма: 7 шкоди + отруєння 3 с",
    "tooltip.fermebos.scythe.toggle": "Shift + R - змінити форму",
    "tooltip.fermebos.scythe.special": "Утримуйте ПКМ 2 с і відпустіть - широкий удар",
}
EN = {
    "itemGroup.fermebos": "Ukrainian Wheat",
    "item.fermebos.ukrainian_wheat": "Ukrainian Wheat",
    "item.fermebos.poison_wheat": "Poisonous Wheat",
    "item.fermebos.poison_bread": "Poisonous Bread",
    "item.fermebos.wheatite_ingot": "Wheatite Ingot",
    "item.fermebos.wheatite_chestplate": "Wheatite Chestplate",
    "item.fermebos.wheatite_leggings": "Wheatite Leggings",
    "item.fermebos.wheatite_boots": "Wheatite Boots",
    "item.fermebos.field_scythe": "Guardian's Scythe",
    "item.fermebos.field_guardian_hat": "Field Guardian's Hat",
    "item.fermebos.wheat_hoe": "Wheat Hoe",
    "item.fermebos.hay_sheaf": "Hay Sheaf",
    "item.fermebos.poison_hay_sheaf": "Poisonous Sheaf",
    "item.fermebos.field_guardian_spawn_egg": "Field Guardian Spawn Egg",
    "item.fermebos.hay_minion_spawn_egg": "Hay Minion Spawn Egg",
    "block.fermebos.wheat_statue": "Wheat Statue",
    "entity.fermebos.field_guardian": "Field Guardian",
    "entity.fermebos.hay_minion": "Hay Minion",
    "entity.fermebos.hay_bale": "Hay Sheaf",
    "entity.fermebos.poison_zone": "Poison Zone",
    "entity.fermebos.summon_ritual": "Summoning Ritual",
    "effect.fermebos.wheat_blight": "Wheat Blight",
    "biome.fermebos.wheat_fields": "Wheat Fields",
    "key.categories.fermebos": "Ukrainian Wheat",
    "key.fermebos.toggle_scythe": "Toggle Scythe Form",
    "message.fermebos.statue_needs_wheat": "The statue awaits the Ukrainian Wheat...",
    "message.fermebos.statue_used": "The statue is silent: the Guardian was already summoned.",
    "message.fermebos.scythe_normal": "Scythe: normal form",
    "message.fermebos.scythe_poison": "Scythe: poison form",
    "tooltip.fermebos.scythe.normal": "Normal form: 5 damage",
    "tooltip.fermebos.scythe.poison": "Poison form: 7 damage + Poison 3s",
    "tooltip.fermebos.scythe.toggle": "Shift + R - toggle form",
    "tooltip.fermebos.scythe.special": "Hold right mouse 2s and release - wide sweep",
}


def lang():
    w(f"{ASSETS}/lang/uk_ua.json", UK)
    w(f"{ASSETS}/lang/en_us.json", EN)


# ================================================================== РЕЦЕПТИ
def recipes():
    def shaped(name, pattern, key, result):
        w(f"{DATA}/recipes/{name}.json", {
            "type": "minecraft:crafting_shaped", "category": "equipment",
            "pattern": pattern, "key": key, "result": {"item": f"{M}:{result}"}})

    hay = {"item": "minecraft:hay_block"}
    ing = {"item": f"{M}:wheatite_ingot"}
    # звичайна форма рецептів броні; замість алмазів - блоки сіна; у центрі - злиток пшеніту
    shaped("wheatite_chestplate", ["H H", "HWH", "HHH"], {"H": hay, "W": ing}, "wheatite_chestplate")
    shaped("wheatite_leggings", ["HHH", "HWH", "H H"], {"H": hay, "W": ing}, "wheatite_leggings")
    shaped("wheatite_boots", ["H H", "HWH"], {"H": hay, "W": ing}, "wheatite_boots")
    shaped("wheat_hoe", ["HIH", " S ", " S "],
           {"H": hay, "I": {"item": "minecraft:iron_ingot"}, "S": {"item": "minecraft:stick"}}, "wheat_hoe")
    w(f"{DATA}/recipes/poison_bread.json", {
        "type": "minecraft:crafting_shaped", "category": "food",
        "pattern": ["PPP"], "key": {"P": {"item": f"{M}:poison_wheat"}},
        "result": {"item": f"{M}:poison_bread"}})


# ============================================================ LOOT-ТАБЛИЦІ
def loot():
    # бос: ГАРАНТОВАНО рівно 3 злитки пшеніту (без впливу Looting), коса, капелюх
    def entry(item, count=None):
        e = {"type": "minecraft:item", "name": f"{M}:{item}"}
        if count is not None:
            e["functions"] = [{"function": "minecraft:set_count", "count": count}]
        return e

    w(f"{DATA}/loot_tables/entities/field_guardian.json", {
        "type": "minecraft:entity",
        "pools": [
            {"rolls": 1, "bonus_rolls": 0.0, "entries": [entry("wheatite_ingot", 3)]},
            {"rolls": 1, "bonus_rolls": 0.0, "entries": [entry("field_scythe")]},
            {"rolls": 1, "bonus_rolls": 0.0, "entries": [entry("field_guardian_hat")]},
        ]})
    w(f"{DATA}/loot_tables/blocks/wheat_statue.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "bonus_rolls": 0.0,
                   "conditions": [{"condition": "minecraft:survives_explosion"}],
                   "entries": [{"type": "minecraft:item", "name": f"{M}:wheat_statue"}]}]})
    # скриня в центрі комори: Українська пшениця
    w(f"{DATA}/loot_tables/chests/barn_center.json", {
        "type": "minecraft:chest",
        "pools": [{"rolls": 1, "bonus_rolls": 0.0, "entries": [entry("ukrainian_wheat")]}]})
    # комора: гарантована матига + їжа та сіно
    w(f"{DATA}/loot_tables/chests/barn_storage.json", {
        "type": "minecraft:chest",
        "pools": [
            {"rolls": 1, "bonus_rolls": 0.0, "entries": [entry("wheat_hoe")]},
            {"rolls": {"min": 3, "max": 5}, "bonus_rolls": 0.0, "entries": [
                {"type": "minecraft:item", "name": "minecraft:wheat", "weight": 8,
                 "functions": [{"function": "minecraft:set_count", "count": {"min": 3, "max": 9}}]},
                {"type": "minecraft:item", "name": "minecraft:bread", "weight": 5,
                 "functions": [{"function": "minecraft:set_count", "count": {"min": 1, "max": 4}}]},
                {"type": "minecraft:item", "name": "minecraft:hay_block", "weight": 4,
                 "functions": [{"function": "minecraft:set_count", "count": {"min": 1, "max": 3}}]},
                {"type": "minecraft:item", "name": "minecraft:wheat_seeds", "weight": 6,
                 "functions": [{"function": "minecraft:set_count", "count": {"min": 4, "max": 12}}]},
                {"type": "minecraft:item", "name": "minecraft:iron_ingot", "weight": 2,
                 "functions": [{"function": "minecraft:set_count", "count": {"min": 1, "max": 3}}]}]}]})
    # ПЕРЕВИЗНАЧЕННЯ ванільної пшениці: 10% шанс, що зібраний стиглий колосок буде отруйним.
    mature = [{"condition": "minecraft:block_state_property", "block": "minecraft:wheat", "properties": {"age": "7"}}]
    w(f"{MC}/loot_tables/blocks/wheat.json", {
        "type": "minecraft:block",
        "pools": [
            {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{
                "type": "minecraft:alternatives", "children": [
                    {"type": "minecraft:item", "name": f"{M}:poison_wheat",
                     "conditions": mature + [{"condition": "minecraft:random_chance", "chance": 0.1}]},
                    {"type": "minecraft:item", "name": "minecraft:wheat", "conditions": mature},
                    {"type": "minecraft:item", "name": "minecraft:wheat_seeds"}]}]},
            {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": mature, "entries": [{
                "type": "minecraft:item", "name": "minecraft:wheat_seeds",
                "functions": [{"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune",
                               "formula": "minecraft:binomial_with_bonus_count",
                               "parameters": {"extra": 3, "probability": 0.5714286}}]}]}],
        "random_sequence": "minecraft:blocks/wheat"})


# ===================================================================== БІОМ
def worldgen():
    sp = lambda t, wt, a, b: {"type": f"minecraft:{t}", "weight": wt, "minCount": a, "maxCount": b}
    features = [
        [],                                                              # 0 raw generation
        ["minecraft:lake_lava_underground", "minecraft:lake_lava_surface"],  # 1 lakes
        ["minecraft:amethyst_geode"],                                    # 2 local modifications
        ["minecraft:monster_room", "minecraft:monster_room_deep"],       # 3 underground structures
        [],                                                              # 4 surface structures
        [],                                                              # 5 strongholds
        [f"minecraft:ore_{o}" for o in (                                 # 6 underground ores
            "dirt", "gravel", "granite_upper", "granite_lower", "diorite_upper", "diorite_lower",
            "andesite_upper", "andesite_lower", "tuff", "coal_upper", "coal_lower", "iron_upper",
            "iron_middle", "iron_small", "gold", "gold_lower", "redstone", "redstone_lower", "diamond",
            "diamond_large", "diamond_buried", "lapis", "lapis_buried", "copper")]
        + ["minecraft:disk_sand", "minecraft:disk_clay", "minecraft:disk_gravel"],
        [],                                                              # 7 underground decoration
        ["minecraft:spring_water", "minecraft:spring_lava"],             # 8 fluid springs
        [f"{M}:wheat_field", "minecraft:trees_plains", "minecraft:flower_plains",   # 9 vegetal decoration
         "minecraft:patch_grass_plain", "minecraft:brown_mushroom_normal", "minecraft:red_mushroom_normal",
         "minecraft:patch_sugar_cane", "minecraft:patch_pumpkin"],
        ["minecraft:freeze_top_layer"],                                  # 10 top layer modification
    ]
    # Ряд 8: у ванілі spring_* у кроці FLUID_SPRINGS (8)
    w(f"{DATA}/worldgen/biome/wheat_fields.json", {
        "has_precipitation": True,
        "temperature": 0.8,
        "downfall": 0.4,
        "creature_spawn_probability": 0.12,
        "effects": {
            "sky_color": 7907327,
            "fog_color": 12638463,
            "water_color": 4159204,
            "water_fog_color": 329011,
            "grass_color": 11649082,
            "mood_sound": {"sound": "minecraft:ambient.cave", "tick_delay": 6000,
                           "block_search_extent": 8, "offset": 2.0},
        },
        "spawners": {
            "monster": [sp("spider", 100, 4, 4), sp("zombie", 95, 4, 4), sp("zombie_villager", 5, 1, 1),
                        sp("skeleton", 100, 4, 4), sp("creeper", 100, 4, 4), sp("slime", 100, 4, 4),
                        sp("enderman", 10, 1, 4), sp("witch", 5, 1, 1)],
            "creature": [sp("sheep", 12, 4, 4), sp("pig", 10, 4, 4), sp("chicken", 10, 4, 4),
                         sp("cow", 8, 4, 4), sp("horse", 5, 2, 6), sp("donkey", 1, 1, 3)],
            "ambient": [sp("bat", 10, 8, 8)],
            "axolotls": [], "underground_water_creature": [sp("glow_squid", 10, 4, 6)],
            "water_creature": [sp("squid", 1, 1, 4)], "water_ambient": [], "misc": [],
        },
        "spawn_costs": {},
        "carvers": {"air": ["minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon"]},
        "features": features,
    })
    w(f"{DATA}/worldgen/configured_feature/wheat_field.json", {"type": f"{M}:wheat_field", "config": {}})
    w(f"{DATA}/worldgen/placed_feature/wheat_field.json", {
        "feature": f"{M}:wheat_field",
        "placement": [{"type": "minecraft:in_square"}, {"type": "minecraft:biome"}]})

    # --- світові пресети: підключають обгортку біомів до Overworld
    def preset(settings):
        return {"dimensions": {
            "minecraft:overworld": {"type": "minecraft:overworld", "generator": {
                "type": "minecraft:noise", "settings": settings,
                "biome_source": {"type": f"{M}:wheat_overlay",
                                 "parent": {"type": "minecraft:multi_noise", "preset": "minecraft:overworld"},
                                 "biome": f"{M}:wheat_fields"}}},
            "minecraft:the_nether": {"type": "minecraft:the_nether", "generator": {
                "type": "minecraft:noise", "settings": "minecraft:nether",
                "biome_source": {"type": "minecraft:multi_noise", "preset": "minecraft:nether"}}},
            "minecraft:the_end": {"type": "minecraft:the_end", "generator": {
                "type": "minecraft:noise", "settings": "minecraft:end",
                "biome_source": {"type": "minecraft:the_end"}}}}}

    w(f"{MC}/worldgen/world_preset/normal.json", preset("minecraft:overworld"))
    w(f"{MC}/worldgen/world_preset/large_biomes.json", preset("minecraft:large_biomes"))
    w(f"{MC}/worldgen/world_preset/amplified.json", preset("minecraft:amplified"))

    # --- теги біомів
    def tag(path, values):
        w(f"{path}.json", {"replace": False, "values": values})

    tag(f"{MC}/tags/worldgen/biome/is_overworld", [f"{M}:wheat_fields"])
    tag(f"{MC}/tags/worldgen/biome/has_structure/mineshaft", [f"{M}:wheat_fields"])
    tag(f"{MC}/tags/worldgen/biome/has_structure/ruined_portal_standard", [f"{M}:wheat_fields"])
    tag(f"{MC}/tags/worldgen/biome/has_structure/village_plains", [f"{M}:wheat_fields"])
    tag(f"{DATA}/tags/worldgen/biome/has_structure/wheat_barn", [f"{M}:wheat_fields"])

    # --- комора (jigsaw із одним елементом = NBT-шаблон на ~5x5 чанків)
    w(f"{DATA}/worldgen/structure/wheat_barn.json", {
        "type": "minecraft:jigsaw",
        "biomes": f"#{M}:has_structure/wheat_barn",
        "step": "surface_structures",
        "spawn_overrides": {},
        "terrain_adaptation": "beard_thin",
        "start_pool": f"{M}:barn/start",
        "size": 1,
        "start_height": {"absolute": -6},
        "project_start_to_heightmap": "WORLD_SURFACE_WG",
        "max_distance_from_center": 80,
        "use_expansion_hack": False})
    w(f"{DATA}/worldgen/template_pool/barn/start.json", {
        "fallback": "minecraft:empty",
        "elements": [{"weight": 1, "element": {
            "element_type": "minecraft:single_pool_element",
            "location": f"{M}:wheat_barn",
            "processors": "minecraft:empty",
            "projection": "rigid"}}]})
    w(f"{DATA}/worldgen/structure_set/wheat_barn.json", {
        "structures": [{"structure": f"{M}:wheat_barn", "weight": 1}],
        "placement": {"type": "minecraft:random_spread", "spacing": 10, "separation": 6, "salt": 1847293651}})


def main():
    item_models()
    lang()
    recipes()
    loot()
    worldgen()
    print("data generated")


if __name__ == "__main__":
    main()
