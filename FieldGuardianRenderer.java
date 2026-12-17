package com.example.examplemod.client.render;

import com.example.examplemod.client.model.FieldGuardianModel;
import com.example.examplemod.client.model.ModModelLayers;
import com.example.examplemod.entity.FieldGuardian;
import com.example.examplemod.fermebos;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class FieldGuardianRenderer extends MobRenderer<FieldGuardian, FieldGuardianModel> {
    private static final ResourceLocation PHASE1 = new ResourceLocation(fermebos.MODID, "textures/entity/field_guardian_phase1.png");
    private static final ResourceLocation PHASE2 = new ResourceLocation(fermebos.MODID, "textures/entity/field_guardian_phase2.png");

    public FieldGuardianRenderer(EntityRendererProvider.Context context) {
        super(context, new FieldGuardianModel(context.bakeLayer(ModModelLayers.GUARDIAN)), 1.2F);
    }

    @Override
    public ResourceLocation getTextureLocation(FieldGuardian entity) {
        return entity.getPhase() >= 2 ? PHASE2 : PHASE1;
    }

    @Override
    protected void scale(FieldGuardian entity, PoseStack poseStack, float partialTick) {
        if (entity.getState() == FieldGuardian.ST_SPAWN) {
            // бос "формується" з туману: росте від 25% до 100%
            float p = Mth.clamp((entity.stateTicks + partialTick) / FieldGuardian.SPAWN_TICKS, 0.0F, 1.0F);
            float s = 0.25F + 0.75F * (1.0F - (1.0F - p) * (1.0F - p));
            poseStack.scale(s, s, s);
        }
    }
}
