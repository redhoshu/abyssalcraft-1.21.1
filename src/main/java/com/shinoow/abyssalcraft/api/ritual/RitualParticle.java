package com.shinoow.abyssalcraft.api.ritual;

/**
 * 仪式进行时基座上显示什么粒子（原作 {@code api/ritual/EnumRitualParticle}，1.24.0 引入）。
 * <p>顺序必须与原作一致，因为原作 {@code fromId} 用序号取值、NBT 里也存序号。</p>
 */
public enum RitualParticle {

    NONE, ITEM, SMOKE, ITEM_SMOKE_COMBO, SMOKE_PILLARS, SPRINKLER, PE_STREAM, GLYPHS;

    public static RitualParticle fromId(int id) {
        if (id < 0 || id >= values().length) {
            id = 0;
        }
        return values()[id];
    }
}
