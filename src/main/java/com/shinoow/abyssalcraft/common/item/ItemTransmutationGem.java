package com.shinoow.abyssalcraft.common.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 嬗变宝石（原作 {@code ItemCorb}，注册名 {@code transmutation_gem}）。
 * <p>
 * 原作不是一次性消耗品，而是**容器物品**：耐久 10，每次合成磨损 1 点，磨满才消失
 * （{@code getContainerItem} 返回自身 +1 damage，{@code hasContainerItem} 判断未磨满）。
 * 提示两行：一句说明 + 「剩余/上限」（高级提示里不显示）。
 */
public class ItemTransmutationGem extends Item {

    /** 原作 {@code setMaxDamage(10)}。 */
    public static final int MAX_DAMAGE = 10;

    public ItemTransmutationGem(Properties properties) {
        super(properties.durability(MAX_DAMAGE));
    }

    /** 原作名字整体染成青色（{@code TextFormatting.AQUA}）。 */
    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.AQUA);
    }

    /** 原作 {@code setNoRepair()} + {@code isBookEnchantable -> false}。 */
    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return false;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return stack.getDamageValue() < stack.getMaxDamage();
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        ItemStack result = stack.copy();
        result.setDamageValue(stack.getDamageValue() + 1);
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines,
            TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.corb").withStyle(ChatFormatting.GRAY));
        if (!flag.isAdvanced()) {
            lines.add(Component.literal((stack.getMaxDamage() - stack.getDamageValue())
                    + "/" + stack.getMaxDamage()).withStyle(ChatFormatting.GRAY));
        }
    }
}
