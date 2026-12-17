package com.example.examplemod.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * УВАГА: цей файл згенерований скриптом tools/gen_models.py.
 * Не редагуйте вручну - змініть tools/gen_models.py і запустіть його знову,
 * тоді модель і текстура завжди залишаться узгодженими.
 */
public final class GeneratedLayers {
    private GeneratedLayers() {}

    public static LayerDefinition guardian() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 68).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F),
                PartPose.offset(0.0F, -12.0F, 0.0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(0, 46).addBox(-10.0F, -1.0F, -10.0F, 20.0F, 2.0F, 20.0F)
                .texOffs(40, 68).addBox(-5.0F, -8.0F, -5.0F, 10.0F, 8.0F, 10.0F),
                PartPose.offset(0.0F, -21.0F, 0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-8.0F, -20.0F, -4.5F, 16.0F, 20.0F, 9.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(58, 0).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 18.0F, 5.0F),
                PartPose.offset(-10.5F, -10.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(78, 0).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 18.0F, 5.0F),
                PartPose.offset(10.5F, -10.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(80, 46).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 16.0F, 6.0F),
                PartPose.offset(-4.0F, 8.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(104, 46).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 16.0F, 6.0F),
                PartPose.offset(4.0F, 8.0F, 0.0F));
        root.addOrReplaceChild("scythe", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -22.0F, -1.0F, 2.0F, 44.0F, 2.0F)
                .texOffs(90, 68).addBox(-1.0F, -26.0F, -1.0F, 10.0F, 3.0F, 2.0F)
                .texOffs(114, 68).addBox(8.0F, -24.0F, -1.0F, 5.0F, 3.0F, 2.0F)
                .texOffs(80, 68).addBox(12.0F, -21.0F, -1.0F, 3.0F, 4.0F, 2.0F),
                PartPose.offset(-5.0F, -8.0F, 6.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition minion() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F),
                PartPose.offset(0.0F, 20.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-6.5F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(6.5F, 12.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F),
                PartPose.offset(-2.5F, 20.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(12, 20).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F),
                PartPose.offset(2.5F, 20.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition statue() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("base", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-7.0F, -2.0F, -7.0F, 14.0F, 2.0F, 14.0F)
                .texOffs(56, 18).addBox(-4.0F, -14.0F, -2.0F, 3.0F, 12.0F, 4.0F)
                .texOffs(70, 18).addBox(1.0F, -14.0F, -2.0F, 3.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        root.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -26.0F, -3.0F, 10.0F, 12.0F, 6.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        root.addOrReplaceChild("arms", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-9.0F, -25.0F, -2.0F, 4.0F, 11.0F, 4.0F)
                .texOffs(16, 34).addBox(5.0F, -25.0F, -2.0F, 4.0F, 11.0F, 4.0F)
                .texOffs(32, 34).addBox(-3.0F, -22.0F, -6.0F, 6.0F, 9.0F, 4.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(84, 18).addBox(-4.0F, -34.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(52, 34).addBox(-4.0F, -39.0F, -4.0F, 8.0F, 5.0F, 8.0F)
                .texOffs(32, 0).addBox(-8.0F, -35.0F, -8.0F, 16.0F, 1.0F, 16.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Капелюх, який надягається на голову (модель шолома). */
    public static LayerDefinition hat() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8.0F, -7.0F, -8.0F, 16.0F, 1.0F, 16.0F)
                .texOffs(0, 17).addBox(-4.5F, -11.0F, -4.5F, 9.0F, 5.0F, 9.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
