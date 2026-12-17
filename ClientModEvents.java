package com.example.examplemod.client;

import com.example.examplemod.client.model.GeneratedLayers;
import com.example.examplemod.client.model.ModModelLayers;
import com.example.examplemod.client.render.FieldGuardianRenderer;
import com.example.examplemod.client.render.HayMinionRenderer;
import com.example.examplemod.client.render.SummonRitualRenderer;
import com.example.examplemod.client.render.WheatStatueRenderer;
import com.example.examplemod.fermebos;
import com.example.examplemod.item.FieldScytheItem;
import com.example.examplemod.registry.ModBlockEntities;
import com.example.examplemod.registry.ModEntities;
import com.example.examplemod.registry.ModItems;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

/** Клієнтська реєстрація (шина мода): рендерери, шари моделей, клавіша, властивості предметів. */
@Mod.EventBusSubscriber(modid = fermebos.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {
    /** Shift + R - перемикання форми коси. */
    public static KeyMapping TOGGLE_SCYTHE;

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        TOGGLE_SCYTHE = new KeyMapping("key.fermebos.toggle_scythe", KeyConflictContext.IN_GAME, KeyModifier.SHIFT,
                InputConstants.Type.KEYSYM, InputConstants.KEY_R, "key.categories.fermebos");
        event.register(TOGGLE_SCYTHE);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModModelLayers.GUARDIAN, GeneratedLayers::guardian);
        event.registerLayerDefinition(ModModelLayers.MINION, GeneratedLayers::minion);
        event.registerLayerDefinition(ModModelLayers.STATUE, GeneratedLayers::statue);
        event.registerLayerDefinition(ModModelLayers.HAT, GeneratedLayers::hat);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.FIELD_GUARDIAN.get(), FieldGuardianRenderer::new);
        event.registerEntityRenderer(ModEntities.HAY_MINION.get(), HayMinionRenderer::new);
        event.registerEntityRenderer(ModEntities.HAY_BALE.get(), ctx -> new ThrownItemRenderer<>(ctx, 2.0F, true));
        event.registerEntityRenderer(ModEntities.POISON_ZONE.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.SUMMON_RITUAL.get(), SummonRitualRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WHEAT_STATUE.get(), WheatStatueRenderer::new);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(ModItems.FIELD_SCYTHE.get(),
                new ResourceLocation(fermebos.MODID, "poison"),
                (stack, level, entity, seed) -> FieldScytheItem.isPoison(stack) ? 1.0F : 0.0F));
    }
}
