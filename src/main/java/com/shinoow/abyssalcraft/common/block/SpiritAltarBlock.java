package com.shinoow.abyssalcraft.common.block;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.common.blockentity.SpiritAltarBlockEntity;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 灵魂祭坛（原作 {@code BlockSpiritAltar}）。
 * <p>
 * 本体没有方块交互：所有命令都由灵魂石板右键时转发给
 * {@link SpiritAltarBlockEntity#spiritTabletToggle}，与原作一致。
 */
public class SpiritAltarBlock extends BaseEntityBlock {

    public static final MapCodec<SpiritAltarBlock> CODEC = simpleCodec(SpiritAltarBlock::new);

    public SpiritAltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SpiritAltarBlockEntity(pos, state);
    }

    /**
     * 原作 {@code BlockSpiritAltar#randomDisplayTick}：传输开着时，祭坛中心同时冒蓝火与烟。
     */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource random) {
        if (level.getBlockEntity(pos) instanceof SpiritAltarBlockEntity altar && altar.isEnabled()) {
            double x = pos.getX() + 0.5D;
            double y = pos.getY() + 0.7D;
            double z = pos.getZ() + 0.5D;
            level.addParticle(com.shinoow.abyssalcraft.registry.ACParticles.BLUE_FLAME.get(), x, y, z, 0.0D, 0.0D, 0.0D);
            level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE, x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ACBlockEntities.SPIRIT_ALTAR.get(), SpiritAltarBlockEntity::serverTick);
    }
}
