package com.shinoow.abyssalcraft.api.ritual;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 仪式注册表（原作 {@code RitualRegistry}）。
 * <p>
 * 按「维度 + 书等级 + 八格供品 + 祭坛祭品」逐条试配；匹配细节在
 * {@link NecronomiconRitual#matches}，与作品一致：供品无序、数量严格、祭品单独判。
 */
public final class RitualRegistry {

    private static final RitualRegistry INSTANCE = new RitualRegistry();

    /** 原作 {@code NO_BOOKTYPE}：比最高书等级 4 大 1，未注册的维度一律取这个值。 */
    public static final int NO_BOOKTYPE = 5;

    private final Map<ResourceLocation, NecronomiconRitual> rituals = new LinkedHashMap<>();

    /**
     * 维度 → 该维度允许的最低死灵之书等级（原作 {@code dimToBookType}）。
     * <p>
     * 原作 {@code canPerformAction(dim, bookType)} 就是「手里的书等级 ≥ 这张表里的值」，
     * 所以奥穆索（3）用普通死灵之书（0）连仪式都启动不了；没注册的维度取 {@link #NO_BOOKTYPE}，
     * 任何书都放不过去。
     */
    private final Map<ResourceLocation, Integer> dimToBookType = new java.util.HashMap<>();

    /** 仅本会话有效的配置版本，{@link #wipeConfig()} 会清掉。 */
    private final Map<ResourceLocation, Integer> configDimToBookType = new java.util.HashMap<>();

    private RitualRegistry() {}

    public static RitualRegistry instance() {
        return INSTANCE;
    }

    // ---------------------------------------------------------------- 维度动作表（原作 RitualRegistry 1.4+）

    /** 把维度映射到一个最低书等级。书等级不在 0–4 视为非法，只记错误不生效。 */
    public void addDimensionToBookType(ResourceLocation dim, int bookType) {
        if (!validBookType(bookType)) {
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.error(
                    "Necronomicon book type does not exist: {}", bookType);
            return;
        }
        if (!com.shinoow.abyssalcraft.api.dimension.DimensionDataRegistry.WILDCARD.equals(dim)) {
            dimToBookType.put(dim, bookType);
        } else {
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.error(
                    "You're not allowed to register that Dimension ID: {}", dim);
        }
    }

    /** 同时登记维度名，供死灵之书里显示「此仪式只能在 X 进行」。 */
    public void addDimensionToBookTypeAndName(ResourceLocation dim, int bookType, String name) {
        addDimensionToBookType(dim, bookType);
        com.shinoow.abyssalcraft.api.dimension.DimensionDataRegistry.instance().addDimensionToName(dim, name);
    }

    /** 配置版本，{@link #wipeConfig()} 会清掉。 */
    public void addDimensionToBookTypeConfig(ResourceLocation dim, int bookType) {
        if (!validBookType(bookType)) {
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.error(
                    "Necronomicon book type does not exist: {}", bookType);
            return;
        }
        if (!com.shinoow.abyssalcraft.api.dimension.DimensionDataRegistry.WILDCARD.equals(dim)) {
            configDimToBookType.put(dim, bookType);
        } else {
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.error(
                    "You're not allowed to register that Dimension ID: {}", dim);
        }
    }

    public void addDimensionToBookTypeConfig(ResourceLocation dim, int bookType, String name) {
        addDimensionToBookTypeConfig(dim, bookType);
        com.shinoow.abyssalcraft.api.dimension.DimensionDataRegistry.instance().addDimensionToNameConfig(dim, name);
    }

    /** 清掉配置层映射（原作 InitHandler 在配置重载时调用）。 */
    public void wipeConfig() {
        configDimToBookType.clear();
    }

    /**
     * 这个维度里拿这本书能不能做「与仪式相关的动作」（启动仪式、开传送门）。
     * <p>
     * 注意传 {@code 4} 时的特殊含义：只要该维度<b>注册过</b>（值 ≤ 4）就放行，
     * 没注册过（{@link #NO_BOOKTYPE} = 5）就一律拒绝——原作靠这个判断
     * 「这个维度支持不支持 AbyssalCraft 的传送门」。
     */
    public boolean canPerformAction(ResourceLocation dim, int bookType) {
        if (!validBookType(bookType)) {
            return false;
        }
        int ret = dimToBookType.getOrDefault(dim, NO_BOOKTYPE);
        if (ret == NO_BOOKTYPE) {
            ret = configDimToBookType.getOrDefault(dim, NO_BOOKTYPE);
        }
        return bookType >= ret;
    }

    /** 更严格的版本：书等级必须<b>正好等于</b>该维度的要求。 */
    public boolean sameBookType(ResourceLocation dim, int bookType) {
        if (!validBookType(bookType)) {
            return false;
        }
        int ret = dimToBookType.getOrDefault(dim, NO_BOOKTYPE);
        if (ret == NO_BOOKTYPE) {
            ret = configDimToBookType.getOrDefault(dim, NO_BOOKTYPE);
        }
        return bookType == ret;
    }

    /** 该维度要求的最低书等级；未注册返回 {@link #NO_BOOKTYPE}。 */
    public int getRequiredBookType(ResourceLocation dim) {
        int ret = dimToBookType.getOrDefault(dim, NO_BOOKTYPE);
        if (ret == NO_BOOKTYPE) {
            ret = configDimToBookType.getOrDefault(dim, NO_BOOKTYPE);
        }
        return ret;
    }

    /** 原作 {@code validBookType}：0–4。 */
    public static boolean validBookType(int bookType) {
        return bookType <= 4 && bookType >= 0;
    }

    public void register(NecronomiconRitual ritual) {
        if (rituals.putIfAbsent(ritual.getId(), ritual) != null) {
            throw new IllegalStateException("Duplicate ritual id: " + ritual.getId());
        }
    }

    @Nullable
    public NecronomiconRitual getById(ResourceLocation id) {
        return rituals.get(id);
    }

    public Collection<NecronomiconRitual> getAll() {
        return List.copyOf(rituals.values());
    }

    /** 不需要祭品的旧签名（兼容早期调用点）。 */
    @Nullable
    public NecronomiconRitual find(ResourceLocation dimension, int bookType, List<ItemStack> pedestalStacks) {
        return find(dimension, bookType, pedestalStacks, ItemStack.EMPTY);
    }

    /**
     * 按当前维度、书本等级、基座供品与祭坛祭品找出匹配的仪式。
     *
     * @param pedestalStacks 八个基座上的物品（可为空栈）
     * @param sacrifice      祭坛上摆的物品（可为空栈）
     */
    @Nullable
    public NecronomiconRitual find(ResourceLocation dimension, int bookType,
                                   List<ItemStack> pedestalStacks, ItemStack sacrifice) {
        for (NecronomiconRitual ritual : rituals.values()) {
            if (ritual.matches(dimension, bookType, pedestalStacks, sacrifice)) {
                return ritual;
            }
        }
        return null;
    }

    /**
     * 找出「供品齐全、只差祭品」的仪式，用来给 {@code message.ritual.missingsacrifice} 提示。
     * 找不到匹配的仪式时返回 {@code null}。
     */
    @Nullable
    public NecronomiconRitual findMissingSacrifice(ResourceLocation dimension, int bookType,
                                                   List<ItemStack> pedestalStacks) {
        for (NecronomiconRitual ritual : rituals.values()) {
            if (ritual.matchesIgnoringSacrifice(dimension, bookType, pedestalStacks)) {
                return ritual;
            }
        }
        return null;
    }
}
