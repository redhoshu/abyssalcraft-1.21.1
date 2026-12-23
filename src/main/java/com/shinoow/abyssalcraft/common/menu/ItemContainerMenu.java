package com.shinoow.abyssalcraft.common.menu;

import com.shinoow.abyssalcraft.common.item.ItemStackStorageHandler;
import com.shinoow.abyssalcraft.common.item.ItemStorageContainer;
import com.shinoow.abyssalcraft.registry.ACMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

/** 物品自带容器的菜单：槽位坐标全部来自 1.12.2 原作 {@code ContainerCrystalBag} / {@code ContainerSpiritTablet}。 */
public class ItemContainerMenu extends AbstractContainerMenu {

    private final Player owner;
    private final InteractionHand hand;
    private final ItemStorageContainer item;
    private final ItemStackStorageHandler handler;

    public ItemContainerMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, buf.readEnum(InteractionHand.class));
    }

    public ItemContainerMenu(int id, Inventory inventory, InteractionHand hand) {
        super(ACMenus.ITEM_CONTAINER.get(), id);
        this.owner = inventory.player;
        this.hand = hand;
        ItemStack stack = this.owner.getItemInHand(hand);
        this.item = (ItemStorageContainer) stack.getItem();
        this.handler = new ItemStackStorageHandler(stack, this.item.slotCount());

        for (int row = 0; row < this.item.rows(); ++row) {
            for (int col = 0; col < this.item.columns(); ++col) {
                this.addSlot(new FilteredSlot(this.handler, col + row * this.item.columns(),
                        this.item.firstX() + col * 18, this.item.firstY() + row * 18, this.item));
            }
        }
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, this.item.playerInvY() + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, this.item.hotbarY()));
        }
    }

    public ItemStorageContainer containerItem() {
        return this.item;
    }

    public InteractionHand hand() {
        return this.hand;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.getItemInHand(this.hand).getItem() == this.item;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack inSlot = slot.getItem();
            result = inSlot.copy();
            int containerSlots = this.item.slotCount();
            if (index < containerSlots) {
                if (!this.moveItemStackTo(inSlot, containerSlots, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(inSlot, 0, containerSlots, false)) {
                return ItemStack.EMPTY;
            }
            if (inSlot.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    /**
     * 带放置限制的槽位，替代裸的 {@link SlotItemHandler}。
     * <p>
     * 原作的容器槽都是各自一个 {@code Slot} 子类（水晶袋 {@code SlotCrystal} 只收晶体，
     * 石板 {@code SlotStoneTablet} 只收未诅咒的石板）；1.21 这边统一走这个类，把判据交给物品自己。
     * 少了这一层，水晶袋会把任何东西都收进去，包括另一只水晶袋、甚至它自己。
     */
    private static final class FilteredSlot extends SlotItemHandler {

        private final ItemStorageContainer container;

        FilteredSlot(ItemStackStorageHandler handler, int index, int x, int y, ItemStorageContainer container) {
            super(handler, index, x, y);
            this.container = container;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.isEmpty() || this.container.mayStore(stack);
        }
    }
}
