package com.shinoow.abyssalcraft.common.world;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;

/**
 * 深渊要塞「已探索」记录（移植原作 {@code MapGenAbyStronghold.Start#isExplored} +
 * {@code MapGenStructureData} 那套按世界存盘的数据）。
 * <p>
 * 原作逻辑链：挖掉恐惧之地蕴能石（PSDL）→ 该要塞被标记为已探索；
 * 再用蕴能石追踪器时，只飞向**最近的未探索**要塞。
 * 1.21 的结构没有这个标志位，所以单独存一份「已探索要塞所在区块」的集合。
 * </p>
 */
public final class ACStrongholdExplored extends SavedData {

    private static final String DATA_NAME = AbyssalCraft.MOD_ID + "_aby_strongholds_explored";

    /** 已探索要塞所在区块的 long 编码（{@link net.minecraft.world.level.ChunkPos#toLong}）。 */
    private final Set<Long> explored = new HashSet<>();

    private ACStrongholdExplored() {
    }

    private ACStrongholdExplored(Set<Long> explored) {
        this.explored.addAll(explored);
    }

    public static ACStrongholdExplored get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(ACStrongholdExplored::new, ACStrongholdExplored::load, DataFixTypes.SAVED_DATA_MAP_DATA),
                DATA_NAME);
    }

    static ACStrongholdExplored load(CompoundTag tag, HolderLookup.Provider registries) {
        Set<Long> set = new HashSet<>();
        for (long value : tag.getLongArray("Explored")) {
            set.add(value);
        }
        return new ACStrongholdExplored(set);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        long[] array = new long[this.explored.size()];
        int index = 0;
        for (long value : this.explored) {
            array[index++] = value;
        }
        tag.putLongArray("Explored", array);
        return tag;
    }

    public boolean isExplored(BlockPos pos) {
        return this.explored.contains(net.minecraft.world.level.ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4));
    }

    /** 标记该坐标所在区块的要塞为已探索（原作 {@code Start#setExplored(true)}）。 */
    public void markExplored(BlockPos pos) {
        if (this.explored.add(net.minecraft.world.level.ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4))) {
            setDirty();
        }
    }
}
