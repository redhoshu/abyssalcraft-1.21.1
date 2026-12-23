package com.shinoow.abyssalcraft.common.energy;

import net.minecraft.world.item.ItemStack;

/**
 * 自带非默认 PE 上限的物品（原作 {@code IEnergyContainerItem#getMaxEnergy(stack)}）。
 * <p>
 * 原作每个实现类各自返回上限：死灵之书 5000…100000、跨维度笼 1000、其余 10000。
 * {@link ItemPE#capacity(ItemStack)} 优先问这个接口，没实现才落到 10000。
 */
public interface PEItemCapacity {

    float peCapacity(ItemStack stack);
}
