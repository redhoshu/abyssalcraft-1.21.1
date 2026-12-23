package com.shinoow.abyssalcraft.common.worldgen;

import com.shinoow.abyssalcraft.registry.ACBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 结构最小间距。
 * <p>
 * 原作在同一区块里只会抽一次「神龛 / 仪式场」，所以两个结构几乎不可能挨在一起；
 * 1.21 改成独立 placed_feature 后每个类型各抽一次，就会出现在同一个视野里挤成一片。
 * 这里用「附近是否已经有黑石砖家族方块」做一次粗查，等价于恢复原作那种稀疏感。
 */
public final class ACStructureSpacing {

    private static final int STEP = 4;

    private ACStructureSpacing() {}

    public static boolean tooClose(WorldGenLevel level, BlockPos pos, int radius) {
        for (int dx = -radius; dx <= radius; dx += STEP) {
            for (int dz = -radius; dz <= radius; dz += STEP) {
                for (int dy = -3; dy <= 8; dy += 4) {
                    BlockState state = level.getBlockState(pos.offset(dx, dy, dz));
                    if (isStructureBrick(state)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isStructureBrick(BlockState state) {
        Block block = state.getBlock();
        return block == ACBlocks.DARKSTONE_BRICK.get()
                || block == ACBlocks.CRACKED_DARKSTONE_BRICK.get()
                || block == ACBlocks.CHISELED_DARKSTONE_BRICK.get()
                || block == ACBlocks.GLOWING_DARKSTONE_BRICKS.get()
                || block == ACBlocks.DARKSTONE_BRICK_STAIRS.get()
                || block == ACBlocks.DARKSTONE_BRICK_SLAB.get()
                || block == ACBlocks.DARKSTONE_BRICK_FENCE.get();
    }
}
