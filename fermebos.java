package com.example.examplemod;

import org.slf4j.Logger;

import com.example.examplemod.entity.FieldGuardian;
import com.example.examplemod.entity.HayMinion;
import com.example.examplemod.registry.ModBiomeSources;
import com.example.examplemod.registry.ModBlockEntities;
import com.example.examplemod.registry.ModBlocks;
import com.example.examplemod.registry.ModCreativeTabs;
import com.example.examplemod.registry.ModEffects;
import com.example.examplemod.registry.ModEntities;
import com.example.examplemod.registry.ModFeatures;
import com.example.examplemod.registry.ModItems;
import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/**
 * Мод "Українська пшениця" (modid: fermebos) для Minecraft 1.20.4 / NeoForge 20.4.x.
 * Усі реєстри підключаються тут; поведінка винесена в пакети item, block, entity, world, event, client.
 */
@Mod(fermebos.MODID)
public class fermebos {
    public static final String MODID = "fermebos";
    public static final Logger LOGGER = LogUtils.getLogger();

    public fermebos(IEventBus modEventBus) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModEffects.EFFECTS.register(modEventBus);
        ModFeatures.FEATURES.register(modEventBus);
        ModBiomeSources.BIOME_SOURCES.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);

        modEventBus.addListener(this::registerAttributes);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.FIELD_GUARDIAN.get(), FieldGuardian.createAttributes().build());
        event.put(ModEntities.HAY_MINION.get(), HayMinion.createAttributes().build());
    }
}
