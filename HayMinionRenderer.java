package com.example.examplemod.client.render;

import com.example.examplemod.client.model.HayMinionModel;
import com.example.examplemod.client.model.ModModelLayers;
import com.example.examplemod.entity.HayMinion;
import com.example.examplemod.fermebos;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class HayMinionRenderer extends MobRenderer<HayMinion, HayMinionModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(fermebos.MODID, "textures/entity/hay_minion.png");

    public HayMinionRenderer(EntityRendererProvider.Context context) {
        super(context, new HayMinionModel(context.bakeLayer(ModModelLayers.MINION)), 0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(HayMinion entity) {
        return TEXTURE;
    }
}
