package com.example.examplemod.registry;

import com.example.examplemod.fermebos;
import com.example.examplemod.world.WheatOverlayBiomeSource;
import com.mojang.serialization.Codec;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.BiomeSource;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBiomeSources {
    public static final DeferredRegister<Codec<? extends BiomeSource>> BIOME_SOURCES =
            DeferredRegister.create(Registries.BIOME_SOURCE, fermebos.MODID);

    static {
        BIOME_SOURCES.register("wheat_overlay", () -> WheatOverlayBiomeSource.CODEC);
    }

    private ModBiomeSources() {}
}
