package com.example.examplemod.client.model;

import com.example.examplemod.entity.FieldGuardian;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Модель боса. Коса завжди висить на спині; під час удару вона перекидається вперед через плече
 * і після атаки повертається на місце. У переході у 2 фазу капелюх підлітає, крутиться й повертається.
 */
public class FieldGuardianModel extends EntityModel<FieldGuardian> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart hat;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart scythe;

    public FieldGuardianModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.hat = root.getChild("hat");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.scythe = root.getChild("scythe");
    }

    private static float ease(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return 1.0F - (1.0F - x) * (1.0F - x) * (1.0F - x);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    @Override
    public void setupAnim(FieldGuardian e, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);

        float partial = ageInTicks - e.tickCount;
        float t = e.stateTicks + partial;
        int state = e.getState();

        // ходьба
        float walk = Mth.cos(limbSwing * 0.6F);
        this.rightLeg.xRot = walk * 1.1F * limbSwingAmount;
        this.leftLeg.xRot = -walk * 1.1F * limbSwingAmount;
        this.rightArm.xRot = -walk * 0.5F * limbSwingAmount;
        this.leftArm.xRot = walk * 0.5F * limbSwingAmount;
        this.scythe.zRot = walk * 0.05F * limbSwingAmount;

        // дихання
        float breath = Mth.sin(ageInTicks * 0.1F) * 0.03F;
        this.rightArm.zRot += 0.05F + breath;
        this.leftArm.zRot -= 0.05F + breath;

        // голова
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.8F;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD * 0.8F;

        switch (state) {
            case FieldGuardian.ST_SCYTHE: {
                if (t < FieldGuardian.SCYTHE_HIT_TICK) {
                    float p = ease(t / FieldGuardian.SCYTHE_HIT_TICK);
                    this.scythe.xRot = lerp(0.0F, -0.6F, p);          // замах назад
                    this.rightArm.xRot = lerp(0.0F, -2.6F, p);
                    this.leftArm.xRot = lerp(0.0F, -2.4F, p);
                    this.body.xRot = lerp(0.0F, -0.15F, p);
                } else {
                    float q = ease((t - FieldGuardian.SCYTHE_HIT_TICK) / 8.0F);
                    this.scythe.xRot = lerp(-0.6F, 2.5F, q);          // удар уперед через плече
                    this.rightArm.xRot = lerp(-2.6F, -1.0F, q);
                    this.leftArm.xRot = lerp(-2.4F, -0.9F, q);
                    this.body.xRot = lerp(-0.15F, 0.3F, q);
                }
                break;
            }
            case FieldGuardian.ST_THROW: {
                if (t < FieldGuardian.THROW_RELEASE_TICK) {
                    float p = ease(t / FieldGuardian.THROW_RELEASE_TICK);
                    this.rightArm.xRot = lerp(0.0F, -3.0F, p);
                    this.leftArm.xRot = lerp(0.0F, -2.2F, p);
                    this.body.xRot = lerp(0.0F, -0.2F, p);
                } else {
                    float q = ease((t - FieldGuardian.THROW_RELEASE_TICK) / 6.0F);
                    this.rightArm.xRot = lerp(-3.0F, -1.1F, q);
                    this.leftArm.xRot = lerp(-2.2F, -1.0F, q);
                    this.body.xRot = lerp(-0.2F, 0.25F, q);
                }
                break;
            }
            case FieldGuardian.ST_SUMMON: {
                float p = ease(t / 12.0F);
                this.rightArm.xRot = lerp(0.0F, -3.0F, p);
                this.leftArm.xRot = lerp(0.0F, -3.0F, p);
                this.rightArm.zRot = lerp(0.05F, 0.45F, p) + Mth.sin(ageInTicks * 0.6F) * 0.1F;
                this.leftArm.zRot = -lerp(0.05F, 0.45F, p) - Mth.sin(ageInTicks * 0.6F) * 0.1F;
                this.head.xRot -= 0.25F * p;
                break;
            }
            case FieldGuardian.ST_RECOVER: {
                // виснаження: схилений, руки безвольно звисають
                float p = ease(t / 10.0F);
                this.body.xRot = 0.22F * p;
                this.head.xRot += 0.45F * p;
                if (e.prevState == FieldGuardian.ST_SCYTHE) {
                    float back = ease(t / 25.0F);
                    this.scythe.xRot = lerp(2.5F, 0.0F, back);       // коса повертається на спину
                }
                break;
            }
            case FieldGuardian.ST_TRANSITION: {
                // тремтіння з піднятими руками; капелюх підлітає, крутиться, повертається
                float shake = Mth.sin(ageInTicks * 1.4F) * 0.08F;
                this.rightArm.xRot = -2.9F + shake;
                this.leftArm.xRot = -2.9F - shake;
                this.rightArm.zRot = 0.3F;
                this.leftArm.zRot = -0.3F;
                this.head.xRot -= 0.35F;
                if (t < 60.0F) {
                    float lift = Mth.sin(Mth.PI * (t / 60.0F));
                    this.hat.y -= 42.0F * lift;
                    this.hat.yRot = t * 0.9F;
                    this.hat.zRot = Mth.sin(t * 0.3F) * 0.35F * lift;
                    this.hat.xRot = Mth.cos(t * 0.27F) * 0.3F * lift;
                } else {
                    this.hat.yRot = head.yRot;
                }
                break;
            }
            default:
                break;
        }

        if (state != FieldGuardian.ST_TRANSITION || t >= 60.0F) {
            // капелюх сидить на голові
            this.hat.yRot = this.head.yRot;
            this.hat.xRot = this.head.xRot;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
