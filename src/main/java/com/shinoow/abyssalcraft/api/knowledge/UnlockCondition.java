package com.shinoow.abyssalcraft.api.knowledge;

import java.util.Objects;

/**
 * 一条解锁条件：类型 + 键值。
 * <p>
 * 原作里条件是对象（{@code EntityCondition("abyssalcraft:abyssal_zombie")} 之类），
 * 这里退化成不可变记录，判定交给 {@code PlayerKnowledge#isUnlocked}。
 */
public record UnlockCondition(UnlockType type, String key, int pointsCost) {

    public UnlockCondition {
        Objects.requireNonNull(type, "type");
        key = key == null ? "" : key;
    }

    public UnlockCondition(UnlockType type, String key) {
        this(type, key, 0);
    }

    public static UnlockCondition always() {
        return new UnlockCondition(UnlockType.ALWAYS, "");
    }

    public static UnlockCondition impossible() {
        return new UnlockCondition(UnlockType.IMPOSSIBLE, "");
    }

    public static UnlockCondition entity(String entityId) {
        return new UnlockCondition(UnlockType.ENTITY, entityId);
    }

    /** 多实体条件（原作 {@code MultiEntityCondition}）：击杀其中**任意**一种即可。 */
    public static UnlockCondition entityAny(String... entityIds) {
        return new UnlockCondition(UnlockType.ENTITY, "any:" + String.join(",", entityIds));
    }

    /** 强制多实体条件（原作 {@code MandatoryMultiEntityCondition}）：**全部**击杀才算。 */
    public static UnlockCondition entityAll(String... entityIds) {
        return new UnlockCondition(UnlockType.ENTITY, "all:" + String.join(",", entityIds));
    }

    /**
     * 实体类谓词条件（原作 {@code EntityPredicateCondition}）。
     * <p>
     * 标签：{@code dread}（任意恐惧实体）、{@code anti}（任意反物质实体）、
     * {@code evil_animal}、{@code demon_animal}、{@code shoggoth}。
     */
    public static UnlockCondition entityClass(String tag) {
        return new UnlockCondition(UnlockType.ENTITY, "iface:" + tag);
    }

    /**
     * 群系条件。原作有两个类：{@code BiomeCondition}（单群系）与
     * {@code MultiBiomeCondition}（多群系，**任一命中**即算解锁）。
     * 本仓用逗号分隔的多 id 统一表达，单 id 时行为与原作 {@code BiomeCondition} 一致。
     */
    public static UnlockCondition biome(String... biomeIds) {
        return new UnlockCondition(UnlockType.BIOME, String.join(",", biomeIds));
    }

    /** 本条条件涉及的群系 id 列表（非群系条件时返回只含 key 的单元素表）。 */
    public java.util.List<String> keys() {
        return key.isEmpty() ? java.util.List.of() : java.util.List.of(key.split(","));
    }

    public static UnlockCondition dimension(String dimensionId) {
        return new UnlockCondition(UnlockType.DIMENSION, dimensionId);
    }

    public static UnlockCondition misc(String flag) {
        return new UnlockCondition(UnlockType.MISC, flag);
    }

    public static UnlockCondition book(int volume) {
        return new UnlockCondition(UnlockType.NECRONOMICON, Integer.toString(volume));
    }

    /** 条件本身的展示文本（例如「击杀 abyssalcraft:abyssal_zombie」）。 */
    public String getHintKey() {
        return "ac.condition.hint." + type.getSerializedName();
    }
}
