package com.shinoow.abyssalcraft.api.knowledge;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

/**
 * 知识分支。原作同名枚举（BASE / ABYSSAL / DREAD / OMOTHOL / SHADOW），
 * 每支独立累计知识点，解锁条目需要对应的等级与点数。
 */
public enum KnowledgeType implements StringRepresentable {

    BASE("base"),
    ABYSSAL("abyssal"),
    DREAD("dread"),
    OMOTHOL("omothol"),
    SHADOW("shadow");

    public static final Codec<KnowledgeType> CODEC = StringRepresentable.fromEnum(KnowledgeType::values);

    private final String name;

    KnowledgeType(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public String getTranslationKey() {
        return "ac.knowledge.type." + name;
    }
}
