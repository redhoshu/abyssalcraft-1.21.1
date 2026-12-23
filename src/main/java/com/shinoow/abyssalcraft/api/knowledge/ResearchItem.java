package com.shinoow.abyssalcraft.api.knowledge;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

/**
 * {@link IResearchItem} 的默认实现，对应原作的 {@code ResearchItem} 构造器重载。
 */
public class ResearchItem implements IResearchItem {

    private final ResourceLocation id;
    private final String name;
    private final int level;
    private final int cost;
    private final KnowledgeType type;
    private List<UnlockCondition> conditions = List.of();

    public ResearchItem(String name, int level, ResourceLocation id) {
        this(name, level, id, 0, KnowledgeType.BASE);
    }

    public ResearchItem(String name, int level, ResourceLocation id, int cost, KnowledgeType type) {
        this.name = name;
        this.level = level;
        this.id = id;
        this.cost = cost;
        this.type = type;
    }

    public ResearchItem conditions(UnlockCondition... conditions) {
        this.conditions = List.copyOf(Arrays.asList(conditions));
        return this;
    }

    @Override
    public ResourceLocation getID() {
        return id;
    }

    @Override
    public String getName() {
        return "ac.research." + name;
    }

    @Override
    public int getRequiredLevel() {
        return level;
    }

    @Override
    public int getPointsCost() {
        return cost;
    }

    @Override
    public KnowledgeType getType() {
        return type;
    }

    @Override
    public List<UnlockCondition> getUnlockConditions() {
        return conditions;
    }

    /** 按分支过滤的便捷方法。 */
    public static List<IResearchItem> ofType(KnowledgeType type) {
        List<IResearchItem> list = new ArrayList<>();
        for (IResearchItem item : ResearchRegistry.instance().getResearchItems()) {
            if (item.getType() == type) {
                list.add(item);
            }
        }
        return list;
    }
}
