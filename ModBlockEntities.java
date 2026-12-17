package com.example.examplemod.registry;

import com.example.examplemod.block.WheatStatueBlockEntity;
import com.example.examplemod.fermebos;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, fermebos.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WheatStatueBlockEntity>> WHEAT_STATUE =
            BLOCK_ENTITIES.register("wheat_statue", () ->
                    BlockEntityType.Builder.of(WheatStatueBlockEntity::new, ModBlocks.WHEAT_STATUE.get()).build(null));

    private ModBlockEntities() {}
}
