package com.shinoow.abyssalcraft.integration.jei;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 撕裂之杖的 JEI 条目：某把杖 → 攒满某类能量后产出的物品。
 *
 * @param id          条目 id
 * @param staff       对应的撕裂之杖
 * @param output      攒满后的产物
 * @param energy      需要的能量总量
 * @param description 说明文案的翻译键
 * @param dimension   维度限制（{@code null} 表示任意维度）
 */
public record RendingRecipe(String id, ItemStack staff, ItemStack output, int energy,
                            String description, ResourceKey<Level> dimension) {
}
