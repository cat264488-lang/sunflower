package com.example.examplemod.registry;

import com.example.examplemod.fermebos;
import com.example.examplemod.item.FieldGuardianHatItem;
import com.example.examplemod.item.FieldScytheItem;
import com.example.examplemod.item.GlintItem;
import com.example.examplemod.item.PoisonBreadItem;
import com.example.examplemod.item.WheatHoeItem;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(fermebos.MODID);

    // --- ключовий предмет
    public static final DeferredItem<Item> UKRAINIAN_WHEAT = ITEMS.register("ukrainian_wheat",
            () -> new GlintItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    // --- отруйна пшениця
    public static final DeferredItem<Item> POISON_WHEAT = ITEMS.registerSimpleItem("poison_wheat", new Item.Properties());
    public static final DeferredItem<Item> POISON_BREAD = ITEMS.register("poison_bread",
            () -> new PoisonBreadItem(new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(5).saturationMod(0.6F).build())));

    // --- пшеніт та броня
    public static final DeferredItem<Item> WHEATITE_INGOT = ITEMS.registerSimpleItem("wheatite_ingot", new Item.Properties());
    public static final DeferredItem<Item> WHEATITE_CHESTPLATE = ITEMS.register("wheatite_chestplate",
            () -> new ArmorItem(ModArmorMaterials.WHEATITE, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final DeferredItem<Item> WHEATITE_LEGGINGS = ITEMS.register("wheatite_leggings",
            () -> new ArmorItem(ModArmorMaterials.WHEATITE, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final DeferredItem<Item> WHEATITE_BOOTS = ITEMS.register("wheatite_boots",
            () -> new ArmorItem(ModArmorMaterials.WHEATITE, ArmorItem.Type.BOOTS, new Item.Properties()));

    // --- трофеї боса
    public static final DeferredItem<Item> FIELD_SCYTHE = ITEMS.register("field_scythe",
            () -> new FieldScytheItem(new Item.Properties()));
    public static final DeferredItem<Item> FIELD_GUARDIAN_HAT = ITEMS.register("field_guardian_hat",
            () -> new FieldGuardianHatItem(new Item.Properties().rarity(Rarity.EPIC)));

    // --- інструмент
    public static final DeferredItem<Item> WHEAT_HOE = ITEMS.register("wheat_hoe",
            () -> new WheatHoeItem(new Item.Properties().durability(900)));

    // --- снаряди боса (в інвентарі не з'являються, потрібні для моделей)
    public static final DeferredItem<Item> HAY_SHEAF = ITEMS.registerSimpleItem("hay_sheaf", new Item.Properties());
    public static final DeferredItem<Item> POISON_HAY_SHEAF = ITEMS.registerSimpleItem("poison_hay_sheaf", new Item.Properties());

    // --- статуя та яйця виклику
    public static final DeferredItem<BlockItem> WHEAT_STATUE = ITEMS.registerSimpleBlockItem("wheat_statue", ModBlocks.WHEAT_STATUE);

    public static final DeferredItem<DeferredSpawnEggItem> FIELD_GUARDIAN_SPAWN_EGG = ITEMS.register("field_guardian_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.FIELD_GUARDIAN, 0xE8B923, 0x2E7D32, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HAY_MINION_SPAWN_EGG = ITEMS.register("hay_minion_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.HAY_MINION, 0xD9A92B, 0x7A5230, new Item.Properties()));

    private ModItems() {}
}
