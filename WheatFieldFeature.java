package com.example.examplemod.world;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Засаджує чанк пшеницею: ряди пшениці на ріллі, розділені стежками із трави.
 * Лише всередині біому "Пшеничні поля"; біля межі біому щільність падає (плавний перехід).
 * Запускається один раз на чанк (див. placed_feature/wheat_field.json).
 */
public class WheatFieldFeature extends Feature<NoneFeatureConfiguration> {
    public WheatFieldFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        ChunkPos chunk = new ChunkPos(context.origin());
        boolean placedAny = false;

        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = chunk.getMinBlockX() + dx;
                int z = chunk.getMinBlockZ() + dz;
                int topY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                BlockPos top = new BlockPos(x, topY, z);
                BlockPos ground = top.below();

                if (!level.getBiome(top).is(ModBiomes.WHEAT_FIELDS)) {
                    continue;
                }
                BlockState groundState = level.getBlockState(ground);
                if (!groundState.is(Blocks.GRASS_BLOCK) && !groundState.is(Blocks.DIRT)) {
                    continue;
                }
                BlockState above = level.getBlockState(top);
                if (!above.isAir() && !above.canBeReplaced()) {
                    continue;
                }
                if (!isPlanted(x, z)) {
                    continue;
                }
                // біля межі біому - рідша пшениця (плавний перехід)
                if (nearEdge(level, top) && random.nextFloat() > 0.45F) {
                    continue;
                }

                int age = random.nextFloat() < 0.75F ? 7 : Mth.nextInt(random, 3, 6);
                level.setBlock(ground, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7), 2);
                level.setBlock(top, Blocks.WHEAT.defaultBlockState().setValue(BlockStateProperties.AGE_7, age), 2);
                placedAny = true;
            }
        }
        return placedAny;
    }

    /** Поля 10x10: у кожному - ряди вздовж X або Z з кроком 3 (2 ряди пшениці + стежка). Частина клітинок - луки. */
    private static boolean isPlanted(int x, int z) {
        int cx = Math.floorDiv(x, 10);
        int cz = Math.floorDiv(z, 10);
        int h = hash(cx, cz);
        if (Math.floorMod(h, 9) == 0) {
            return false; // галявина між полями
        }
        int row = (h & 1) == 0 ? z : x;
        return Math.floorMod(row, 3) != 2;
    }

    private static boolean nearEdge(WorldGenLevel level, BlockPos pos) {
        int r = 5;
        return !level.getBiome(pos.offset(r, 0, 0)).is(ModBiomes.WHEAT_FIELDS)
                || !level.getBiome(pos.offset(-r, 0, 0)).is(ModBiomes.WHEAT_FIELDS)
                || !level.getBiome(pos.offset(0, 0, r)).is(ModBiomes.WHEAT_FIELDS)
                || !level.getBiome(pos.offset(0, 0, -r)).is(ModBiomes.WHEAT_FIELDS);
    }

    private static int hash(int a, int b) {
        int n = a * 374761393 + b * 668265263;
        n = (n ^ (n >>> 13)) * 1274126177;
        return n ^ (n >>> 16);
    }
}
