package com.example.examplemod.block;

import com.example.examplemod.entity.SummonRitual;
import com.example.examplemod.registry.ModBlocks;
import com.example.examplemod.registry.ModEntities;
import com.example.examplemod.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/**
 * Статуя з пшениці - блок заввишки у 2 блоки (нижня + верхня половини).
 * state: 0 - статуя ціла, 1 - бос викликаний (статуя зникла), 2 - бос переможений (лишився п'єдестал).
 */
public class WheatStatueBlock extends Block implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    public static final IntegerProperty STATE = IntegerProperty.create("state", 0, 2);

    private static final VoxelShape LOWER = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 16.0D, 13.0D);
    private static final VoxelShape UPPER = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 15.0D, 12.0D);
    private static final VoxelShape PEDESTAL = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 3.0D, 15.0D);

    public WheatStatueBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(HALF, DoubleBlockHalf.LOWER)
                .setValue(STATE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, STATE);
    }

    // ------------------------------------------------------------------ форма
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        switch (state.getValue(STATE)) {
            case 0:
                return state.getValue(HALF) == DoubleBlockHalf.LOWER ? LOWER : UPPER;
            case 2:
                return state.getValue(HALF) == DoubleBlockHalf.LOWER ? PEDESTAL : Shapes.empty();
            default:
                return Shapes.empty();
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return getShape(state, level, pos, ctx);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        // Модель малює BlockEntityRenderer, звичайна модель блоку не використовується.
        return RenderShape.INVISIBLE;
    }

    // -------------------------------------------------------- розміщення / двоблочність
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockPos pos = ctx.getClickedPos();
        Level level = ctx.getLevel();
        if (pos.getY() < level.getMaxBuildHeight() - 1 && level.getBlockState(pos.above()).canBeReplaced(ctx)) {
            return defaultBlockState()
                    .setValue(FACING, ctx.getHorizontalDirection().getOpposite())
                    .setValue(HALF, DoubleBlockHalf.LOWER)
                    .setValue(STATE, 0);
        }
        return null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), 3);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            return belowState.is(this) && belowState.getValue(HALF) == DoubleBlockHalf.LOWER;
        }
        return belowState.isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level,
                                  BlockPos pos, BlockPos neighborPos) {
        DoubleBlockHalf half = state.getValue(HALF);
        if (dir.getAxis() != Direction.Axis.Y
                || (half == DoubleBlockHalf.LOWER) != (dir == Direction.UP)
                || (neighbor.is(this) && neighbor.getValue(HALF) != half)) {
            if (half == DoubleBlockHalf.LOWER && dir == Direction.DOWN && !state.canSurvive(level, pos)) {
                return Blocks.AIR.defaultBlockState();
            }
            return super.updateShape(state, dir, neighbor, level, pos, neighborPos);
        }
        return Blocks.AIR.defaultBlockState();
    }

    // ------------------------------------------------------------ block entity
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new WheatStatueBlockEntity(pos, state) : null;
    }

    // ------------------------------------------------------------ взаємодія
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        int st = state.getValue(STATE);
        if (!held.is(ModItems.UKRAINIAN_WHEAT.get())) {
            if (!level.isClientSide && hand == InteractionHand.MAIN_HAND) {
                player.displayClientMessage(Component.translatable(st == 0
                        ? "message.fermebos.statue_needs_wheat"
                        : "message.fermebos.statue_used"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (st != 0) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.fermebos.statue_used"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level instanceof ServerLevel server) {
            BlockPos base = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
            BlockState lower = server.getBlockState(base);
            if (!lower.is(this)) {
                return InteractionResult.PASS;
            }
            Direction facing = lower.getValue(FACING);
            setStatueState(server, base, 1);

            SummonRitual ritual = ModEntities.SUMMON_RITUAL.get().create(server);
            if (ritual != null) {
                ritual.moveTo(base.getX() + 0.5D, base.getY(), base.getZ() + 0.5D, facing.toYRot(), 0.0F);
                ritual.setStatuePos(base);
                server.addFreshEntity(ritual);
            }
            server.playSound(null, base, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.5F, 0.6F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Змінює стан обох половин статуї. */
    public static void setStatueState(Level level, BlockPos anyHalf, int newState) {
        BlockState s = level.getBlockState(anyHalf);
        if (!s.is(ModBlocks.WHEAT_STATUE.get())) {
            return;
        }
        BlockPos lowerPos = s.getValue(HALF) == DoubleBlockHalf.LOWER ? anyHalf : anyHalf.below();
        for (BlockPos p : new BlockPos[]{lowerPos, lowerPos.above()}) {
            BlockState cur = level.getBlockState(p);
            if (cur.is(ModBlocks.WHEAT_STATUE.get())) {
                level.setBlock(p, cur.setValue(STATE, newState), 3);
            }
        }
    }

    public static Vec3 centerOf(BlockPos base) {
        return new Vec3(base.getX() + 0.5D, base.getY(), base.getZ() + 0.5D);
    }
}
