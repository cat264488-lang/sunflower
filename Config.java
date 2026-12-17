package com.example.examplemod;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Налаштування мода (файл config/fermebos-common.toml). */
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue SPECIAL_COOLDOWN_SECONDS = BUILDER
            .comment("Перезарядка особливої атаки коси (секунди). За ТЗ: від 5 до 10.")
            .defineInRange("scytheSpecialCooldownSeconds", 8, 5, 10);

    public static final ModConfigSpec.DoubleValue SPECIAL_DAMAGE = BUILDER
            .comment("Шкода особливої (широкої) атаки коси у звичайній формі. В отруйній формі додається +2.")
            .defineInRange("scytheSpecialDamage", 9.0D, 1.0D, 100.0D);

    static final ModConfigSpec SPEC = BUILDER.build();
}
