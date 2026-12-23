package com.shinoow.abyssalcraft.common.transfer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 灵魂物品传输的世界数据，对应原作挂在方块上的 {@code ItemTransferCapability}。
 *
 * <p>原作把「传输线路 + 开关」挂在方块实体的 capability 上；1.21 的自定义 capability 只能注册给
 * 自己的方块实体，没法覆盖原版箱子，所以这里改成按维度 + 坐标存在世界存档里（玩家可见行为一致：</p>
 * <ul>
 *   <li>任意带物品栏的方块都能被配置线路</li>
 *   <li>灵魂祭坛按线路搬货，路上有灵魂粒子</li>
 *   <li>开关与清除作用于 32 格内所有被配置过的方块</li>
 * </ul>
 */
public final class TransferData extends SavedData {

    private static final String DATA_NAME = "abyssalcraft_spirit_transfer";

    /** 传输飞行速度：每 tick 走的格数（原作 EntitySpiritItem 大约 0.2~0.4）。 */
    private static final double FLIGHT_SPEED = 0.35D;

    private final Map<String, Holder> holders = new HashMap<>();
    private final List<Transit> transits = new ArrayList<>();

    public static TransferData get(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        return overworld.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(TransferData::new, TransferData::load), DATA_NAME);
    }

    private static String key(ResourceKey<Level> dimension, BlockPos pos) {
        return dimension.location() + "@" + pos.asLong();
    }

    /** 取某个方块上的传输配置；{@code create} 为 true 时不存在就建一个空壳。 */
    public Holder holder(ResourceKey<Level> dimension, BlockPos pos, boolean create) {
        String key = key(dimension, pos);
        Holder holder = this.holders.get(key);
        if (holder == null && create) {
            holder = new Holder();
            this.holders.put(key, holder);
            this.setDirty();
        }
        return holder;
    }

    public Map<String, Holder> holders() {
        return this.holders;
    }

    /** 灵魂祭坛「清除所有路径」：作用于 32 格内所有被配置过的方块。 */
    public int clearAround(ResourceKey<Level> dimension, BlockPos center) {
        int cleared = 0;
        Iterator<Map.Entry<String, Holder>> it = this.holders.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Holder> entry = it.next();
            BlockPos pos = posOf(entry.getKey());
            if (pos == null || !entry.getKey().startsWith(dimension.location() + "@")) {
                continue;
            }
            if (pos.distManhattan(center) <= 48 && !entry.getValue().configs.isEmpty()) {
                entry.getValue().configs.clear();
                cleared++;
            }
        }
        if (cleared > 0) {
            this.setDirty();
        }
        return cleared;
    }

    /** 灵魂祭坛「切换传输」：作用于 32 格内所有被配置过的方块，返回是否开启。 */
    public boolean toggleAround(ResourceKey<Level> dimension, BlockPos center, boolean enable) {
        for (Map.Entry<String, Holder> entry : this.holders.entrySet()) {
            BlockPos pos = posOf(entry.getKey());
            if (pos == null || !entry.getKey().startsWith(dimension.location() + "@")) {
                continue;
            }
            if (pos.distManhattan(center) <= 48) {
                entry.getValue().running = enable;
            }
        }
        this.setDirty();
        return enable;
    }

    /** 所有被配置过的方块坐标（供灵魂祭坛显示路径）。 */
    public List<BlockPos> configuredAround(ResourceKey<Level> dimension, BlockPos center) {
        List<BlockPos> result = new ArrayList<>();
        for (Map.Entry<String, Holder> entry : this.holders.entrySet()) {
            BlockPos pos = posOf(entry.getKey());
            if (pos != null && entry.getKey().startsWith(dimension.location() + "@")
                    && pos.distManhattan(center) <= 48 && !entry.getValue().configs.isEmpty()) {
                result.add(pos);
            }
        }
        return result;
    }

    private static BlockPos posOf(String key) {
        int at = key.lastIndexOf('@');
        if (at < 0) {
            return null;
        }
        try {
            return BlockPos.of(Long.parseLong(key.substring(at + 1)));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** 灵魂祭坛每 tick 调用：推进在途物品。 */
    public void tickLevel(ServerLevel level) {
        if (this.transits.isEmpty()) {
            return;
        }
        Iterator<Transit> it = this.transits.iterator();
        boolean dirty = false;
        while (it.hasNext()) {
            Transit transit = it.next();
            if (!transit.dimension.equals(level.dimension())) {
                continue;
            }
            dirty |= transit.tick(level);
            if (transit.done) {
                it.remove();
                dirty = true;
            }
        }
        if (dirty) {
            this.setDirty();
        }
    }

    /** 灵魂祭坛搬货：从配置的起点抽 1 个匹配过滤的物品，生成一个在途灵魂。 */
    public void launch(ServerLevel level, TransferConfig config, ItemStack stack) {
        this.transits.add(new Transit(level.dimension(), config, stack.copyWithCount(1)));
        this.setDirty();
    }

    public int inFlight() {
        return this.transits.size();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag holderTag = new ListTag();
        for (Map.Entry<String, Holder> entry : this.holders.entrySet()) {
            if (entry.getValue().configs.isEmpty()) {
                continue;
            }
            CompoundTag one = new CompoundTag();
            one.putString("Where", entry.getKey());
            one.putBoolean("Running", entry.getValue().running);
            ListTag configs = new ListTag();
            for (TransferConfig config : entry.getValue().configs) {
                configs.add(config.save(registries));
            }
            one.put("Configs", configs);
            holderTag.add(one);
        }
        tag.put("Holders", holderTag);
        return tag;
    }

    public static TransferData load(CompoundTag tag, HolderLookup.Provider registries) {
        TransferData data = new TransferData();
        ListTag holderTag = tag.getList("Holders", Tag.TAG_COMPOUND);
        for (int i = 0; i < holderTag.size(); ++i) {
            CompoundTag one = holderTag.getCompound(i);
            Holder holder = new Holder();
            holder.running = one.getBoolean("Running");
            ListTag configs = one.getList("Configs", Tag.TAG_COMPOUND);
            for (int j = 0; j < configs.size(); ++j) {
                TransferConfig config = TransferConfig.load(configs.getCompound(j), registries);
                if (config != null) {
                    holder.configs.add(config);
                }
            }
            data.holders.put(one.getString("Where"), holder);
        }
        return data;
    }

    /** 某个方块上的线路与开关。 */
    public static final class Holder {
        public final List<TransferConfig> configs = new ArrayList<>();
        public boolean running = true;
    }

    /** 在途的一件物品：沿线路飞，到终点塞进容器。 */
    private static final class Transit {
        private final ResourceKey<Level> dimension;
        private final List<BlockPos> route;
        private final Direction entryFacing;
        private final ItemStack stack;
        private double progress;
        private boolean done;

        private Transit(ResourceKey<Level> dimension, TransferConfig config, ItemStack stack) {
            this.dimension = dimension;
            this.route = config.route();
            this.entryFacing = config.entryFacing();
            this.stack = stack;
        }

        private boolean tick(ServerLevel level) {
            int last = this.route.size() - 1;
            this.progress += FLIGHT_SPEED;
            int segment = (int) Math.floor(this.progress);
            if (segment > last) {
                this.arrive(level);
                this.done = true;
                return true;
            }
            BlockPos from = this.route.get(Math.max(0, segment - 1));
            BlockPos to = this.route.get(segment);
            double t = this.progress - segment;
            double x = from.getX() + 0.5D + (to.getX() - from.getX()) * t;
            double y = from.getY() + 1.0D + (to.getY() - from.getY()) * t;
            double z = from.getZ() + 0.5D + (to.getZ() - from.getZ()) * t;
            level.sendParticles(ParticleTypes.SOUL, x, y, z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
            level.sendParticles(new DustParticleOptions(new org.joml.Vector3f(0.4F, 0.8F, 1.0F), 0.6F),
                    x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            return this.progress >= last + 1;
        }

        private void arrive(ServerLevel level) {
            BlockPos target = this.route.get(this.route.size() - 1);
            BlockEntity blockEntity = level.getBlockEntity(target);
            if (blockEntity != null) {
                IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, target, this.entryFacing);
                if (handler != null) {
                    ItemStack leftover = ItemHandlerHelper.insertItem(handler, this.stack, false);
                    if (leftover.isEmpty()) {
                        return;
                    }
                    net.minecraft.world.entity.item.ItemEntity drop = new net.minecraft.world.entity.item.ItemEntity(
                            level, target.getX() + 0.5D, target.getY() + 1.0D, target.getZ() + 0.5D, leftover);
                    level.addFreshEntity(drop);
                    return;
                }
            }
            net.minecraft.world.entity.item.ItemEntity drop = new net.minecraft.world.entity.item.ItemEntity(
                    level, target.getX() + 0.5D, target.getY() + 1.0D, target.getZ() + 0.5D, this.stack);
            level.addFreshEntity(drop);
        }
    }

    /** 供灵魂祭坛取容器：优先 capability，其次原版 Container。 */
    public static IItemHandler handlerAt(Level level, BlockPos pos, Direction side) {
        IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
        if (handler != null) {
            return handler;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof Container container) {
            return new net.neoforged.neoforge.items.wrapper.InvWrapper(container);
        }
        return null;
    }
}
