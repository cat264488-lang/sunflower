package com.example.examplemod.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Пшенична матига.
 *  - обробляє ґрунт на площі 3x3;
 *  - поки лежить у руці, відбиває снаряди боса (див. event/CommonEvents).
 */
public class WheatHoeItem extends HoeItem {
    public WheatHoeItem(Properties properties) {
        super(Tiers.IRON, -1, -1.0F, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() == Direction.DOWN) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos center = context.getClickedPos();
        int tilled = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (tillAt(level, center.offset(dx, 0, dz))) {
                    tilled++;
                }
            }
        }
        if (tilled == 0) {
            return InteractionResult.PASS;
        }
        level.playSound(context.getPlayer(), center, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0F, 1.0F);
        Player player = context.getPlayer();
        if (player != null) {
            context.getItemInHand().hurtAndBreak(1, player, p -> p.broadcastBreakEvent(context.getHand()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean tillAt(Level level, BlockPos pos) {
        if (!level.getBlockState(pos.above()).isAir()) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.DIRT_PATH)) {
            if (!level.isClientSide) {
                level.setBlock(pos, Blocks.FARMLAND.defaultBlockState(), 11);
            }
            return true;
        }
        if (state.is(Blocks.COARSE_DIRT)) {
            if (!level.isClientSide) {
                level.setBlock(pos, Blocks.DIRT.defaultBlockState(), 11);
            }
            return true;
        }
        return false;
    }
}
