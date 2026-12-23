package com.shinoow.abyssalcraft.common.item;

import com.shinoow.abyssalcraft.registry.ACDataComponents;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 挂在物品上的容器（原作 {@code InventoryCrystalBag} / {@code InventorySpiritTablet} 的 1:1 替代）。
 * <p>
 * 内容存在物品的 {@code abyssalcraft:item_container} 组件里，任何一次格子变动都立刻写回宿主物品。
 */
public class ItemStackStorageHandler extends ItemStackHandler {

    private final ItemStack host;

    public ItemStackStorageHandler(ItemStack host, int size) {
        super(size);
        this.host = host;
        List<ItemStack> saved = host.getOrDefault(ACDataComponents.ITEM_CONTAINER.get(), List.of());
        for (int i = 0; i < size && i < saved.size(); ++i) {
            this.stacks.set(i, saved.get(i).copy());
        }
    }

    @Override
    protected void onContentsChanged(int slot) {
        this.flush();
    }

    /** 把当前格子写回宿主物品的组件（顺序即格子顺序，空位保留空栈）。 */
    public void flush() {
        this.host.set(ACDataComponents.ITEM_CONTAINER.get(), new ArrayList<>(this.stacks));
    }
}
