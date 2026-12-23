package com.shinoow.abyssalcraft.api.knowledge;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

/**
 * 解锁条件类型。
 * <p>
 * 原作把 {@code IUnlockCondition} 派生出十几个子类，再用 {@code ConditionProcessorRegistry}
 * 按 {@code int type} 分发处理。这里把「类型」和「条件对象」拆开：类型就是这个枚举，
 * 条件对象统一是一个字符串键（实体 id / 群系 id / 维度 id / 杂项标记 / 册数序号），
 * 判定逻辑集中在 {@code PlayerKnowledge} 里，省掉一整套注册器。
 */
public enum UnlockType implements StringRepresentable {

    /** 无条件解锁。 */
    ALWAYS("always"),
    /** 击杀过某个实体。 */
    ENTITY("entity"),
    /** 到访过某个生物群系。 */
    BIOME("biome"),
    /** 抵达过某个维度。 */
    DIMENSION("dimension"),
    /** 获得过某个神器/物品。 */
    ARTIFACT("artifact"),
    /** 读到过某个书页。 */
    PAGE("page"),
    /** 听到过某段低语。 */
    WHISPER("whisper"),
    /** 杂项标记（瘟疫、结构等）。 */
    MISC("misc"),
    /** 持有第 N 册死灵之书（1–4）。 */
    NECRONOMICON("necronomicon"),
    /** 永远无法解锁。 */
    IMPOSSIBLE("impossible");

    public static final Codec<UnlockType> CODEC = StringRepresentable.fromEnum(UnlockType::values);

    private final String name;

    UnlockType(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public String getTranslationKey() {
        return "ac.condition." + name;
    }
}
