package com.shinoow.abyssalcraft.common.world;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.worldgen.ACDreadlandsMinePieces;
import com.shinoow.abyssalcraft.common.worldgen.ACOmotholCityStructure;
import com.shinoow.abyssalcraft.common.worldgen.ACOmotholLandmarks;
import com.shinoow.abyssalcraft.common.worldgen.ACDreadlandsMineStructure;
import com.shinoow.abyssalcraft.common.worldgen.ACStrongholdPieces;
import com.shinoow.abyssalcraft.common.worldgen.ACStrongholdStructure;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 世界生成注册：一个区块生成器 codec + 一个群系源 codec，给维度 JSON 引用。
 */
public final class ACWorldGen {

    public static final DeferredRegister<MapCodec<? extends ChunkGenerator>> CHUNK_GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, AbyssalCraft.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends BiomeSource>> BIOME_SOURCES =
            DeferredRegister.create(Registries.BIOME_SOURCE, AbyssalCraft.MOD_ID);

    public static final Supplier<MapCodec<? extends ChunkGenerator>> AC_GENERATOR =
            CHUNK_GENERATORS.register("ac", () -> ACChunkGenerator.CODEC);
    public static final Supplier<MapCodec<? extends BiomeSource>> AC_BIOMES =
            BIOME_SOURCES.register("ac", () -> ACBiomeSource.CODEC);

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, AbyssalCraft.MOD_ID);

    public static final Supplier<StructureType<?>> ABY_STRONGHOLD =
            STRUCTURE_TYPES.register("aby_stronghold", () -> (StructureType<ACStrongholdStructure>) () -> ACStrongholdStructure.CODEC);
    public static final Supplier<StructureType<?>> DREADLANDS_MINESHAFT =
            STRUCTURE_TYPES.register("dreadlands_mineshaft", () -> (StructureType<ACDreadlandsMineStructure>) () -> ACDreadlandsMineStructure.CODEC);
    public static final Supplier<StructureType<?>> OMOTHOL_CITY =
            STRUCTURE_TYPES.register("omothol_city", () -> (StructureType<ACOmotholCityStructure>) () -> ACOmotholCityStructure.CODEC);
    public static final Supplier<StructureType<?>> OMOTHOL_TEMPLE =
            STRUCTURE_TYPES.register("omothol_temple", () -> (StructureType<ACOmotholLandmarks.Temple>) () -> ACOmotholLandmarks.Temple.CODEC);
    public static final Supplier<StructureType<?>> OMOTHOL_TOWER =
            STRUCTURE_TYPES.register("omothol_tower", () -> (StructureType<ACOmotholLandmarks.Tower>) () -> ACOmotholLandmarks.Tower.CODEC);
    public static final Supplier<StructureType<?>> OMOTHOL_STORAGE =
            STRUCTURE_TYPES.register("omothol_storage", () -> (StructureType<ACOmotholLandmarks.Storage>) () -> ACOmotholLandmarks.Storage.CODEC);

    public static final net.neoforged.neoforge.registries.DeferredRegister<net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType> CITY_PIECES =
            net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.STRUCTURE_PIECE, AbyssalCraft.MOD_ID);
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType, net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType> OMOTHOL_CITY_PIECE =
            CITY_PIECES.register("omothol_city", () -> (net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType.ContextlessType) ACOmotholCityStructure.CityPiece::new);
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType, net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType> OMOTHOL_LANDMARK_PIECE =
            CITY_PIECES.register("omothol_landmark", () -> (net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType.ContextlessType) ACOmotholLandmarks.LandmarkPiece::new);

    private ACWorldGen() {
    }

    public static void register(IEventBus modBus) {
        CHUNK_GENERATORS.register(modBus);
        BIOME_SOURCES.register(modBus);
        STRUCTURE_TYPES.register(modBus);
        ACStrongholdPieces.register(modBus);
        ACDreadlandsMinePieces.register(modBus);
        CITY_PIECES.register(modBus);
    }
}
