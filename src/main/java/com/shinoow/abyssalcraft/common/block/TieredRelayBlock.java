package com.shinoow.abyssalcraft.common.block;

import com.shinoow.abyssalcraft.common.energy.PeDeviceKind;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * 带维度的能量中继器（原作 {@code BlockTieredEnergyRelay}）。
 * <p>
 * 它和 {@link PeDeviceBlock} 只差一件事：原作 relay 有 {@code FACING}（收 / 发方向），
 * 而基座 / 收集器 / 容器没有。{@code Block} 构造期就会调用 {@code createBlockStateDefinition}，
 * 那时基类的 {@code kind} 字段还没赋值，所以没法在基类里按种类决定属性 —— 只能分出一个子类。
 */
public class TieredRelayBlock extends PeDeviceBlock {

    public TieredRelayBlock(PeDeviceKind kind, int capacity, int tier, int range, Properties properties) {
        super(kind, capacity, tier, range, properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
}
