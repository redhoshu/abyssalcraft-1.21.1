package com.shinoow.abyssalcraft.common.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 深渊植被（发光蓟、荒原之刺、树苗）：可种在泥土类方块上。
 */
public class ACPlantBlock extends BushBlock {

    public static final MapCodec<ACPlantBlock> CODEC = simpleCodec(ACPlantBlock::new);

    public ACPlantBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.DIRT)
                || state.is(net.minecraft.world.level.block.Blocks.FARMLAND)
                || state.is(net.minecraft.world.level.block.Blocks.SOUL_SOIL)
                || state.getBlock() == com.shinoow.abyssalcraft.registry.ACBlocks.DREADLANDS_DIRT.get()
                || state.getBlock() == com.shinoow.abyssalcraft.registry.ACBlocks.DREADLANDS_MUCK.get();
    }
}
