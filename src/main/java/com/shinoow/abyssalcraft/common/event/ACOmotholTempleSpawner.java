package com.shinoow.abyssalcraft.common.event;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.common.worldgen.ACJzaharTemple;
import com.shinoow.abyssalcraft.common.worldgen.ACOmotholStructureMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 奥穆索的 J'zahar 神殿落成（原作 {@code ChunkGeneratorOmothol#populate} 里 {@code x == 0 && z == 0} 那一段）。
 * <p>
 * 原作在区块 (0,0) 生成时同步摆神殿，坐标 {@code (4, getHeight(4, 7), 7)}。1.21 的区块生成阶段不适合
 * 同步放 96×96 的大模板（会跨 6×6 区块、写未加载区块会静默失败），所以改为：
 * 玩家靠近 (4, y, 7) 160 格以内时，先把覆盖范围的区块加载出来，再一次性摆放。
 * 结果与世界表现与原作一致：走到神殿所在的角落就会看到它。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class ACOmotholTempleSpawner {

    /** 神殿的绝对锚点（原作 {@code new BlockPos(4, getHeight(4, 7), 7)}）。 */
    public static final int ANCHOR_X = 4;
    public static final int ANCHOR_Z = 7;
    /** 神殿 7 张模板全放在 0..95 的 x / 6..102 的 z 区间内，留一格余量后覆盖 chunk -1..6 / 0..7。 */
    private static final int MIN_CHUNK = -1;
    private static final int MAX_CHUNK_X = 6;
    private static final int MAX_CHUNK_Z = 7;
    private static final double NEAR_DISTANCE = 160.0D;

    private static int tickCounter;
    private static boolean attemptedThisSession;

    private ACOmotholTempleSpawner() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (++tickCounter % 20 != 0) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.getLevel(ACDimensionIds.OMOTHOL);
        if (level == null || level.players().isEmpty()) {
            return;
        }
        BlockPos anchor = new BlockPos(ANCHOR_X, 100, ANCHOR_Z);
        if (attemptedThisSession
                || ACOmotholStructureMemory.landmarkWithin(ACJzaharTemple.MEMORY_KEY, anchor, 200)) {
            return;
        }
        boolean nearby = level.players().stream()
                .anyMatch(player -> player.blockPosition().distSqr(anchor) < NEAR_DISTANCE * NEAR_DISTANCE);
        if (!nearby) {
            return;
        }
        attemptedThisSession = true;

        // 神殿横跨 chunk -1..6 / 0..7，先同步加载出来，否则 placeInWorld 会静默丢方块。
        for (int cx = MIN_CHUNK; cx <= MAX_CHUNK_X; ++cx) {
            for (int cz = MIN_CHUNK; cz <= MAX_CHUNK_Z; ++cz) {
                level.getChunk(cx, cz);
            }
        }
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, ANCHOR_X, ANCHOR_Z);
        boolean placed = ACJzaharTemple.generate(level, new BlockPos(ANCHOR_X, y, ANCHOR_Z));
        ACOmotholStructureMemory.markLandmark(ACJzaharTemple.MEMORY_KEY, anchor);
        AbyssalCraft.LOGGER.info("[JZAHAR] 神殿生成={} 锚点=(4, {}, 7)", placed, y);
    }
}
