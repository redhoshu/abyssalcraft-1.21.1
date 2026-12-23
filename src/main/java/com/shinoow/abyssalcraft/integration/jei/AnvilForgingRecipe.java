package com.shinoow.abyssalcraft.integration.jei;

import net.minecraft.world.item.ItemStack;

/**
 * 铁砧锻造的 JEI 条目：基底 + 材料 → 产物，附等级花费。
 *
 * @param id      条目 id
 * @param base    左槽基底
 * @param material 右槽材料
 * @param output  产物
 * @param cost    等级花费
 */
public record AnvilForgingRecipe(String id, ItemStack base, ItemStack material, ItemStack output, int cost) {
}
