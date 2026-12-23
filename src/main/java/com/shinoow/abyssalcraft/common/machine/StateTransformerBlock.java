package com.shinoow.abyssalcraft.common.machine;

import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * 状态转换器方块（原作 {@code BlockStateTransformer}）。
 * <p>
 * 与其它机器的唯一区别是多一个 {@link #TABLET} 布尔，对应原作
 * {@code BlockStateTransformer#getActualState}：槽 0 里有石板时为真，
 * blockstates 的 {@code tablet=true} 变体会在基座上叠一份 {@code stonetablet} 子模型。
 * 该状态由 {@link MachineBlockEntity#syncTabletState()} 在槽位内容变化时同步。
 */
public class StateTransformerBlock extends MachineBlock {

    /** 原作 {@code BlockStateTransformer.TABLET}：槽 0 是否有石板。 */
    public static final BooleanProperty TABLET = BooleanProperty.create("tablet");

    public StateTransformerBlock(Properties properties) {
        super(properties, MachineKind.STATE_TRANSFORMER);
        // BooleanProperty 的默认值是集合里的第一个（1.21 里是 true），原作默认 tablet=false，这里显式压回。
        this.registerDefaultState(this.defaultBlockState().setValue(TABLET, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(TABLET);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite())
                .setValue(ACTIVE, false)
                .setValue(TABLET, false);
    }
}
