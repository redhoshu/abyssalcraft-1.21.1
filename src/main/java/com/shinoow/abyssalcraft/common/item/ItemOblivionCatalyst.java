package com.shinoow.abyssalcraft.common.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 湮灭催化剂（原作 {@code ItemOC}，注册名 {@code oc}）。
 * 原作两行提示带玩笑口吻：你盯着它看时，它也在打量你在哪。
 */
public class ItemOblivionCatalyst extends Item {

    public ItemOblivionCatalyst(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines,
            TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.oc.1").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.oc.2").withStyle(ChatFormatting.GRAY));
    }
}
