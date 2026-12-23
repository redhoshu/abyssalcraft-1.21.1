package com.shinoow.abyssalcraft.integration.jei;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.item.ItemStack;

/**
 * 机器配方视图（只读快照，专供 JEI 展示）。
 * <p>
 * 数值全部取自 {@code MachineKind}，不在 JEI 侧另写一份，避免两处数字走样。
 *
 * @param id      配方标识，用于 JEI 去重与右击来源
 * @param inputs  输入格（酿造台是两个：药水 + 材料）
 * @param outputs 产物格
 * @param pe      单次消耗 PE，0 表示不用电
 * @param ticks   单次耗时
 */
public record MachineRecipe(String id, List<ItemStack> inputs, List<ItemStack> outputs,
                            int pe, int ticks) {

    public ItemStack input(int index) {
        return index < this.inputs.size() ? this.inputs.get(index) : ItemStack.EMPTY;
    }

    @Nullable
    public ItemStack output() {
        return this.outputs.isEmpty() ? null : this.outputs.getFirst();
    }
}
