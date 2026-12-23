package com.shinoow.abyssalcraft.common.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/**
 * 壁画（原作 {@code mural} 的方块物品）。原作 {@code ItemBlockAC#addInformation} 对它只加一行
 * 硬编码的 {@code "WIP"}——这个方块在 1.12.2 里就没做完，本移植照抄这行提示，不额外发明文案。
 */
public class ItemMural extends ItemACBlock {

    public ItemMural(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines,
            TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.literal("WIP"));
    }
}
