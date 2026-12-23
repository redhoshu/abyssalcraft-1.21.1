package com.shinoow.abyssalcraft.common.blockentity;

import net.minecraft.world.item.ItemStack;

/** 供方块实体渲染器读取「台面上摆着什么」的统一接口。 */
public interface ItemDisplayHolder {

    ItemStack getDisplayedItem();

    /** 物品悬浮高度（方块空间内的 y，0–1 之间偏上）。 */
    default float getDisplayHeight() {
        return 1.05F;
    }
}
