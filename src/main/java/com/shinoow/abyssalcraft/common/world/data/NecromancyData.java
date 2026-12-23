package com.shinoow.abyssalcraft.common.world.data;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * 原作 {@code NecromancyWorldSavedData}：死灵法术存尸册。
 * <p>
 * 任何**有名字**的非 Boss 生物死掉时，它的整份 NBT 会按名字存在这里，
 * 并在存档里额外记一个 {@code ResurrectionRitualCrystalSize}（0 = 结晶碎片、1 = 结晶、2 = 结晶簇），
 * 表示复活它需要摆多大的元素结晶。之后拿写着这个名字的命名牌做「黑暗复活」仪式就能把它拉回来。
 * <p>
 * 存档格式沿用原作：{@code Data} 下一个「名字 → 该名字的所有尸体 NBT 列表」的复合标签。
 */
public class NecromancyData extends SavedData {

    public static final String DATA_NAME = "abyssalcraft_necromancy_data";

    private final Map<String, CompoundTag> entries = new LinkedHashMap<>();

    public static NecromancyData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(NecromancyData::new, (tag, provider) -> load(tag), null),
                DATA_NAME);
    }

    /** 原作按身高算复活所需结晶尺寸：≥1.5 用簇、≥0.75 用整块、其余用碎片。 */
    public static int sizeForHeight(float height) {
        if (height >= 1.5F) {
            return 2;
        }
        if (height >= 0.75F) {
            return 1;
        }
        return 0;
    }

    /** 原作 {@code storeData}：存一具尸体，并写入它复活所需的结晶尺寸。 */
    public void store(String name, CompoundTag data, int size) {
        data.putInt("ResurrectionRitualCrystalSize", size);
        this.entries.put(name, data);
        this.setDirty();
    }

    /** 原作 {@code getDataForName}：按名字取尸体 NBT，取不到返回 null。 */
    public CompoundTag getDataForName(String name) {
        return this.entries.get(name);
    }

    /** 原作 {@code clearEntry}：复活成功后把这具尸体从册子上划掉。 */
    public void clearEntry(String name) {
        if (this.entries.remove(name) != null) {
            this.setDirty();
        }
    }

    public Map<String, CompoundTag> getEntries() {
        return this.entries;
    }

    public static NecromancyData load(CompoundTag tag) {
        NecromancyData data = new NecromancyData();
        if (tag.contains("Data", Tag.TAG_COMPOUND)) {
            CompoundTag all = tag.getCompound("Data");
            for (String name : all.getAllKeys()) {
                ListTag list = all.getList(name, Tag.TAG_COMPOUND);
                // 原作同名多具尸体只保留最后一具（getDataForName 取第一个匹配），这里同样后写覆盖先写
                for (int i = 0; i < list.size(); i++) {
                    data.entries.put(name, list.getCompound(i));
                }
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        tag.putInt("Version", 1);
        CompoundTag all = new CompoundTag();
        for (Map.Entry<String, CompoundTag> entry : this.entries.entrySet()) {
            ListTag list = new ListTag();
            list.add(entry.getValue());
            all.put(entry.getKey(), list);
        }
        tag.put("Data", all);
        return tag;
    }
}
