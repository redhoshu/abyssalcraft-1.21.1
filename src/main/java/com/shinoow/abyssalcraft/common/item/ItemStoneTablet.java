package com.shinoow.abyssalcraft.common.item;

import com.shinoow.abyssalcraft.registry.ACDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;

/**
 * 灵魂石板（原作 {@code common/items/ItemStoneTablet}）。
 * <p>
 * 原作它本身不是容器界面，而是"把机器里的东西压成一块板带走"的载体：
 * <ul>
 *   <li>{@code ItemInventory} + {@code PotEnergy} 两个 NBT 标签同时存在 → 视为"装着货"，提示里多两行；</li>
 *   <li>{@code Cursed} 布尔标签 → 暗紫的"Cursed"提示，并换成带诅咒闪光的模型；</li>
 *   <li>装着货时自带附魔光效（原作 {@code hasEffect}）。</li>
 * </ul>
 * 1.21 里两个标签分别落在 {@link ACDataComponents#TABLET_ITEMS}（列表）与
 * {@link ACDataComponents#TABLET_POT_ENERGY}（float），诅咒标记仍留在 {@code CUSTOM_DATA} 的 {@code "Cursed"} 键上，
 * 与老的存档、以及精灵石板那套 NBT 习惯保持一致。
 */
public class ItemStoneTablet extends Item {

    public ItemStoneTablet(Properties properties) {
        super(properties.stacksTo(1));
    }

    /** 原作 {@code hasInventory}：两个标签都在才算"有货"。 */
    public static boolean hasInventory(ItemStack stack) {
        return stack.has(ACDataComponents.TABLET_ITEMS.get())
                && stack.has(ACDataComponents.TABLET_POT_ENERGY.get());
    }

    /** 原作 {@code isCursed}。 */
    public static boolean isCursed(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().getBoolean("Cursed");
    }

    /** 原作 {@code setCursed}。 */
    public static void setCursed(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = data == null ? new CompoundTag() : data.copyTag();
        tag.putBoolean("Cursed", true);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    /** 石板里实际装着的物品组数（原作 {@code getTagList("ItemInventory").tagCount()}）。 */
    public static int storedStacks(ItemStack stack) {
        List<ItemStack> items = stack.getOrDefault(ACDataComponents.TABLET_ITEMS.get(), List.of());
        int count = 0;
        for (ItemStack item : items) {
            if (!item.isEmpty()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (isCursed(stack)) {
            tooltip.add(Component.translatable("tooltip.stonetablet.cursed").withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (hasInventory(stack)) {
            float potential = stack.getOrDefault(ACDataComponents.TABLET_POT_ENERGY.get(), 0.0F);
            // 原作这里就是 Integer 截断后再拼字符串，不是四舍五入。
            tooltip.add(Component.literal((int) potential + " PE"));
            tooltip.add(Component.translatable("tooltip.stonetablet.contents", storedStacks(stack)));
        }
    }

    /** 原作 {@code hasEffect}：装着货时闪附魔光。 */
    @Override
    public boolean isFoil(ItemStack stack) {
        return hasInventory(stack);
    }
}
