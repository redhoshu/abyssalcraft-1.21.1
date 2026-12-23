package com.shinoow.abyssalcraft.api.spell;

import java.util.Arrays;

/**
 * 卷轴等级，1:1 照抄 1.12.2 {@code api/spell/SpellEnum.ScrollType}。
 * <p>
 * 原作 {@code quality}：NONE -1、BASIC 0、LESSER 1、MODERATE 2、GREATER 3、UNIQUE 4。
 * 法术自己声明所需的最低卷轴等级；用更高级的卷轴施法时个别法术会增幅
 * （例如 {@code DetachmentSpell} 在 MODERATE 以上的卷轴上会连放两次）。
 */
public enum ScrollType {

    NONE(-1), BASIC(0), LESSER(1), MODERATE(2), GREATER(3), UNIQUE(4);

    private final int quality;

    ScrollType(int quality) {
        this.quality = quality;
    }

    public int getQuality() {
        return this.quality;
    }

    public static ScrollType byQuality(int quality) {
        return Arrays.stream(values())
                .filter(type -> type.quality == quality)
                .findFirst()
                .orElse(NONE);
    }
}
