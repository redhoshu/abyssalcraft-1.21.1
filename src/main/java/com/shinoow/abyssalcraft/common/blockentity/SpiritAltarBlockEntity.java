package com.shinoow.abyssalcraft.common.blockentity;

import com.shinoow.abyssalcraft.common.transfer.TransferConfig;
import com.shinoow.abyssalcraft.common.transfer.TransferData;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 灵魂祭坛，逐项对照原作 {@code common/blocks/tile/TileEntitySpiritAltar}：
 * <ul>
 *   <li>每 20 tick 把 32 格内所有「被灵魂石板配置过」的方块上的货搬向线路终点</li>
 *   <li>路上生成灵魂粒子（对应原作 {@code EntitySpiritItem} 的飞行体）</li>
 *   <li>灵魂石板右键：潜行=显示线路，模式 0=重新扫描，1=开关，2=清空</li>
 * </ul>
 */
public class SpiritAltarBlockEntity extends BlockEntity {

    private static final int SCAN_RADIUS = 16;
    private static final DustParticleOptions ROUTE_DUST =
            new DustParticleOptions(new org.joml.Vector3f(1.0F, 0.2F, 0.2F), 0.8F);

    private boolean enabled;
    private int lastInFlight;

    public SpiritAltarBlockEntity(BlockPos pos, BlockState state) {
        super(com.shinoow.abyssalcraft.registry.ACBlockEntities.SPIRIT_ALTAR.get(), pos, state);
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SpiritAltarBlockEntity altar) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        TransferData data = TransferData.get(server.getServer());
        data.tickLevel(server);
        if (server.getGameTime() % 20L != 0L) {
            return;
        }
        if (altar.enabled) {
            altar.pump(server, data);
        }
    }

    /** 原作 {@code TileEntitySpiritAltar#update}：从每个被配置方块的起点抽 1 件货发往终点。 */
    private void pump(ServerLevel level, TransferData data) {
        BlockPos center = this.getBlockPos();
        int launched = 0;
        for (BlockPos origin : data.configuredAround(level.dimension(), center)) {
            TransferData.Holder holder = data.holder(level.dimension(), origin, false);
            if (holder == null || holder.configs.isEmpty() || !holder.running) {
                continue;
            }
            for (TransferConfig config : holder.configs) {
                if (!config.origin().equals(origin)) {
                    continue;
                }
                IItemHandler source = TransferData.handlerAt(level, origin, config.exitFacing());
                if (source == null) {
                    continue;
                }
                ItemStack candidate = findMatch(source, config);
                if (candidate.isEmpty()) {
                    continue;
                }
                IItemHandler destination = TransferData.handlerAt(level, config.destination(), config.entryFacing());
                if (destination == null) {
                    continue;
                }
                if (!ItemHandlerHelper.insertItem(destination, candidate.copyWithCount(1), true).isEmpty()) {
                    continue;
                }
                ItemStack extracted = extractOne(source, candidate);
                if (extracted.isEmpty()) {
                    continue;
                }
                data.launch(level, config, extracted);
                launched++;
            }
        }
        if (launched > 0) {
            level.sendParticles(ParticleTypes.SOUL, center.getX() + 0.5D, center.getY() + 1.2D, center.getZ() + 0.5D,
                    4, 0.3D, 0.2D, 0.3D, 0.01D);
        }
        this.lastInFlight = data.inFlight();
    }

    private static ItemStack findMatch(IItemHandler handler, TransferConfig config) {
        for (int slot = 0; slot < handler.getSlots(); ++slot) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (!stack.isEmpty() && config.matches(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack extractOne(IItemHandler handler, ItemStack like) {
        for (int slot = 0; slot < handler.getSlots(); ++slot) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, like)) {
                return handler.extractItem(slot, 1, false);
            }
        }
        return ItemStack.EMPTY;
    }

    /** 灵魂石板右键祭坛，对应原作 {@code spiritTabletToggle}。 */
    public void spiritTabletToggle(ServerPlayer player, int mode) {
        if (!(this.level instanceof ServerLevel level)) {
            return;
        }
        TransferData data = TransferData.get(level.getServer());
        BlockPos center = this.getBlockPos();
        if (player.isShiftKeyDown()) {
            int routes = 0;
            for (BlockPos origin : data.configuredAround(level.dimension(), center)) {
                TransferData.Holder holder = data.holder(level.dimension(), origin, false);
                if (holder == null) {
                    continue;
                }
                for (TransferConfig config : holder.configs) {
                    drawRoute(level, config.route());
                    routes++;
                }
            }
            player.displayClientMessage(Component.translatable("message.spiritaltar.1"), true);
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[SPIRIT] 显示线路 数={}", routes);
            return;
        }
        switch (mode) {
            case 0 -> {
                player.displayClientMessage(Component.translatable("message.spiritaltar.2"), true);
                com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[SPIRIT] 重新扫描 配置数={}",
                        data.configuredAround(level.dimension(), center).size());
            }
            case 1 -> {
                this.enabled = !this.enabled;
                data.toggleAround(level.dimension(), center, this.enabled);
                this.setChanged();
                level.sendParticles(this.enabled ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.ANGRY_VILLAGER,
                        center.getX() + 0.5D, center.getY() + 1.0D, center.getZ() + 0.5D, 6, 0.2D, 0.2D, 0.2D, 0.0D);
                player.displayClientMessage(Component.translatable(
                        this.enabled ? "message.spiritaltar.3" : "message.spiritaltar.4"), true);
                com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[SPIRIT] 传输开关={}", this.enabled);
            }
            case 2 -> {
                int cleared = data.clearAround(level.dimension(), center);
                player.displayClientMessage(Component.translatable("message.spiritaltar.5"), true);
                com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[SPIRIT] 清空线路 方块数={}", cleared);
            }
            default -> {
            }
        }
    }

    /** 沿线路撒一条红色粒子线（原作客户端用 ParticleUtil 画同样的事）。 */
    private static void drawRoute(ServerLevel level, List<BlockPos> route) {
        for (int i = 0; i < route.size() - 1; ++i) {
            BlockPos from = route.get(i);
            BlockPos to = route.get(i + 1);
            int steps = Math.max(2, (int) Math.sqrt(from.distSqr(to)) * 4);
            for (int s = 0; s <= steps; ++s) {
                double t = (double) s / steps;
                double x = from.getX() + 0.5D + (to.getX() - from.getX()) * t;
                double y = from.getY() + 1.0D + (to.getY() - from.getY()) * t;
                double z = from.getZ() + 0.5D + (to.getZ() - from.getZ()) * t;
                level.sendParticles(ROUTE_DUST, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        BlockPos last = route.get(route.size() - 1);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, last.getX() + 0.5D, last.getY() + 1.5D,
                last.getZ() + 0.5D, 3, 0.1D, 0.1D, 0.1D, 0.0D);
    }

    public int lastInFlight() {
        return this.lastInFlight;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Enabled", this.enabled);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.enabled = tag.getBoolean("Enabled");
    }
}
