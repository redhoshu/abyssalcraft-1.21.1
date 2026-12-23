package com.shinoow.abyssalcraft.common.machine;

import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * 撕裂基座方块（原作 {@code BlockRendingPedestal extends BlockContainer implements IEnergyBlock}，
 * 继承自 {@code BlockTiltablePedestal}）。
 * <p>
 * 与其它机器的唯一区别是多一个 {@link MachineBlock#TILTED} 布尔：放置时按玩家朝向算出
 * {@code floor(yaw * 16 / 360 + 0.5) & 15}，{@code % 4 == 0} 才摆正，否则用倾斜模型。
 */
public class RendingPedestalBlock extends MachineBlock {

    public RendingPedestalBlock(Properties properties) {
        super(properties, MachineKind.RENDING_PEDESTAL);
        // BooleanProperty 的默认值是集合里的第一个（1.21 里是 true），原作默认是 tilted=false，这里显式压回。
        this.registerDefaultState(this.defaultBlockState().setValue(TILTED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(TILTED);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite())
                .setValue(ACTIVE, false);
        int i = Mth.floor(context.getRotation() * 16.0F / 360.0F + 0.5D) & 15;
        return state.setValue(TILTED, i % 4 != 0);
    }
}
