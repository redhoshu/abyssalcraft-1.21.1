package com.shinoow.abyssalcraft.common.blockentity;

import com.shinoow.abyssalcraft.api.energy.IEnergyContainer;
import com.shinoow.abyssalcraft.common.capability.ACCapabilities;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.energy.PeDeviceKind;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * PE 网络机器的方块实体。
 * <p>
 * 对应原作 {@code TileEntityEnergyPedestal / EnergyCollector / EnergyRelay / EnergyContainer}：
 * 统一存 PE，按种类决定容量、自产速度与推送/抽取行为。
 * <p>
 * <b>补给链路</b>（原作 1:1）：雕像（能量操纵器）→ 能量收集器 → 能量中继器（每 20 tick 从背面抽 10、
 * 每 40 tick 往正面推 20）→ 能量基座（放上去的 PE 物品按 20/tick 充能）→ 死灵之书。
 */
public class PeDeviceBlockEntity extends BlockEntity implements IEnergyContainer {

    /** 基座每 tick 往物品里灌的 PE（原作 {@code PEUtils.transferPEFromContainer(item, this, 20)}）。 */
    private static final float PEDESTAL_CHARGE = 20.0F;

    private PeDeviceKind kind;
    private float energy;
    private ItemStack stored = ItemStack.EMPTY;
    /** 原作 {@code ticksExisted}：只存在内存里，加载后重新摇 0~99 的初值。 */
    private int ticksExisted = -1;

