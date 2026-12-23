package com.shinoow.abyssalcraft.common.item;

import javax.annotation.Nullable;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * 能当燃料烧的物品。
 * <p>
 * 原作 {@code ItemACBasic#getItemBurnTime} 给两件东西写了固定值：
 * {@code methane → 10000}、{@code charcoal → 1600}（其余物品返回 −1，即不可燃）。
 * 1.21 的对应钩子是 {@link net.neoforged.neoforge.common.extensions.IItemExtension#getBurnTime}。
 */
public class ItemACFuel extends Item {

    private final int burnTime;

    public ItemACFuel(Properties properties, int burnTime) {
        super(properties);
        this.burnTime = burnTime;
    }

    @Override
    public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> recipeType) {
        return this.burnTime;
    }
}
