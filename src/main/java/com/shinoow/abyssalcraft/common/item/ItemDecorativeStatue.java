package com.shinoow.abyssalcraft.common.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/**
 * 装饰雕像的物品形态（原作 {@code common/blocks/itemblock/ItemDecorativeStatueBlock}）。
 * <p>
 * 两件事：
 * <ul>
 *   <li>名字前面套一层 {@code decorativestatue.prefix}（"Decorative %s" / "装饰用%s"），
 *       所以显示成"装饰用克苏鲁雕像"，与仪式产出的"克苏鲁雕像"区分开；</li>
 *   <li>一行提示 {@code tooltip.decorativestatue}：纯装饰，没有任何功能。</li>
 * </ul>
 */
public class ItemDecorativeStatue extends BlockItem {

    public ItemDecorativeStatue(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("decorativestatue.prefix", super.getName(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.decorativestatue"));
    }
}
