package com.example.examplemod.registry;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.Util;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/** Матеріали броні: Пшеніт (між залізом і алмазом) та капелюх боса (як алмазний шолом). */
public class ModArmorMaterials implements ArmorMaterial {
    private static final Map<ArmorItem.Type, Integer> BASE_DURABILITY = Util.make(new EnumMap<>(ArmorItem.Type.class), m -> {
        m.put(ArmorItem.Type.BOOTS, 13);
        m.put(ArmorItem.Type.LEGGINGS, 15);
        m.put(ArmorItem.Type.CHESTPLATE, 16);
        m.put(ArmorItem.Type.HELMET, 11);
    });

    /** Залізо: 2/6/5/2, міцність 0, множник 15. Алмаз: 3/8/6/3, міцність 2, множник 33. */
    public static final ModArmorMaterials WHEATITE = new ModArmorMaterials(
            "fermebos:wheatite", 25,
            Util.make(new EnumMap<>(ArmorItem.Type.class), m -> {
                m.put(ArmorItem.Type.BOOTS, 3);
                m.put(ArmorItem.Type.LEGGINGS, 5);
                m.put(ArmorItem.Type.CHESTPLATE, 7);
                m.put(ArmorItem.Type.HELMET, 2);
            }),
            12, SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.0F,
            () -> Ingredient.of(ModItems.WHEATITE_INGOT.get()));

    /** Капелюх боса - захист як у алмазного шолома (3, міцність 2, множник 33). */
    public static final ModArmorMaterials BOSS_HAT = new ModArmorMaterials(
            "fermebos:boss_hat", 33,
            Util.make(new EnumMap<>(ArmorItem.Type.class), m -> {
                m.put(ArmorItem.Type.BOOTS, 0);
                m.put(ArmorItem.Type.LEGGINGS, 0);
                m.put(ArmorItem.Type.CHESTPLATE, 0);
                m.put(ArmorItem.Type.HELMET, 3);
            }),
            10, SoundEvents.ARMOR_EQUIP_DIAMOND, 2.0F, 0.0F,
            () -> Ingredient.of(Items.HAY_BLOCK));

    private final String name;
    private final int durabilityMultiplier;
    private final Map<ArmorItem.Type, Integer> defense;
    private final int enchantability;
    private final SoundEvent equipSound;
    private final float toughness;
    private final float knockbackResistance;
    private final Supplier<Ingredient> repair;

    private ModArmorMaterials(String name, int durabilityMultiplier, Map<ArmorItem.Type, Integer> defense,
                              int enchantability, SoundEvent equipSound, float toughness,
                              float knockbackResistance, Supplier<Ingredient> repair) {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.defense = defense;
        this.enchantability = enchantability;
        this.equipSound = equipSound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
        this.repair = repair;
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return BASE_DURABILITY.get(type) * this.durabilityMultiplier;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return this.defense.get(type);
    }

    @Override
    public int getEnchantmentValue() {
        return this.enchantability;
    }

    @Override
    public SoundEvent getEquipSound() {
        return this.equipSound;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this.repair.get();
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public float getToughness() {
        return this.toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return this.knockbackResistance;
    }
}
