package com.shinoow.abyssalcraft.common.energy;

import com.shinoow.abyssalcraft.common.item.NecronomiconItem;
import com.shinoow.abyssalcraft.registry.ACDataComponents;
import net.minecraft.world.item.ItemStack;

/**
 * 物品上的 PE 存取（原作 {@code IEnergyContainerItem} + {@code PEUtils}）。
 * <p>
 * 1.21 用数据组件存数值，读写都是不可变替换，因此这里提供静态工具而不是 Capability。
 * <p>
 * <b>容量按物品分档</b>：原作 {@code ItemNecronomicon#getMaxEnergy} 给五本死灵之书分别定义了
 * 5000 / 10000 / 20000 / 40000 / 100000 PE，其余 PE 容器统一 10000。之前这里写死 10000，
 * 导致 20000 PE 的治愈仪式、50000 PE 的汇聚附魔仪式永远「能量不足」，仪式必然不生效。
 */
public final class ItemPE {

    /** 非死灵之书类 PE 容器的上限（原作里基座/容器物品的量级）。 */
    public static final float MAX = 10_000.0F;

    private ItemPE() {}

    /** 这件物品能装多少 PE：书按书等级分档，自带上限的物品（如笼子 1000）自己报，其余走默认上限。 */
    public static float capacity(ItemStack stack) {
        if (stack.getItem() instanceof PEItemCapacity custom) {
            return custom.peCapacity(stack);
        }
        if (stack.getItem() instanceof NecronomiconItem book) {
            return book.getMaxPE();
        }
        return MAX;
    }

    /** 这件物品能不能装 PE：死灵之书、卷轴、自带上限的容器（方块物品等）、或任何已经带 PE 组件的容器。 */
    public static boolean accepts(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.getItem() instanceof NecronomiconItem
                || stack.getItem() instanceof PEItemCapacity
                || stack.has(ACDataComponents.PE_STORED.get());
    }

    public static float get(ItemStack stack) {
        return stack.getOrDefault(ACDataComponents.PE_STORED.get(), 0.0F);
    }

    public static void set(ItemStack stack, float value) {
        stack.set(ACDataComponents.PE_STORED.get(), Math.max(0.0F, Math.min(capacity(stack), value)));
    }

    /** 充能，返回溢出量。 */
    public static float add(ItemStack stack, float amount) {
        float max = capacity(stack);
        float current = get(stack);
        float target = Math.min(max, current + amount);
        set(stack, target);
        return Math.max(0.0F, current + amount - max);
    }

    /** 抽取，返回实际抽到的量。 */
    public static float drain(ItemStack stack, float amount) {
        float current = get(stack);
        float taken = Math.min(current, amount);
        set(stack, current - taken);
        return taken;
    }
}
