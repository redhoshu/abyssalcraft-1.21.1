package com.shinoow.abyssalcraft.common.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 守门者精华（原作 {@code ItemGatekeeperEssence}，注册名 {@code gatekeeperessence}）。
 * 原作两行：扎哈尔的一小块碎片，能感觉到力量在里面跳动。
 */
public class ItemGatekeeperEssence extends Item {

    public ItemGatekeeperEssence(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines,
            TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.gatekeeperessence.1").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.gatekeeperessence.2").withStyle(ChatFormatting.GRAY));
    }
}
