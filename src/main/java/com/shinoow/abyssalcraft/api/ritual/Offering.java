package com.shinoow.abyssalcraft.api.ritual;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * 一份仪式供品。
 * <p>
 * 原作的供品数组允许写 {@code "oreDict"} 这种「任选其一」的写法（比如「任意雕像」），
 * 这里用 {@code ids} 表示可接受的全部候选：只要其中任意一个对上就算这份供品满足。
 * 空供品（{@code EMPTY}）表示该基座必须空着，用于原作数组里那些 {@code null} 占位。
 * <p>
 * <b>只按物品比较，不看组件</b>：原作 ritual 供品走的是
 * {@code APIUtils.areStacksEqual(stack1, stack2)}（不带 NBT 的重载），
 * 只比 {@code getItem()} 与 {@code getItemDamage()}。1.12 的
 * {@code PotionUtils.addPotionToItemStack(stack, PotionTypes.WATER)} 只往 NBT 里写 {@code "Potion"}、
 * damage 恒为 0，所以原作那三条药水 AoE 仪式里写的虽然字面是「水瓶」，
 * 实际上<b>任意普通药水都算数</b>（喷溅/滞留药水是别的 item，才不成立）。
 * <p>
 * 只有显式 {@code setNBTSensitive()} 的仪式才额外比 NBT（全表只有 {@code summonSacthoth}），
 * 它的供品都不带 NBT，因此在 1.21 里同样按物品比较即可。
 */
public record Offering(List<String> ids, int count) {

    public static final Offering EMPTY = new Offering(List.of(), 0);

    public static Offering of(String id) {
        return new Offering(List.of(id), 1);
    }

    public static Offering of(String id, int count) {
        return new Offering(List.of(id), count);
    }

    public static Offering anyOf(String... ids) {
        return new Offering(List.of(ids), 1);
    }

    public static Offering anyOf(List<String> ids) {
        return new Offering(List.copyOf(ids), 1);
    }

    /** 一份普通药水（原作的「水瓶」写法在行为上等价于任意药水）。 */
    public static Offering potion() {
        return new Offering(List.of("minecraft:potion"), 1);
    }

    public boolean isEmpty() {
        return ids.isEmpty() || count <= 0;
    }

    /** 展开成实际物品栈（供 JEI 展示与匹配使用）。 */
    public List<ItemStack> stacks() {
        List<ItemStack> stacks = new ArrayList<>(ids.size());
        for (String id : ids) {
            ResourceLocation location = ResourceLocation.tryParse(id);
            if (location == null) {
                continue;
            }
            BuiltInRegistries.ITEM.getOptional(location)
                    .ifPresent(item -> stacks.add(new ItemStack(item, Math.max(1, count))));
        }
        return stacks;
    }

    /** 这份供品是否被给定物品满足（数量由仪式整体校验）。 */
    public boolean matches(ItemStack stack) {
        if (stack.isEmpty() || isEmpty()) {
            return false;
        }
        return ids.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }
}
