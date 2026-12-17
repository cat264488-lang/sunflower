package com.example.examplemod.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** Шкода з часом: 1 од. шкоди щосекунди (на відміну від звичайного отруєння може вбити). */
public class WheatBlightEffect extends MobEffect {
    public WheatBlightEffect() {
        super(MobEffectCategory.HARMFUL, 0x5E9E2C);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        entity.hurt(entity.damageSources().magic(), 1.0F);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }
}
