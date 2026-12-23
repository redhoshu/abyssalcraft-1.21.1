package com.shinoow.abyssalcraft.common.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 深渊沙子：与原版沙子一样会下落，只是碎屑颜色偏紫。
 */
public class AbyssalSandBlock extends FallingBlock {

    public static final MapCodec<AbyssalSandBlock> CODEC = simpleCodec(AbyssalSandBlock::new);

    public AbyssalSandBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends FallingBlock> codec() {
        return CODEC;
    }

    @Override
    public int getDustColor(BlockState state, BlockGetter level, BlockPos pos) {
        return 0x6B4E7A;
    }
}
