package com.shinoow.abyssalcraft.common.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/**
 * 方块物品基类（原作 {@code ItemBlockAC}）。
 * <p>
 * 原作里这一层只做一件事：给 {@code mural}（壁画）加一行 "WIP"——那个方块当年就没做完。
 * 其余方块物品没有附加行，所以这里保持空实现，具体的变体（壁画、衰败神像）各自覆盖。
 */
public class ItemACBlock extends BlockItem {

    public ItemACBlock(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines,
            TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
    }
}
