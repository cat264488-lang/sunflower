package com.example.examplemod.registry;

import com.example.examplemod.fermebos;
import com.example.examplemod.world.WheatFieldFeature;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, fermebos.MODID);

    public static final DeferredHolder<Feature<?>, WheatFieldFeature> WHEAT_FIELD =
            FEATURES.register("wheat_field", () -> new WheatFieldFeature(NoneFeatureConfiguration.CODEC));

    private ModFeatures() {}
}
