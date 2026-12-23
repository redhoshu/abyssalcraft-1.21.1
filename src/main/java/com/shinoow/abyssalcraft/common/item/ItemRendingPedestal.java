package com.shinoow.abyssalcraft.common.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.Block;

/**
 * 撕裂基座的方块物品（原作 {@code ItemRendingPedestalBlock}）。
 * <p>
 * 原作在 {@code ItemPEContainerBlock} 的基础上覆写了 {@code addInformation}，且**不调用 super**，
 * 所以它只有四行能量（不写 tier / range）：深渊荒原 / 恐惧之地 / 奥莫索尔各 /100，阴影 /200。
 * 数字读物品自己 NBT 里的 {@code energy*}——挖下来时装了什么就带什么。
 */
public class ItemRendingPedestal extends ItemACBlock {

    public ItemRendingPedestal(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines,
            TooltipFlag flag) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        int abyssal = energy(data, "energyAbyssal");
        int dread = energy(data, "energyDread");
        int omothol = energy(data, "energyOmothol");
        int shadow = energy(data, "energyShadow");
        lines.add(line("tooltip.drainstaff.energy.abyssal", abyssal, 100));
        lines.add(line("tooltip.drainstaff.energy.dread", dread, 100));
        lines.add(line("tooltip.drainstaff.energy.omothol", omothol, 100));
        lines.add(line("tooltip.drainstaff.energy.shadow", shadow, 200));
    }

    private static int energy(CustomData data, String key) {
        return data == null ? 0 : data.copyTag().getInt(key);
    }

    private static Component line(String key, int value, int max) {
        // 原作就是一句无格式的 "名字: 值/上限"（I18n.format(...) + ": " + n + "/max"）。
        return Component.translatable(key).append(Component.literal(": " + value + "/" + max));
    }
}
