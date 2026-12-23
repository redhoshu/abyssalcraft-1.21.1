package com.shinoow.abyssalcraft.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * 湮灭弹的物品形态，1:1 对应原作 {@code ItemODB}：
 * <ul>
 *   <li>名字整体染成深红（原作 {@code TextFormatting.DARK_RED}）；</li>
 *   <li>tooltip 追加一句 {@code tooltip.odb}（"Heavy explosive, use at own risk."）。</li>
 * </ul>
 */
public class ItemODB extends BlockItem {

    public ItemODB(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.odb").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.DARK_RED);
    }
}
