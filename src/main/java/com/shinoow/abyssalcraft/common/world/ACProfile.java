package com.shinoow.abyssalcraft.common.world;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

/**
 * 深渊四维度的地形档位，由区块生成器读取。
 */
public enum ACProfile implements StringRepresentable {
    ABYSSAL_WASTELAND("abyssal_wasteland"),
    DREADLANDS("dreadlands"),
    OMOTHOL("omothol"),
    DARK_REALM("dark_realm");

    public static final Codec<ACProfile> CODEC = StringRepresentable.fromEnum(ACProfile::values);

    private final String name;

    ACProfile(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
