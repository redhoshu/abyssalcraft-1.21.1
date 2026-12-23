package com.shinoow.abyssalcraft.common.world;

import com.shinoow.abyssalcraft.common.block.BlockShoggothOoze;
import com.shinoow.abyssalcraft.common.block.StatueBlock;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 修格斯独石（原作 {@code WorldGenShoggothMonolith}）：四只修格斯聚齐后在黏液上砌起
 * 3×3×5~12 的独石塔，底层铺黏液，顶端压一尊随机朝向的旧神雕像。
 */
public final class ACShoggothMonolith {

    private ACShoggothMonolith() {}

    public static boolean build(ServerLevel level, RandomSource random, BlockPos origin) {
        BlockPos pos = origin;
        while (level.getBlockState(pos).isAir() && pos.getY() > level.getMinBuildHeight() + 2) {
            pos = pos.below();
        }
        if (level.getBlockState(pos).isAir()
                || !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
            return false;
        }

        BlockState stone = ACBlocks.MONOLITHSTONE.get().defaultBlockState();
        int height = random.nextInt(8) + 5;
        for (int i = 0; i < height; ++i) {
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    level.setBlockAndUpdate(pos.offset(dx, i, dz), stone);
                }
            }
        }

        BlockState ooze = ACBlocks.SHOGGOTH_OOZE.get().defaultBlockState()
                .setValue(BlockShoggothOoze.LAYERS, 8);
        level.setBlockAndUpdate(pos, ooze);

        BlockState statue = ACBlocks.STATUES.get(random.nextInt(ACBlocks.STATUES.size())).get().defaultBlockState()
                 .setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.from2DDataValue(random.nextInt(4)));
        level.setBlockAndUpdate(pos.above(height), statue);
        level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 2.0F,
                random.nextFloat() * 0.1F * 0.9F);
        return true;
    }
}
