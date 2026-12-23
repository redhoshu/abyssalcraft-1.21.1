package com.shinoow.abyssalcraft.common.worldgen;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 奥莫托「已落坐标」记录表。
 * <p>
 * 对位原作 {@code ChunkGeneratorOmothol#populate}：
 * 每个区块都尝试城市 / 神殿 / 塔 / 仓储，唯一互斥条件来自各自 {@code tooClose}：
 * 城市之间 18 格、神殿之间 200、塔之间 200、仓储之间 300，
 * 并且神殿 / 塔 / 仓储还要额外远离城市 18 格。1.21 的结构生成彼此看不见，
 * 所以把四张表都存在这里，供 {@link ACOmotholCityStructure} 与 {@link ACOmotholLandmarks} 查询。
 * </p>
 */
public final class ACOmotholStructureMemory extends SavedData {

    public static final String CITY = "city";
    public static final String TEMPLE = "temple";
    public static final String TOWER = "tower";
    public static final String STORAGE = "storage";

    private static final String DATA_NAME = AbyssalCraft.MOD_ID + "_omothol_structure_memory";
    private static ACOmotholStructureMemory instance;

    /** 调试统计：各类型地标被尝试 / 被互斥挤掉 / 高度不合法 的次数。 */
    public static final Map<String, Integer> STATS = new java.util.concurrent.ConcurrentHashMap<>();

    private final Map<String, Set<Long>> placed = new HashMap<>();

    private ACOmotholStructureMemory() {
    }

    private ACOmotholStructureMemory(Map<String, Set<Long>> data) {
        data.forEach((kind, set) -> this.placed.computeIfAbsent(kind, k -> new HashSet<>()).addAll(set));
    }

    /** 服务器启动时挂到主世界存档数据上（结构生成阶段拿不到 ServerLevel，只能这样拿实例）。 */
    public static void bind(MinecraftServer server) {
        instance = server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(ACOmotholStructureMemory::new, ACOmotholStructureMemory::load,
                        DataFixTypes.SAVED_DATA_MAP_DATA),
                DATA_NAME);
    }

    static ACOmotholStructureMemory load(CompoundTag tag, HolderLookup.Provider registries) {
        Map<String, Set<Long>> data = new HashMap<>();
        data.put(CITY, read(tag, "Cities"));
        data.put(TEMPLE, read(tag, "Temples"));
        data.put(TOWER, read(tag, "Towers"));
        data.put(STORAGE, read(tag, "Storages"));
        return new ACOmotholStructureMemory(data);
    }

    private static Set<Long> read(CompoundTag tag, String key) {
        Set<Long> set = new HashSet<>();
        for (long value : tag.getLongArray(key)) {
            set.add(value);
        }
        return set;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLongArray("Cities", write(CITY));
        tag.putLongArray("Temples", write(TEMPLE));
        tag.putLongArray("Towers", write(TOWER));
        tag.putLongArray("Storages", write(STORAGE));
        return tag;
    }

    private long[] write(String kind) {
        Set<Long> set = this.placed.get(kind);
        if (set == null) {
            return new long[0];
        }
        long[] array = new long[set.size()];
        int index = 0;
        for (long value : set) {
            array[index++] = value;
        }
        return array;
    }

    /** 城市放下时登记。 */
    public static void markCity(BlockPos pos) {
        markLandmark(CITY, pos);
    }

    /** 任意类型结构放下时登记。 */
    public static void markLandmark(String kind, BlockPos pos) {
        if (instance != null) {
            instance.placed.computeIfAbsent(kind, k -> new HashSet<>());
            if (instance.placed.get(kind).add(pos.asLong())) {
                instance.setDirty();
            }
        }
    }

    /** 该点 {@code radius} 格内是否已有城市（原作 cityGen.tooClose，3D 距离）。 */
    public static boolean cityWithin(BlockPos pos, int radius) {
        return landmarkWithin(CITY, pos, radius);
    }

    /** 已登记的某类结构坐标（调试 / 自检用）。 */
    public static Set<BlockPos> positions(String kind) {
        Set<BlockPos> result = new HashSet<>();
        if (instance == null || instance.placed.get(kind) == null) {
            return result;
        }
        for (long packed : instance.placed.get(kind)) {
            result.add(BlockPos.of(packed));
        }
        return result;
    }

    /** 已登记的某类结构数量（调试 / 自检用）。 */
    public static int count(String kind) {
        return instance == null || instance.placed.get(kind) == null ? 0 : instance.placed.get(kind).size();
    }

    /**
     * 「这条结构拼片是否第一次被处理」——用于跨区块 / 跨存档的幂等守卫。
     * <p>
     * 一块结构拼片会被它相交的每一个区块各调一次 {@code postProcess}，
     * 拼片对象在每次区块生成时又是从存档反序列化出来的新实例，所以不能靠对象字段记状态。
     * </p>
     */
    public static synchronized boolean firstTime(String bucket, long key) {
        if (instance == null) {
            return true;
        }
        Set<Long> set = instance.placed.computeIfAbsent(bucket, k -> new HashSet<>());
        if (set.add(key)) {
            instance.setDirty();
            return true;
        }
        return false;
    }

    /** 该点 {@code radius} 格内是否已有同类结构（原作各 Structure#tooClose，3D 距离）。 */
    public static boolean landmarkWithin(String kind, BlockPos pos, int radius) {
        if (instance == null) {
            return false;
        }
        Set<Long> set = instance.placed.get(kind);
        if (set == null || set.isEmpty()) {
            return false;
        }
        double radiusSq = (double) radius * radius;
        for (long packed : set) {
            BlockPos other = BlockPos.of(packed);
            double dx = other.getX() - pos.getX();
            double dy = other.getY() - pos.getY();
            double dz = other.getZ() - pos.getZ();
            if (dx * dx + dy * dy + dz * dz <= radiusSq) {
                return true;
            }
        }
        return false;
    }
}
