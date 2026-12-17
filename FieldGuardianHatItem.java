package com.example.examplemod.item;

import java.util.function.Consumer;

import com.example.examplemod.client.model.HatModel;
import com.example.examplemod.client.model.ModModelLayers;
import com.example.examplemod.registry.ModArmorMaterials;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Капелюх боса: захист як у алмазного шолома, постійне нічне бачення (див. event/CommonEvents). */
public class FieldGuardianHatItem extends ArmorItem {
    public FieldGuardianHatItem(Properties properties) {
        super(ModArmorMaterials.BOSS_HAT, Type.HELMET, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private HatModel model;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack,
                                                         EquipmentSlot slot, HumanoidModel<?> original) {
                if (model == null) {
                    model = new HatModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModModelLayers.HAT));
                }
                return model;
            }
        });
    }
}
