package com.shinoow.abyssalcraft.common.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import com.shinoow.abyssalcraft.common.energy.PEItemCapacity;

/**
 * 衰败神像（原作 {@code idol_of_fading}，走 {@code ItemPEContainerBlock} 的特判分支）。
 * <p>
 * 原作 {@code addInformation} 里对这块方块硬编码了两行：
 * 「It can summon beings from beyond / when shaded from the sky.」
 * 前者说的是它在看不见天空时从暗域召唤活体阴影，后者是前提条件，两行一起读才是完整提示。
 */
public class ItemIdolOfFading extends ItemACBlock implements PEItemCapacity {

    public ItemIdolOfFading(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public float peCapacity(ItemStack stack) {
        return 1_000.0F;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines,
            TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("tooltip.idoloffading.1").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.idoloffading.2").withStyle(ChatFormatting.GRAY));
    }
}
