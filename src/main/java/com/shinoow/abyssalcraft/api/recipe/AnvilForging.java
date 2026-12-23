package com.shinoow.abyssalcraft.api.recipe;

import net.minecraft.world.item.ItemStack;

/**
 * 铁砧锻造配方（原作 {@code api/recipe/AnvilForging}）：左槽基底 + 右槽材料 → 产物。
 * <p>
 * 原作按 {@link #getPrice()} 收等级；默认 1 级，和「金锭 + 钻石做仪式符咒」的定位一致。
 */
public class AnvilForging {

    private final ItemStack input1;
    private final ItemStack input2;
    private final ItemStack output;
    private int price = 1;

    /** 配方分类，书本里「铁砧」页只列 {@link AnvilForgingType#DEFAULT}，符咒页只列 {@link AnvilForgingType#RITUAL_CHARM}。 */
    public AnvilForgingType TYPE = AnvilForgingType.DEFAULT;

    public AnvilForging(ItemStack input1, ItemStack input2, ItemStack output) {
        this.input1 = input1;
        this.input2 = input2;
        this.output = output;
    }

    public AnvilForging withType(AnvilForgingType type) {
        this.TYPE = type;
        return this;
    }

    public AnvilForgingType getType() {
        return this.TYPE;
    }

    public AnvilForging setPrice(int price) {
        this.price = Math.max(0, price);
        return this;
    }

    public ItemStack getInput1() {
        return this.input1;
    }

    public ItemStack getInput2() {
        return this.input2;
    }

    public ItemStack getOutput() {
        return this.output.copy();
    }

    public int getPrice() {
        return this.price;
    }

    public boolean matches(ItemStack left, ItemStack right) {
        return !left.isEmpty() && !right.isEmpty()
                && ItemStack.isSameItem(this.input1, left)
                && ItemStack.isSameItem(this.input2, right);
    }
}
