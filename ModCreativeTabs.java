package com.example.examplemod.registry;

import com.example.examplemod.fermebos;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, fermebos.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.fermebos"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> ModItems.UKRAINIAN_WHEAT.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(ModItems.UKRAINIAN_WHEAT.get());
                output.accept(ModItems.WHEAT_STATUE.get());
                output.accept(ModItems.WHEAT_HOE.get());
                output.accept(ModItems.POISON_WHEAT.get());
                output.accept(ModItems.POISON_BREAD.get());
                output.accept(ModItems.WHEATITE_INGOT.get());
                output.accept(ModItems.WHEATITE_CHESTPLATE.get());
                output.accept(ModItems.WHEATITE_LEGGINGS.get());
                output.accept(ModItems.WHEATITE_BOOTS.get());
                output.accept(ModItems.FIELD_SCYTHE.get());
                output.accept(ModItems.FIELD_GUARDIAN_HAT.get());
                output.accept(ModItems.FIELD_GUARDIAN_SPAWN_EGG.get());
                output.accept(ModItems.HAY_MINION_SPAWN_EGG.get());
            }).build());

    private ModCreativeTabs() {}
}
