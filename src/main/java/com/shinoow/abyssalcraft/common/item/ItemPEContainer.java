package com.shinoow.abyssalcraft.common.item;

import com.shinoow.abyssalcraft.common.energy.PEItemCapacity;
import com.shinoow.abyssalcraft.common.energy.PeCapacitySource;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/**
 * PE 机器方块物品（原作 {@code ItemPEContainerBlock}）。
 * <p>
 * 原作这一层做三件本仓此前完全没做的事：
 * <ol>
 *   <li>让方块物品本身成为 PE 容器（{@code IEnergyContainerItem}）——玩家可以把能量搬进搬出
 *       「待放置的机器」，基座也能给这类物品充电；</li>
 *   <li>补提示行：{@code ITieredBlock} → {@code Tier %s}；{@code IEnergyRelayBlock} →
 *       {@code Range: %d Blocks}（原作是 {@code String.format} 的英文硬编码，不做翻译）；</li>
 *   <li>创造栏成对给「空 / 满」两件（在 {@code ACCreativeTabs} 里实现）。</li>
 * </ol>
 * 容量、层级、范围全部问方块（{@link PeCapacitySource}），与方块实体里的上限同源。
 */
public class ItemPEContainer extends ItemACBlock implements PEItemCapacity {

    public ItemPEContainer(Block block, Properties properties) {
        super(block, properties);
    }

    private PeCapacitySource source() {
        return getBlock() instanceof PeCapacitySource src ? src : null;
    }

    @Override
    public float peCapacity(ItemStack stack) {
        PeCapacitySource src = source();
        return src == null ? 0.0F : src.peCapacity();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines,
            TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        PeCapacitySource src = source();
        if (src == null) {
            return;
        }
        if (src.peTier() > 0) {
            lines.add(Component.translatable("tooltip.tiereditem.tier", src.peTier()));
        }
        if (src.peRange() > 0) {
            lines.add(Component.literal("Range: " + src.peRange() + " Blocks"));
        }
    }
}
