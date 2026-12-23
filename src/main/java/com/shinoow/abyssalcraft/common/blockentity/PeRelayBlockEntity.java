package com.shinoow.abyssalcraft.common.blockentity;

import com.shinoow.abyssalcraft.api.energy.IEnergyContainer;
import com.shinoow.abyssalcraft.common.block.PeRelayBlock;
import com.shinoow.abyssalcraft.common.energy.PeCapacitySource;
import com.shinoow.abyssalcraft.common.energy.PeNetwork;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 能量继电器方块实体（原作 {@code TileEntityEnergyRelay} 逐行对齐）。
 * <p>
 * 原作的节奏：
 * <ul>
 *   <li>通电（{@code world.isBlockPowered}）整台停摆，连计时器都不走；</li>
 *   <li>每 20 tick：从 {@code FACING} 的**背面**紧邻一格抽 10 PE；</li>
 *   <li>每 40 tick：若自己还有货，沿 {@code FACING} 方向、{@code getRange()=4} 格内找一个容器推 20 PE
 *       （中间被整块方块挡住就不传）；</li>
 *   <li>计时器初值是 {@code rand.nextInt(100)}，所以一排中继器不会同拍开火。</li>
 * </ul>
 */
public class PeRelayBlockEntity extends BlockEntity implements IEnergyContainer {

    /** 原作 {@code BlockEnergyRelay#getMaxEnergy} = 500。 */
    public static final int CAPACITY = 500;
    /** 原作 {@code TileEntityEnergyRelay#getDrainQuanta} = 10。 */
    public static final float DRAIN_QUANTA = 10.0F;
    /** 原作 {@code TileEntityEnergyRelay#getTransferQuanta} = 20。 */
    public static final float TRANSFER_QUANTA = 20.0F;

    private float energy;
    /** 原作 {@code ticksExisted}：只在内存里，加载后重新摇一个 0~99 的初值。 */
    private int ticksExisted = -1;

    public PeRelayBlockEntity(BlockPos pos, BlockState state) {
        super(ACBlockEntities.PE_RELAY.get(), pos, state);
    }

    @Override
    public float getContainedEnergy() {
        return energy;
    }

    @Override
    public int getMaxEnergy() {
        return CAPACITY;
    }

    @Override
    public void setEnergy(float value) {
        float clamped = Mth.clamp(value, 0.0F, CAPACITY);
        if (clamped != energy) {
            energy = clamped;
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("Pe", energy);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy = tag.getFloat("Pe");
    }

    /** 服务端 tick（原作 {@code update()}）。 */
    public static void serverTick(Level level, BlockPos pos, BlockState state, PeRelayBlockEntity relay) {
        if (level.isClientSide) {
            return;
        }
        // 原作 update() 第一句：通电就整个 return，ticksExisted 也不累加
        if (level.hasNeighborSignal(pos)) {
            return;
        }
        if (relay.ticksExisted < 0) {
            relay.ticksExisted = level.random.nextInt(100);
        }
        relay.ticksExisted++;

        Direction facing = state.hasProperty(PeRelayBlock.FACING)
                ? state.getValue(PeRelayBlock.FACING)
                : Direction.NORTH;

        if (relay.ticksExisted % 20 == 0) {
            // 从背面收（原作 FACING.getOpposite()，距离 1）
            PeNetwork.collectNearbyPE(relay, level, pos, facing.getOpposite(), DRAIN_QUANTA);
        }
        if (relay.ticksExisted % 40 == 0 && relay.canTransferPE()) {
            relay.transferPE(level, pos, state, facing);
        }
    }

    /** 原作 {@code transferPE(FACING, getTransferQuanta())}。 */
    private void transferPE(Level level, BlockPos pos, BlockState state, Direction facing) {
        int range = state.getBlock() instanceof PeCapacitySource source ? source.peRange() : 4;
        float moved = PeNetwork.transferPE(this, level, pos, facing, range, TRANSFER_QUANTA);
        if (moved > 0.0F && level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            // 原作成功后无条件 spawnPEStream(pos, container.getPos())
            IEnergyContainer target = PeNetwork.getContainer(level, pos, facing, range);
            if (target instanceof BlockEntity blockEntity) {
                com.shinoow.abyssalcraft.common.util.ACPeStreamFx.spawn(serverLevel, pos, blockEntity.getBlockPos());
            }
        }
    }
}
