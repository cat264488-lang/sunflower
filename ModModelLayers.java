package com.example.examplemod.client.model;

import com.example.examplemod.fermebos;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

public final class ModModelLayers {
    public static final ModelLayerLocation GUARDIAN = layer("field_guardian");
    public static final ModelLayerLocation MINION = layer("hay_minion");
    public static final ModelLayerLocation STATUE = layer("wheat_statue");
    public static final ModelLayerLocation HAT = layer("field_guardian_hat");

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(new ResourceLocation(fermebos.MODID, name), "main");
    }

    private ModModelLayers() {}
}
