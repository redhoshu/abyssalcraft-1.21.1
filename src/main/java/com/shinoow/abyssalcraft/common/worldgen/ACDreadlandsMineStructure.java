package com.shinoow.abyssalcraft.common.worldgen;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.common.world.ACWorldGen;
import java.util.Optional;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

/**
 * 恐惧矿道主体（移植原作 {@code MapGenDreadlandsMine}）。
 * <p>
 * 原作按区块概率生成（chance 0.004，且随离原点距离增大），这里交给
 * {@code worldgen/structure_set/dreadlands_mineshafts.json} 的 random_spread 近似，
 * 本类只负责"起始大厅 + 向外生长拼片"。
 */
public class ACDreadlandsMineStructure extends Structure {

    public static final MapCodec<ACDreadlandsMineStructure> CODEC = simpleCodec(ACDreadlandsMineStructure::new);

    public ACDreadlandsMineStructure(Structure.StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
        return Optional.of(new Structure.GenerationStub(
                context.chunkPos().getWorldPosition(),
                builder -> generatePieces(builder, context)));
    }

    private static void generatePieces(StructurePiecesBuilder builder, Structure.GenerationContext context) {
        // 原作起始坐标：(chunkX << 4) + 2, (chunkZ << 4) + 2
        ACDreadlandsMinePieces.Room room = new ACDreadlandsMinePieces.Room(
                0, context.random(), context.chunkPos().getBlockX(2), context.chunkPos().getBlockZ(2));
        builder.addPiece(room);
        room.addChildren(room, builder, context.random());
    }

    @Override
    public StructureType<?> type() {
        return ACWorldGen.DREADLANDS_MINESHAFT.get();
    }
}
