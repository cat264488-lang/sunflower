package com.example.examplemod.client.model;

import com.example.examplemod.entity.HayMinion;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class HayMinionModel extends EntityModel<HayMinion> {
    private final ModelPart root;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public HayMinionModel(ModelPart root) {
        this.root = root;
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    @Override
    public void setupAnim(HayMinion entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.rightLeg.xRot = Mth.cos(limbSwing * 0.8F) * 1.4F * limbSwingAmount;
        this.leftLeg.xRot = Mth.cos(limbSwing * 0.8F + (float) Math.PI) * 1.4F * limbSwingAmount;
        // руки витягнуті вперед, як у зомбі
        float bob = Mth.sin(ageInTicks * 0.15F) * 0.05F;
        this.rightArm.xRot = -1.45F + bob + Mth.cos(limbSwing * 0.8F) * 0.3F * limbSwingAmount;
        this.leftArm.xRot = -1.45F - bob - Mth.cos(limbSwing * 0.8F) * 0.3F * limbSwingAmount;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
