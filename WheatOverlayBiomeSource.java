package com.example.examplemod.world;

import java.util.stream.Stream;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * Обгортка над ванільним джерелом біомів Overworld.
 * Там, де ванільний біом - рівнина/ліс (місця з однаковим рельєфом), а низькочастотний шум достатньо
 * високий, підставляється біом "Пшеничні поля". Оскільки рельєф лишається тим самим, а межа області
 * органічна (шум), переходи між біомами плавні.
 *
 * Не потребує TerraBlender. Підключається через data/minecraft/worldgen/world_preset/*.json.
 */
public class WheatOverlayBiomeSource extends BiomeSource {
    public static final Codec<WheatOverlayBiomeSource> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            BiomeSource.CODEC.fieldOf("parent").forGetter(s -> s.parent),
            Biome.CODEC.fieldOf("biome").forGetter(s -> s.wheat)
    ).apply(inst, WheatOverlayBiomeSource::new));

    /** Масштаб області у "чвертях блока" (біоми семплюються по 4 блоки). 1/46 -> плями ~180 блоків. */
    private static final double SCALE = 1.0D / 46.0D;
    private static final double THRESHOLD = 0.05D;

    private final BiomeSource parent;
    private final Holder<Biome> wheat;
    private final SimplexNoise noiseA;
    private final SimplexNoise noiseB;

    public WheatOverlayBiomeSource(BiomeSource parent, Holder<Biome> wheat) {
        this.parent = parent;
        this.wheat = wheat;
        this.noiseA = new SimplexNoise(new XoroshiroRandomSource(0x57484541L));
        this.noiseB = new SimplexNoise(new XoroshiroRandomSource(0x46494C44L));
    }

    @Override
    protected Codec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.concat(this.parent.possibleBiomes().stream(), Stream.of(this.wheat));
    }

    @Override
    public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
        Holder<Biome> base = this.parent.getNoiseBiome(x, y, z, sampler);
        if (!isReplaceable(base)) {
            return base;
        }
        double n = this.noiseA.getValue(x * SCALE, z * SCALE) * 0.75D
                + this.noiseB.getValue(x * SCALE * 2.3D + 100.0D, z * SCALE * 2.3D - 100.0D) * 0.25D;
        return n > THRESHOLD ? this.wheat : base;
    }

    private static boolean isReplaceable(Holder<Biome> biome) {
        return biome.is(Biomes.PLAINS) || biome.is(Biomes.SUNFLOWER_PLAINS)
                || biome.is(Biomes.FOREST) || biome.is(Biomes.BIRCH_FOREST);
    }

    @SuppressWarnings("unused")
    private static double clamp(double v) {
        return Mth.clamp(v, -1.0D, 1.0D);
    }
}
