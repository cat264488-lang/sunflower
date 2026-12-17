package com.example.examplemod.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Предмет із постійним блиском зачарування (Українська пшениця). */
public class GlintItem extends Item {
    public GlintItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
