package com.shinoow.abyssalcraft.common.block;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.common.blockentity.ShoggothBiomassBlockEntity;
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
 * 修格斯生物质方块（原作 {@code BlockShoggothBiomass}）。
 * <p>
 * 外观是蠕动的肉块，本身不发光、不阻挡；真正干活的是
 * {@link ShoggothBiomassBlockEntity}，它按原作语义周期召唤修格斯。
 */
public class BlockShoggothBiomass extends BaseEntityBlock {

    public static final MapCodec<BlockShoggothBiomass> CODEC = simpleCodec(BlockShoggothBiomass::new);

    public BlockShoggothBiomass(Properties properties) {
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

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShoggothBiomassBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ACBlockEntities.SHOGGOTH_BIOMASS.get(),
                ShoggothBiomassBlockEntity::serverTick);
    }
}
