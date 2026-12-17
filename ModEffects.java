package com.example.examplemod.registry;

import com.example.examplemod.effect.WheatBlightEffect;
import com.example.examplemod.fermebos;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, fermebos.MODID);

    /** "Шкода з часом" від отруйної зони пшениці. */
    public static final DeferredHolder<MobEffect, WheatBlightEffect> WHEAT_BLIGHT =
            EFFECTS.register("wheat_blight", WheatBlightEffect::new);

    private ModEffects() {}
}
