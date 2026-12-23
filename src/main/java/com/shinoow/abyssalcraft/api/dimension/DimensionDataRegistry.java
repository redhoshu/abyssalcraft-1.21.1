package com.shinoow.abyssalcraft.api.dimension;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceLocation;

/**
 * 维度数据与维度名的注册表（原作 {@code api/dimension/DimensionDataRegistry}）。
 * <p>
 * 语义逐条对齐原作：
 * <ul>
 * <li>{@link #registerDimensionData} 重复注册同一维度会<b>覆盖</b>并打 WARN；</li>
 * <li>{@link #getDimensions} 保持<b>注册顺序</b>（原作是 ArrayList），界门钥匙靠这个顺序循环切换；</li>
 * <li>{@link #getDimensionName} 查不到时把 {@code "DIM"+id} 写回表里；配置层名字优先；</li>
 * <li>{@link #areDimensionsConnected} 两边都要么为空、要么含对方；再退到钥匙覆写表；</li>
 * <li>{@link #removeDimensionData} 会连带清掉别人对它的引用和所有涉及它的钥匙覆写。</li>
 * </ul>
 */
public class DimensionDataRegistry {

    /** 原作 {@code OreDictionary.WILDCARD_VALUE} 那一档「任意维度」的占位键。 */
    public static final ResourceLocation WILDCARD = ResourceLocation.fromNamespaceAndPath("abyssalcraft", "any");

    private static final DimensionDataRegistry INSTANCE = new DimensionDataRegistry();

    private final List<DimensionData> dimensions = new ArrayList<>();
    private final Map<ResourceLocation, String> dimToName = new HashMap<>();
    private final Map<Integer, Set<Pair>> gatewayKeyOverrides = new LinkedHashMap<>();

    private final Map<ResourceLocation, String> configDimToName = new HashMap<>();

    private DimensionDataRegistry() {}

    public static DimensionDataRegistry instance() {
        return INSTANCE;
    }

    /** 一条「维度 A ↔ 维度 B」的钥匙覆写，等价原作 {@code net.minecraft.util.Tuple<Integer,Integer>}。 */
    public record Pair(ResourceLocation first, ResourceLocation second) {}

    public void registerDimensionData(DimensionData data) {
        if (dimensions.stream().anyMatch(d -> d.getId().equals(data.getId()))) {
            dimensions.removeIf(d -> d.getId().equals(data.getId()));
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.warn(
                    "Dimension Data for dimension {} has already been registered, overriding", data.getId());
        }
        dimensions.add(data);
    }

    public List<DimensionData> getDimensions() {
        return dimensions;
    }

    public void addDimensionToName(ResourceLocation dim, String name) {
        if (!WILDCARD.equals(dim)) {
            dimToName.put(dim, name);
        } else {
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.error(
                    "You're not allowed to register that Dimension ID: {}", dim);
        }
    }

    /** 仅本会话有效的名字映射，{@link #wipeConfig()} 会清掉。 */
    public void addDimensionToNameConfig(ResourceLocation dim, String name) {
        if (!WILDCARD.equals(dim)) {
            configDimToName.put(dim, name);
        } else {
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.error(
                    "You're not allowed to register that Dimension ID: {}", dim);
        }
    }

    public void wipeConfig() {
        configDimToName.clear();
    }

    @Nullable
    public DimensionData getDataForDim(ResourceLocation dim) {
        return dimensions.stream().filter(d -> d.getId().equals(dim)).findFirst().orElse(null);
    }

    public Map<ResourceLocation, String> getDimensionNameMappings() {
        Map<ResourceLocation, String> res = new HashMap<>(dimToName);
        if (!configDimToName.isEmpty()) {
            res.putAll(configDimToName);
        }
        return res;
    }

    /** 维度名（语言键）；没注册过的写回 {@code "DIM"+id}。 */
    public String getDimensionName(ResourceLocation dim) {
        if (configDimToName.containsKey(dim)) {
            return configDimToName.get(dim);
        }
        if (!dimToName.containsKey(dim)) {
            dimToName.put(dim, "DIM" + dim);
        }
        return dimToName.get(dim);
    }

    /** 是否注册过名字（用于决定「可翻译」还是「字面量」）。 */
    public boolean hasDimensionName(ResourceLocation dim) {
        return configDimToName.containsKey(dim) || dimToName.containsKey(dim);
    }

    public void addGatewayKeyOverride(int key, ResourceLocation dim1, ResourceLocation dim2) {
        int key1 = net.minecraft.util.Mth.clamp(key, 0, 3);
        gatewayKeyOverrides.computeIfAbsent(key1, k -> new HashSet<>()).add(new Pair(dim1, dim2));
    }

    /** 指定钥匙等级能用的全部覆写：累加所有 {@code key <= 给定等级} 的条目（同原作）。 */
    public List<Pair> getGatewayKeyOverrides(int key) {
        int key1 = net.minecraft.util.Mth.clamp(key, 0, 3);
        gatewayKeyOverrides.computeIfAbsent(key1, k -> new HashSet<>());
        List<Pair> out = new ArrayList<>();
        for (Map.Entry<Integer, Set<Pair>> e : gatewayKeyOverrides.entrySet()) {
            if (e.getKey() <= key1) {
                out.addAll(e.getValue());
            }
        }
        return out;
    }

    /**
     * 这把钥匙能不能从 {@code dim1} 开到 {@code dim2}：两边的连通表都要放行（空表 = 不限制），
     * 否则再看钥匙覆写表里有没有这一对（两个方向都算）。
     */
    public boolean areDimensionsConnected(ResourceLocation dim1, ResourceLocation dim2, int key) {
        DimensionData data1 = getDataForDim(dim1);
        DimensionData data2 = getDataForDim(dim2);

        if (data1 == null && data2 == null) {
            return false;
        }

        boolean bool1 = false;
        boolean bool2 = false;

        if (data1 != null) {
            bool1 = data1.getConnectedDimensions().isEmpty() || data1.getConnectedDimensions().contains(dim2);
        }
        if (data2 != null) {
            bool2 = data2.getConnectedDimensions().isEmpty() || data2.getConnectedDimensions().contains(dim1);
        }

        if (bool1 && bool2) {
            return true;
        }

        for (Pair p : getGatewayKeyOverrides(key)) {
            if ((p.first().equals(dim1) && p.second().equals(dim2))
                    || (p.first().equals(dim2) && p.second().equals(dim1))) {
                return true;
            }
        }
        return false;
    }

    public void removeDimensionData(ResourceLocation id) {
        if (dimensions.removeIf(d -> d.getId().equals(id))) {
            dimensions.stream()
                    .filter(d -> d.getConnectedDimensions().contains(id))
                    .forEach(d -> d.getConnectedDimensions().remove(id));
            for (Set<Pair> set : gatewayKeyOverrides.values()) {
                set.removeIf(p -> p.first().equals(id) || p.second().equals(id));
            }
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info(
                    "Dimension Data for dimension {} was removed", id);
        }
    }

    /** 测试/重载用：清空全部注册。原作没有这个方法，仅探针使用。 */
    public void clearForTesting() {
        dimensions.clear();
        dimToName.clear();
        gatewayKeyOverrides.clear();
        configDimToName.clear();
    }
}