    public PeDeviceBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, resolveKind(state));
    }

    public PeDeviceBlockEntity(BlockPos pos, BlockState state, PeDeviceKind kind) {
        super(ACBlockEntities.PE_DEVICE.get(), pos, state);
        this.kind = kind;
    }

    private static PeDeviceKind resolveKind(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof com.shinoow.abyssalcraft.common.block.PeDeviceBlock device) {
            return device.kind();
        }
        return PeDeviceKind.PEDESTAL;
    }

    public PeDeviceKind kind() {
        return kind;
    }

    /** 基座上放的物品（只有基座用）。 */
    public ItemStack getStored() {
        return stored;
    }

    public void setStored(ItemStack stack) {
        this.stored = stack;
        setChanged();
    }

    @Override
    public float getContainedEnergy() {
        return energy;
    }

    /** 容量问方块（原作把容量写在方块类上，四个维度款各不同，见 {@code PeDeviceBlock#peCapacity()}）。 */
    private int maxEnergy() {
        Block block = getBlockState().getBlock();
        if (block instanceof com.shinoow.abyssalcraft.common.block.PeDeviceBlock device) {
            return device.peCapacity();
        }
        return kind.capacity();
    }

    @Override
    public int getMaxEnergy() {
        return maxEnergy();
    }

    @Override
    public void setEnergy(float value) {
        float clamped = Mth.clamp(value, 0.0F, maxEnergy());
        if (clamped != energy) {
            energy = clamped;
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("Pe", energy);
        tag.putString("Kind", kind.getSerializedName());
        if (!stored.isEmpty()) {
            tag.put("Stored", stored.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy = tag.getFloat("Pe");
        if (tag.contains("Kind")) {
            for (PeDeviceKind candidate : PeDeviceKind.values()) {
                if (candidate.getSerializedName().equals(tag.getString("Kind"))) {
                    kind = candidate;
                }
            }
        }
        stored = tag.contains("Stored")
                ? ItemStack.parse(registries, tag.getCompound("Stored")).orElse(ItemStack.EMPTY)
                : ItemStack.EMPTY;
    }

    /** 服务端 tick：收集器自产、基座给物品充电、中继器抽/推。 */
    public static void serverTick(Level level, BlockPos pos, BlockState state, PeDeviceBlockEntity device) {
        if (level.isClientSide) {
            return;
        }
        long time = level.getGameTime();
        if (Boolean.getBoolean("abyssalcraft.enchantprobe") && time % 100L == 0L) {
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[ENCHTEST] 设备 tick {} {} PE={} 存放={}",
                    pos, device.kind, device.energy, device.stored.isEmpty() ? "EMPTY" : device.stored.getItem());
        }
        float generation = device.kind.generation();
        if (generation > 0.0F && device.energy < device.getMaxEnergy()) {
            // 收集器按 20 tick 结算一次，避免每 tick setChanged。
            if (time % 20L == 0L) {
                device.setEnergy(device.energy + generation * 20.0F);
            }
        }
        if (device.kind == PeDeviceKind.PEDESTAL) {
            device.chargeStored();
        }
        if (device.kind != PeDeviceKind.RELAY) {
            return;
        }
        // ---- 以下逐条对齐原作 TileEntityEnergyRelay#update ----
        // 1) 通电整台停摆（连计时器都不走）
        if (level.hasNeighborSignal(pos)) {
            return;
        }
        // 2) 计时器初值 rand.nextInt(100)，一排中继器不会同拍开火
        if (device.ticksExisted < 0) {
            device.ticksExisted = level.random.nextInt(100);
        }
        device.ticksExisted++;
        Direction facing = state.hasProperty(com.shinoow.abyssalcraft.common.block.PeDeviceBlock.FACING)
                ? state.getValue(com.shinoow.abyssalcraft.common.block.PeDeviceBlock.FACING)
                : Direction.NORTH;
        int deviceTier = state.getBlock() instanceof com.shinoow.abyssalcraft.common.energy.PeCapacitySource source
                ? source.peTier()
                : 0;
        // 3) 每 20 tick 从背面紧邻一格抽
        if (device.ticksExisted % 20 == 0) {
            com.shinoow.abyssalcraft.common.energy.PeNetwork.collectNearbyPE(device, level, pos,
                    facing.getOpposite(), drainQuanta(deviceTier));
        }
        // 4) 每 40 tick 沿正面按 range 推
        if (device.ticksExisted % 40 == 0 && device.canTransferPE()) {
            device.pushAlong(level, pos, state, facing, deviceTier);
        }
    }

    /** 原作 {@code TileEntityEnergyRelay#getDrainQuanta}：10；tiered 款 {@code 20 + 10*(tier-1)}。 */
    public static float drainQuanta(int tier) {
        return tier <= 0 ? 10.0F : 20.0F + 10.0F * (tier - 1);
    }

    /** 原作 {@code TileEntityTieredEnergyRelay#getTransferQuanta}：20；tiered 款 {@code 30 + 10*(tier-1)}。 */
    public static float transferQuanta(int tier) {
        return tier <= 0 ? 20.0F : 30.0F + 10.0F * (tier - 1);
    }

    /** 沿朝向、按 {@code peRange()} 格找目标容器推 PE（原作 {@code transferPE(facing, quanta)}）。 */
    private void pushAlong(Level level, BlockPos pos, BlockState state, Direction facing, int tier) {
        int range = state.getBlock() instanceof com.shinoow.abyssalcraft.common.energy.PeCapacitySource source
                ? source.peRange()
                : 4;
        float moved = com.shinoow.abyssalcraft.common.energy.PeNetwork.transferPE(this, level, pos, facing, range,
                transferQuanta(tier));
        if (moved > 0.0F && level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            IEnergyContainer target = com.shinoow.abyssalcraft.common.energy.PeNetwork
                    .getContainer(level, pos, facing, range);
            if (target instanceof BlockEntity blockEntity) {
                com.shinoow.abyssalcraft.common.util.ACPeStreamFx.spawn(serverLevel, pos, blockEntity.getBlockPos());
            }
        }
    }

    /** 基座：每 tick 把 20 PE 灌进放在上面的物品（原作 pedestal 的核心行为）。 */
    private void chargeStored() {
        if (stored.isEmpty() || energy <= 0.0F || !ItemPE.accepts(stored)) {
            return;
        }
        float space = ItemPE.capacity(stored) - ItemPE.get(stored);
        if (space <= 0.0F) {
            return;
        }
        float moved = Math.min(PEDESTAL_CHARGE, Math.min(energy, space));
        if (moved <= 0.0F) {
            return;
        }
        ItemPE.add(stored, moved);
        setEnergy(energy - moved);
        setChanged();
    }

}

