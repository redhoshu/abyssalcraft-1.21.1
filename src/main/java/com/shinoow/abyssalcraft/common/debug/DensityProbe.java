package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import java.util.Set;
import java.util.function.Predicate;

/**
 * 结构密度自检探针（只在 {@code -Dabyssalcraft.densityprobe=true} 时生效）。
 * <p>
 * 在离出生点较远、未被探索过的陆地区域强制生成 40×40 = 1600 个新区块，统计其中「含黑石砖」的
 * 区块数量，换算成每区块结构数，与原作 1.12.2 的 0.003/区块 对比。
 * 神龛只刷在 {@code #abyssalcraft:shrine_biomes} 里，所以先挑一个中心群系不是海洋/河流的候选区。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class DensityProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.densityprobe");

    private static final int SIDE = 40;

    /** 候选采样原点（区块坐标），从离出生点 1600 格开始往外找陆地。 */
    private static final int[][] CANDIDATES = {
            {100, 100}, {100, -100}, {-100, 100}, {-100, -100},
            {200, 150}, {-200, -150}, {150, 220}, {-150, -220}
    };

    private DensityProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();

        int[] origin = null;
        String biomeName = "?";
        for (int[] candidate : CANDIDATES) {
            BlockPos center = new BlockPos((candidate[0] + SIDE / 2) << 4, 64, (candidate[1] + SIDE / 2) << 4);
            String name = level.getBiome(center).unwrapKey()
                    .map(key -> key.location().toString()).orElse("?");
            boolean water = name.contains("ocean") || name.contains("river") || name.contains("beach");
            AbyssalCraft.LOGGER.info("[DENSITY] 候选原点 区块({},{}) 中心群系={} {}", candidate[0], candidate[1], name, water ? "跳过" : "采用");
            if (!water) {
                origin = candidate;
                biomeName = name;
                break;
            }
        }
        if (origin == null) {
            AbyssalCraft.LOGGER.error("[DENSITY] 所有候选区都是水域，放弃");
            server.halt(false);
            return;
        }

        Set<Block> bricks = Set.of(
                ACBlocks.DARKSTONE_BRICK.get(),
                ACBlocks.CHISELED_DARKSTONE_BRICK.get(),
                ACBlocks.CRACKED_DARKSTONE_BRICK.get(),
                ACBlocks.GLOWING_DARKSTONE_BRICKS.get(),
                ACBlocks.DARKSTONE_COBBLESTONE.get(),
                ACBlocks.DARKSTONE_BRICK_SLAB.get(),
                ACBlocks.DARKSTONE_COBBLESTONE_SLAB.get(),
                ACBlocks.DARKSTONE_BRICK_STAIRS.get(),
                ACBlocks.DARKSTONE_COBBLESTONE_STAIRS.get(),
                ACBlocks.DARKSTONE_COBBLESTONE_WALL.get(),
                ACBlocks.DARKSTONE_BRICK_FENCE.get());
        Predicate<BlockState> isBrick = state -> bricks.contains(state.getBlock());

        long begin = System.currentTimeMillis();
        int chunksWithStructure = 0;
        for (int cx = origin[0]; cx < origin[0] + SIDE; ++cx) {
            for (int cz = origin[1]; cz < origin[1] + SIDE; ++cz) {
                LevelChunk chunk = level.getChunk(cx, cz);
                boolean found = false;
                for (LevelChunkSection section : chunk.getSections()) {
                    if (section != null && !section.hasOnlyAir() && section.maybeHas(isBrick)) {
                        found = true;
                        break;
                    }
                }
                if (found) {
                    chunksWithStructure++;
                }
            }
        }
        int total = SIDE * SIDE;
        double perChunk = (double) chunksWithStructure / total;
        AbyssalCraft.LOGGER.info("[DENSITY] 采样区 区块({},{})→({},{}) 中心群系={}",
                origin[0], origin[1], origin[0] + SIDE - 1, origin[1] + SIDE - 1, biomeName);
        AbyssalCraft.LOGGER.info("[DENSITY] 区块={} 含结构区块={} 每区块结构数={} 原作出厂值=0.0030 耗时={}ms",
                total, chunksWithStructure, String.format("%.4f", perChunk), System.currentTimeMillis() - begin);
        AbyssalCraft.LOGGER.info("[DENSITY] 结论={}（判据：0.0010 ≤ 每区块 ≤ 0.0100）",
                perChunk >= 0.0010D && perChunk <= 0.0100D ? "PASS" : "FAIL");
        server.halt(false);
    }
}
