package com.shinoow.abyssalcraft.common.block;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.common.blockentity.PeRelayBlockEntity;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;

/**
 * 能量继电器方块（原作 {@code BlockEnergyRelay}：500 PE / 范围 4 / 无 tier）。
 * <p>
 * 原作它是 {@code BlockContainer implements IEnergyRelayBlock}，也就是「可存 PE 的方块」：
 * {@code getMaxEnergy(stack)} 500、{@code getRange()} 4，破坏时通过 {@code IEnergyBlock}
 * 把缓冲写进掉落物、放置时读回。这三样本仓此前都没有（容量 10000、物品是普通 BlockItem）。
 */
public class PeRelayBlock extends BaseEntityBlock implements com.shinoow.abyssalcraft.common.energy.PeCapacitySource {

    public static final MapCodec<PeRelayBlock> CODEC = simpleCodec(PeRelayBlock::new);

    /** 原作 {@code BlockEnergyRelay.FACING}：中继器的朝向，收 / 发都靠它。默认北。 */
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;

    public PeRelayBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** 原作 {@code BlockEnergyRelay#getBoundingBox}：6 向各自的薄盒子，不是整格。 */
    @Override
    protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state,
                                                                 net.minecraft.world.level.BlockGetter level,
                                                                 BlockPos pos,
                                                                 net.minecraft.world.phys.shapes.CollisionContext context) {
        return PeRelayShapes.of(state.getValue(FACING));
    }

    /** 原作 {@code getStateForPlacement(...).withProperty(FACING, facing)}：朝向 = 玩家点中的那个面。 */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace());
    }

    /**
     * 原作 {@code onBlockActivated}：空手右键把朝向轮转一格，方块实体原样保留。
     * 它没有 GUI，右键就是转方向。
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide) {
            level.setBlock(pos, state.cycle(FACING), 3);
        }
        return InteractionResult.SUCCESS;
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
    public int peCapacity() {
        return PeRelayBlockEntity.CAPACITY;
    }

    @Override
    public int peTier() {
        return 0;
    }

    /** 原作 {@code BlockEnergyRelay#getRange} = 4。 */
    @Override
    public int peRange() {
        return 4;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PeRelayBlockEntity(pos, state);
    }

    /** 原作 relay 是 {@code IEnergyBlock}：破坏时把缓冲里的 PE 写进掉落物。 */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        ItemStack stack = new ItemStack(this);
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof PeRelayBlockEntity relay
                && relay.getContainedEnergy() > 0.0F) {
            CompoundTag tag = new CompoundTag();
            tag.putFloat("PotEnergy", relay.getContainedEnergy());
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
        return List.of(stack);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
                            ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (tag.isEmpty()) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof PeRelayBlockEntity relay) {
            relay.setEnergy(tag.getFloat("PotEnergy"));
            relay.setChanged();
        }
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                 BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ACBlockEntities.PE_RELAY.get(), PeRelayBlockEntity::serverTick);
    }
}
