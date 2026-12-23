package com.shinoow.abyssalcraft.common.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 万知圣典（原作 {@code ItemScriptures}，注册名 {@code scriptures_omniscience}）。
 * 原作只有一行硬编码文本，没有语言键——原文照搬。
 */
public class ItemScriptures extends Item {

    public ItemScriptures(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines,
            TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.scriptures").withStyle(ChatFormatting.GRAY));
    }
}
