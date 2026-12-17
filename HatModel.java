package com.example.examplemod.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;

/** Модель капелюха боса, що надягається на голову (широкі криси + тулія). */
public class HatModel extends HumanoidModel<LivingEntity> {
    public HatModel(ModelPart root) {
        super(root);
    }
}
