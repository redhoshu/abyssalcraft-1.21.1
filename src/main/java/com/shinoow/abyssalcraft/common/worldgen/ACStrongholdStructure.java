package com.shinoow.abyssalcraft.common.worldgen;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.common.world.ACWorldGen;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

/**
 * 深渊要塞主体（移植原作 {@code MapGenAbyStronghold}）。
 * <p>
 * 原作按同心环（距离 32 区块、散布 3、128 座）布置，只长在荒原群系；
 * 这里把环状放置交给 {@code worldgen/structure_set/aby_strongholds.json} 的
 * {@code minecraft:concentric_rings}，本类只负责拼片生长。
 */
public class ACStrongholdStructure extends Structure {

    public static final MapCodec<ACStrongholdStructure> CODEC = simpleCodec(ACStrongholdStructure::new);

    public ACStrongholdStructure(Structure.StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
        return Optional.of(new Structure.GenerationStub(
                context.chunkPos().getWorldPosition(),
                builder -> generatePieces(builder, context)));
    }

    private static void generatePieces(StructurePiecesBuilder builder, Structure.GenerationContext context) {
        ACStrongholdPieces.StartPiece start = null;
        for (int attempt = 0; attempt < 32; attempt++) {
            builder.clear();
            context.random().setLargeFeatureSeed(
                    context.seed() + attempt * 0x9E3779B97F4A7C15L, context.chunkPos().x, context.chunkPos().z);
            ACStrongholdPieces.resetPieces();
            start = new ACStrongholdPieces.StartPiece(context.random(),
                    context.chunkPos().getBlockX(2), context.chunkPos().getBlockZ(2));
            builder.addPiece(start);
            start.addChildren(start, builder, context.random());
            List<StructurePiece> pending = start.pendingChildren;
            int guard = 0;
            while (!pending.isEmpty() && guard++ < 400) {
                StructurePiece piece = pending.remove(context.random().nextInt(pending.size()));
                piece.addChildren(start, builder, context.random());
            }
            if (!builder.isEmpty() && start.portalRoomPiece != null) {
                return;
            }
        }
        if (start != null && builder.isEmpty()) {
            builder.addPiece(start);
        }
    }

    @Override
    public StructureType<?> type() {
        return ACWorldGen.ABY_STRONGHOLD.get();
    }
}
