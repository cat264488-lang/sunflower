package com.example.examplemod.registry;

import com.example.examplemod.entity.FieldGuardian;
import com.example.examplemod.entity.HayBale;
import com.example.examplemod.entity.HayMinion;
import com.example.examplemod.entity.PoisonZone;
import com.example.examplemod.entity.SummonRitual;
import com.example.examplemod.fermebos;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, fermebos.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<FieldGuardian>> FIELD_GUARDIAN =
            ENTITY_TYPES.register("field_guardian", () -> EntityType.Builder
                    .of(FieldGuardian::new, MobCategory.MONSTER)
                    .sized(1.4F, 3.4F)
                    .clientTrackingRange(10)
                    .build("field_guardian"));

    public static final DeferredHolder<EntityType<?>, EntityType<HayMinion>> HAY_MINION =
            ENTITY_TYPES.register("hay_minion", () -> EntityType.Builder
                    .of(HayMinion::new, MobCategory.MONSTER)
                    .sized(0.7F, 0.95F)
                    .clientTrackingRange(8)
                    .build("hay_minion"));

    public static final DeferredHolder<EntityType<?>, EntityType<HayBale>> HAY_BALE =
            ENTITY_TYPES.register("hay_bale", () -> EntityType.Builder
                    .<HayBale>of(HayBale::new, MobCategory.MISC)
                    .sized(0.8F, 0.8F)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .noSave()
                    .build("hay_bale"));

    public static final DeferredHolder<EntityType<?>, EntityType<PoisonZone>> POISON_ZONE =
            ENTITY_TYPES.register("poison_zone", () -> EntityType.Builder
                    .<PoisonZone>of(PoisonZone::new, MobCategory.MISC)
                    .sized(1.0F, 0.4F)
                    .clientTrackingRange(8)
                    .noSave()
                    .build("poison_zone"));

    public static final DeferredHolder<EntityType<?>, EntityType<SummonRitual>> SUMMON_RITUAL =
            ENTITY_TYPES.register("summon_ritual", () -> EntityType.Builder
                    .<SummonRitual>of(SummonRitual::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(10)
                    .updateInterval(20)
                    .build("summon_ritual"));

    private ModEntities() {}
}
