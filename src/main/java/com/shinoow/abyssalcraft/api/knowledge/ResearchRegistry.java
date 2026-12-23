package com.shinoow.abyssalcraft.api.knowledge;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * 研究条目注册表（对应原作 {@code ResearchRegistry}）。
 * <p>
 * 原作里它是单例 + {@code List<IResearchItem>}，靠 id 去重；另有五组「供奉物」表
 * （{@code baseOfferings} … {@code shadowOfferings}），{@code addOffering} 按类型归档、
 * 同类型内重复注册只打日志不覆盖，{@code isOffering}/{@code isOfferingOfType} 用
 * {@code APIUtils.areStacksEqual(stack, offering)} 比较——该重载忽略 NBT，只看物品本身。
 */
public final class ResearchRegistry {

    private static final ResearchRegistry INSTANCE = new ResearchRegistry();

    private final List<IResearchItem> researches = new ArrayList<>();
    private final Map<KnowledgeType, List<ItemStack>> offerings = new EnumMap<>(KnowledgeType.class);

    private ResearchRegistry() {
        for (KnowledgeType type : KnowledgeType.values()) {
            offerings.put(type, new ArrayList<>());
        }
    }

    public static ResearchRegistry instance() {
        return INSTANCE;
    }

    // ---------------------------------------------------------------- 研究条目

    public void register(IResearchItem research) {
        if (getById(research.getID()) != null) {
            throw new IllegalStateException("Duplicate research id: " + research.getID());
        }
        researches.add(research);
    }

    public List<IResearchItem> getResearchItems() {
        return List.copyOf(researches);
    }

    public IResearchItem getById(ResourceLocation id) {
        for (IResearchItem item : researches) {
            if (item.getID().equals(id)) {
                return item;
            }
        }
        return null;
    }

    public List<IResearchItem> byType(KnowledgeType type) {
        return researches.stream().filter(r -> r.getType() == type).toList();
    }

    // ---------------------------------------------------------------- 供奉物

    /** 原作 {@code isOffering}：五类里任一命中。 */
    public boolean isOffering(ItemStack stack) {
        for (KnowledgeType type : KnowledgeType.values()) {
            if (isOfferingOfType(type, stack)) {
                return true;
            }
        }
        return false;
    }

    /** 原作 {@code isOfferingOfType}：忽略组件，只比物品（对应 1.12.2 的 areStacksEqual 二参重载）。 */
    public boolean isOfferingOfType(KnowledgeType type, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        for (ItemStack offering : getOfferingsForType(type)) {
            if (offering.isEmpty()) {
                continue;
            }
            if (stack.is(offering.getItem())) {
                return true;
            }
        }
        return false;
    }

    public List<ItemStack> getOfferingsForType(KnowledgeType type) {
        return offerings.computeIfAbsent(type, k -> new ArrayList<>());
    }

    /** 原作 {@code addOffering}：同类型内已存在则只记错误、不覆盖。 */
    public void addOffering(KnowledgeType type, ItemStack stack) {
        if (isOfferingOfType(type, stack)) {
            return;
        }
        getOfferingsForType(type).add(stack.copy());
    }
}
