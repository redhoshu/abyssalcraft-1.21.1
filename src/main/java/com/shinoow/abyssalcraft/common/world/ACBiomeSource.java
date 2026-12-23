package com.shinoow.abyssalcraft.common.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

/**
 * 深渊维度的群系源：用固定哈希把 3×3（四分之一格）的格子在给定群系表里轮转，
 * 同一坐标永远得到同一个群系，区块边界不会抖动。
 */
public class ACBiomeSource extends BiomeSource {

    public static final MapCodec<ACBiomeSource> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            net.minecraft.core.RegistryCodecs.homogeneousList(Registries.BIOME)
                    .fieldOf("biomes").forGetter(source -> source.biomes))
            .apply(instance, ACBiomeSource::new));

    private static final int CELL = 3;

    private final HolderSet<Biome> biomes;

    public ACBiomeSource(HolderSet<Biome> biomes) {
        this.biomes = biomes;
    }

    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return this.biomes.stream();
    }

    @Override
    public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
        if (this.biomes.size() == 0) {
            throw new IllegalStateException("AbyssalCraft biome source has no biomes");
        }
        int hash = Mth.floorDiv(x, CELL) * 73856093 ^ Mth.floorDiv(z, CELL) * 19349663;
        return this.biomes.get(Math.floorMod(hash, this.biomes.size()));
    }
}
