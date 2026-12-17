package com.example.examplemod.client.render;

import com.example.examplemod.client.model.ModModelLayers;
import com.example.examplemod.entity.SummonRitual;
import com.example.examplemod.fermebos;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** Малює 4 частини статуї, що розлітаються й злітаються (позиції - SummonRitual.fragmentOffset). */
public class SummonRitualRenderer extends EntityRenderer<SummonRitual> {
    public static final ResourceLocation TEXTURE = new ResourceLocation(fermebos.MODID, "textures/entity/wheat_statue.png");
    private static final float STATUE_SCALE = 0.8F;

    private final ModelPart[] parts;

    public SummonRitualRenderer(EntityRendererProvider.Context context) {
        super(context);
        ModelPart root = context.bakeLayer(ModModelLayers.STATUE);
        this.parts = new ModelPart[]{root.getChild("base"), root.getChild("torso"), root.getChild("arms"), root.getChild("head")};
    }

    @Override
    public ResourceLocation getTextureLocation(SummonRitual entity) {
        return TEXTURE;
    }

    @Override
    public void render(SummonRitual entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        float t = entity.tickCount + partialTick;
        if (t >= SummonRitual.FRAGMENTS_END) {
            return;
        }
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        float scale = STATUE_SCALE * SummonRitual.fragmentScale(t);
        for (int i = 0; i < parts.length; i++) {
            Vec3 o = SummonRitual.fragmentOffset(i, t);
            poseStack.pushPose();
            poseStack.translate(o.x, o.y, o.z);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entity.getYRot() + SummonRitual.fragmentSpin(i, t)));
            poseStack.scale(-scale, -scale, scale);
            poseStack.translate(0.0F, -1.501F, 0.0F);
            parts[i].render(poseStack, vc, 0xF000F0, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
        }
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }
}
