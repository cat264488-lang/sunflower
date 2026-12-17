package com.example.examplemod.block;

import com.example.examplemod.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Потрібен лише для того, щоб клієнтський рендерер намалював 3D-модель статуї. */
public class WheatStatueBlockEntity extends BlockEntity {
    public WheatStatueBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WHEAT_STATUE.get(), pos, state);
    }

    @Override
    public AABB getRenderBoundingBox() {
        BlockPos p = getBlockPos();
        return new AABB(p.getX() - 1, p.getY(), p.getZ() - 1, p.getX() + 2, p.getY() + 3, p.getZ() + 2);
    }
}
