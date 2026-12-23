package com.shinoow.abyssalcraft.common.blockentity;

import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 仪式基座（原作 {@code TileEntityRitualPedestal}）：只存一件供品。
 */
public class RitualPedestalBlockEntity extends BlockEntity implements ItemDisplayHolder {

    private ItemStack stored = ItemStack.EMPTY;

    /**
     * 原作基座单独记 {@code itemID/itemMeta}：供品被仪式吃掉后堆栈会被清空，
     * 但粒子还要继续用它的图标，所以这里留一份“上一次摆上去的东西”。
     */
    private ItemStack particleStack = ItemStack.EMPTY;

    /** 客户端找到的祭坛坐标（原作 {@code altarPos}，由祭坛 setAltar 写入，这里客户端自己扫）。 */
    private BlockPos altarPos;
    private int altarScanCooldown;

    public RitualPedestalBlockEntity(BlockPos pos, BlockState state) {
        super(ACBlockEntities.RITUAL_PEDESTAL.get(), pos, state);
    }

    public ItemStack getStored() {
        return stored;
    }

    public ItemStack getParticleStack() {
        return particleStack.isEmpty() ? stored : particleStack;
    }

    public BlockPos getAltarPos() {
        return altarPos;
    }

    public void setAltarPos(BlockPos pos) {
        this.altarPos = pos;
    }

    /** 每 20 tick 扫一次半径 10 内最近的仪式祭坛（原作由祭坛主动登记，1.21 走客户端自查更稳）。 */
    private void rescanAltar(Level level) {
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-10, -3, -10), worldPosition.offset(10, 3, 10))) {
            if (level.getBlockEntity(p) instanceof RitualAltarBlockEntity) {
                double dist = p.distSqr(worldPosition);
                if (dist < bestDist) {
                    bestDist = dist;
                    best = p.immutable();
                }
            }
        }
        this.altarPos = best;
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, RitualPedestalBlockEntity pedestal) {
        if (--pedestal.altarScanCooldown <= 0 || pedestal.altarPos == null) {
            pedestal.altarScanCooldown = 20;
            pedestal.rescanAltar(level);
        }
        com.shinoow.abyssalcraft.client.RitualPedestalClientFx.tick(level, pos, pedestal);
    }

    /**
     * 客户端自己的仪式计时（原作 {@code getRitualCooldown()}）。
     * <p>祭坛的 {@code timer} 只在开始/结束时同步一次，客户端期间不会变，
     * 所以 SPRINKLER / PE_STREAM 这两种按冷却取模的粒子必须用客户端自增的计数。</p>
     */
    private int ritualTicks;

    public int getRitualCooldown() {
        return ritualTicks;
    }

    /** 由客户端粒子逻辑每 tick 调一次：仪式进行中就 +1，否则归零。 */
    public void advanceRitualCooldown(boolean performing) {
        ritualTicks = performing ? ritualTicks + 1 : 0;
    }

    public void setStored(ItemStack stack) {
        this.stored = stack;
        if (!stack.isEmpty()) {
            this.particleStack = stack.copyWithCount(1);
        }
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public ItemStack getDisplayedItem() {
        return stored;
    }

    @Override
    public float getDisplayHeight() {
        return 1.15F;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!stored.isEmpty()) {
            tag.put("Item", stored.save(registries));
        }
        if (!particleStack.isEmpty()) {
            tag.put("ParticleItem", particleStack.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        stored = tag.contains("Item") ? ItemStack.parseOptional(registries, tag.getCompound("Item")) : ItemStack.EMPTY;
        particleStack = tag.contains("ParticleItem")
                ? ItemStack.parseOptional(registries, tag.getCompound("ParticleItem"))
                : stored.copyWithCount(stored.isEmpty() ? 0 : 1);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    /**
     * 关键：{@code BlockEntity#getUpdatePacket()} 默认返回 null，只覆盖 {@code getUpdateTag}
     * 的话服务端 {@code sendBlockUpdated} 根本发不出包，客户端要等区块重载才知道基座上摆了东西——
     * 表现就是「供品放上去看不见，退出重进才出现」。
     */
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
