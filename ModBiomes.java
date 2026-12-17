package com.example.examplemod.world;

import com.example.examplemod.fermebos;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

public final class ModBiomes {
    /** Біом "Пшеничні поля" (data/fermebos/worldgen/biome/wheat_fields.json). */
    public static final ResourceKey<Biome> WHEAT_FIELDS =
            ResourceKey.create(Registries.BIOME, new ResourceLocation(fermebos.MODID, "wheat_fields"));

    private ModBiomes() {}
}
