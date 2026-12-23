package com.shinoow.abyssalcraft.common.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 千面之书（原作 {@code ItemFaceBook}，注册名 {@code face_book}）。
 * 原作两行提示：贴近耳朵能听见失落的灵魂呼喊自己的名字。
 */
public class ItemBookOfManyFaces extends Item {

    public ItemBookOfManyFaces(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines,
            TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.face_book.1").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.face_book.2").withStyle(ChatFormatting.GRAY));
    }
}
