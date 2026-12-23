package com.shinoow.abyssalcraft.common.energy;

/**
 * 方块侧的 PE 容器参数（原作三个接口合并：{@code IEnergyBlock#getMaxEnergy(stack)}、
 * {@code ITieredBlock#getTier()}、{@code IEnergyRelayBlock#getRange()}）。
 * <p>
 * 原作里这三个值都写在方块类上，物品端 {@code ItemPEContainerBlock} 再去问方块。1.21 里方块与物品
 * 是分开的注册对象，所以让方块实现这个接口，{@link com.shinoow.abyssalcraft.common.item.ItemPEContainer}
 * 通过 {@code BlockItem#getBlock()} 反查即可。
 */
public interface PeCapacitySource {

    /** PE 上限（原作 {@code getMaxEnergy(ItemStack)}）。 */
    int peCapacity();

    /** 维度层级，0 表示「无维度款」（原作 {@code EnumDimType#getTier()} 是 meta + 1，无维度款没有这行）。 */
    default int peTier() {
        return 0;
    }

    /** 中继范围（格）。只有能量中继器非零（原作 {@code IEnergyRelayBlock#getRange()}）。 */
    default int peRange() {
        return 0;
    }
}
