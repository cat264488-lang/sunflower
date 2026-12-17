package com.example.examplemod.client.render;

import com.example.examplemod.block.WheatStatueBlock;
import com.example.examplemod.block.WheatStatueBlockEntity;
import com.example.examplemod.client.model.ModModelLayers;
import com.example.examplemod.registry.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/** Малює статую з пшениці. state 0 - вся фігура, 1 - нічого (бос викликаний), 2 - лише п'єдестал. */
public class WheatStatueRenderer implements BlockEntityRenderer<WheatStatueBlockEntity> {
    private static final float SCALE = 0.8F;
    private final ModelPart base;
    private final ModelPart torso;
    private final ModelPart arms;
    private final ModelPart head;

    public WheatStatueRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart root = context.bakeLayer(ModModelLayers.STATUE);
        this.base = root.getChild("base");
        this.torso = root.getChild("torso");
        this.arms = root.getChild("arms");
        this.head = root.getChild("head");
    }

    @Override
    public void render(WheatStatueBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState state = be.getBlockState();
        if (!state.is(ModBlocks.WHEAT_STATUE.get())) {
            return;
        }
        int st = state.getValue(WheatStatueBlock.STATE);
        if (st == 1) {
            return;
        }
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(SummonRitualRenderer.TEXTURE));
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.getValue(WheatStatueBlock.FACING).toYRot()));
        poseStack.scale(-SCALE, -SCALE, SCALE);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        base.render(poseStack, vc, packedLight, packedOverlay);
        if (st == 0) {
            torso.render(poseStack, vc, packedLight, packedOverlay);
            arms.render(poseStack, vc, packedLight, packedOverlay);
            head.render(poseStack, vc, packedLight, packedOverlay);
        }
        poseStack.popPose();
    }
}
