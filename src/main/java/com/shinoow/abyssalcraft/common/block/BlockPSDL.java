package com.shinoow.abyssalcraft.common.block;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.common.world.ACStrongholdExplored;
import com.shinoow.abyssalcraft.config.ACConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 恐惧之地蕴能石（PSDL，原作 {@code BlockPSDL}）。
 * <ul>
 *   <li>碰撞箱 0.2~0.8、1 格高，非完整方块（原作 {@code getBoundingBox} + {@code isOpaqueCube=false}）；</li>
 *   <li>硬度 50、抗性 3000、石头音效；</li>
 *   <li>{@code particleBlock} 开时，每 tick 有 1/10 概率从顶上冒一股大烟；</li>
 *   <li>被破坏时把所在的深渊要塞标记为「已探索」，这样下一枚蕴能石追踪器就会指向别的要塞。</li>
 * </ul>
 */
public class BlockPSDL extends Block {

    public static final MapCodec<BlockPSDL> CODEC = simpleCodec(BlockPSDL::new);
    private static final VoxelShape SHAPE = Block.box(3.2D, 0.0D, 3.2D, 12.8D, 16.0D, 12.8D);

    public BlockPSDL(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!ACConfig.particleBlock()) {
            return;
        }
        if (random.nextInt(10) == 0) {
            level.addParticle(ParticleTypes.LARGE_SMOKE,
                    pos.getX() + random.nextFloat(), pos.getY() + 1.1D, pos.getZ() + random.nextFloat(),
                    0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide
                && level.dimension() == ACDimensionIds.ABYSSAL_WASTELAND
                && level instanceof ServerLevel serverLevel) {
            ACStrongholdExplored.get(serverLevel).markExplored(pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
