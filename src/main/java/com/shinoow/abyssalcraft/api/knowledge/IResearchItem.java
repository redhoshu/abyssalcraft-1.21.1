package com.shinoow.abyssalcraft.api.knowledge;

import java.util.List;
import net.minecraft.resources.ResourceLocation;

/**
 * 死灵之书的一条研究条目。原作同名接口，字段与语义保持一致。
 */
public interface IResearchItem {

    /** 注册 id，也是完成记录的键。 */
    ResourceLocation getID();

    /** 名称语言键，原作格式 {@code ac.research.<name>}。 */
    String getName();

    default String getDescription() {
        return getName() + ".description";
    }

    default String getHint() {
        return getName() + ".hint";
    }

    /** 解锁所需知识等级，{@code -1} 表示默认解锁，{@code -2} 表示永远锁死。 */
    int getRequiredLevel();

    /** 解锁消耗的知识点。 */
    int getPointsCost();

    KnowledgeType getType();

    List<UnlockCondition> getUnlockConditions();
}
