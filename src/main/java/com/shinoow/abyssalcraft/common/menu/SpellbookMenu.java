package com.shinoow.abyssalcraft.common.menu;

import com.shinoow.abyssalcraft.api.spell.ScrollType;
import com.shinoow.abyssalcraft.api.spell.SpellInscription;
import com.shinoow.abyssalcraft.common.item.ItemScroll;
import com.shinoow.abyssalcraft.common.spell.SpellKind;
import com.shinoow.abyssalcraft.registry.ACMenus;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 死灵之书的「创建法术」界面，1:1 对照 1.12.2 的 {@code ContainerSpellbook}。
 * <p>
 * 六个槽位摆成一个五边形 + 中心：中心放空白卷轴（原作 slot 0，坐标 51,73），
 * 五个环位放材料（原作 slot 1..5，坐标 51,48 / 76,69 / 65,98 / 37,98 / 26,69），
 * 输出槽在 134,73；材料凑齐且书等级、卷轴等级都够，输出槽就出现已刻录卷轴，
 * 取走时每个输入各扣 1（原作 {@code SlotSpellOutput#onTake}）。
 */
public class SpellbookMenu extends AbstractContainerMenu {

    private static final int[][] RING_XY = { {51, 73}, {51, 48}, {76, 69}, {65, 98}, {37, 98}, {26, 69} };

    private final Player owner;
    private final SimpleContainer inputs = new SimpleContainer(6);
    private final SimpleContainer output = new SimpleContainer(1);
    private final ItemStack book;
    private final net.minecraft.world.InteractionHand hand;
    private final int bookType;

    public SpellbookMenu(int id, Inventory inventory, net.minecraft.network.FriendlyByteBuf buf) {
        this(id, inventory, buf.readEnum(net.minecraft.world.InteractionHand.class));
    }

    public SpellbookMenu(int id, Inventory inventory, net.minecraft.world.InteractionHand hand) {
        this(id, inventory, inventory.player.getItemInHand(hand), hand);
    }

    public SpellbookMenu(int id, Inventory inventory, ItemStack book) {
        this(id, inventory, book, net.minecraft.world.InteractionHand.MAIN_HAND);
    }

    public SpellbookMenu(int id, Inventory inventory, ItemStack book, net.minecraft.world.InteractionHand hand) {
        super(ACMenus.SPELLBOOK.get(), id);
        this.owner = inventory.player;
        this.book = book;
        this.hand = hand;
        this.bookType = book.getItem() instanceof com.shinoow.abyssalcraft.common.item.NecronomiconItem necronomicon
                ? necronomicon.getBookType() : 0;

        // 中心槽：只收空白卷轴
        this.addSlot(new Slot(this.inputs, 0, RING_XY[0][0], RING_XY[0][1]) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof ItemScroll
                        && ItemScroll.getInscribedSpell(stack) == null;
            }
        });
        for (int i = 1; i < 6; i++) {
            this.addSlot(new Slot(this.inputs, i, RING_XY[i][0], RING_XY[i][1]));
        }
        this.addSlot(new OutputSlot(this.output, 0, 134, 73));

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 156 + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 214));
        }
        this.refreshOutput();
    }

    /** 书自己的 PE（界面左上角的 x/y PE）。 */
    public float pe() {
        return com.shinoow.abyssalcraft.common.energy.ItemPE.get(this.book);
    }

    public float maxPe() {
        return com.shinoow.abyssalcraft.common.energy.ItemPE.capacity(this.book);
    }

    /** 当前材料组合命中的法术；没有则为 {@code null}。 */
    public SpellKind matchedSpell() {
        ItemStack parchment = this.inputs.getItem(0);
        if (!(parchment.getItem() instanceof ItemScroll scroll) || ItemScroll.getInscribedSpell(parchment) != null) {
            return null;
        }
        ScrollType type = scroll.getScrollType(parchment);
        List<ItemStack> ring = new ArrayList<>(5);
        for (int i = 1; i < 6; i++) {
            ring.add(this.inputs.getItem(i));
        }
        for (SpellKind spell : SpellKind.values()) {
            SpellInscription.Entry entry = SpellInscription.of(spell);
            if (entry == null || this.bookType < entry.bookType()) {
                continue;
            }
            if (type.getQuality() < spell.scrollType().getQuality()) {
                continue;
            }
            if (SpellInscription.matches(entry, ring)) {
                return spell;
            }
        }
        return null;
    }

    private void refreshOutput() {
        SpellKind spell = this.matchedSpell();
        this.output.setItem(0, spell == null
                ? ItemStack.EMPTY
                : ItemScroll.inscribe(this.inputs.getItem(0), spell));
    }

    @Override
    public void slotsChanged(net.minecraft.world.Container container) {
        super.slotsChanged(container);
        if (container == this.inputs) {
            this.refreshOutput();
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return player == this.owner && player.getItemInHand(this.hand).getItem() == this.book.getItem();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack moving = slot.getItem();
            result = moving.copy();
            if (index < 7) {
                if (!this.moveItemStackTo(moving, 7, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(moving, ItemStack.EMPTY);
            } else if (!this.moveItemStackTo(moving, 1, 6, false)) {
                return ItemStack.EMPTY;
            }
            if (moving.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        // 原作 ContainerSpellbook#onContainerClosed：六个输入槽的物品掉回玩家身上
        if (!player.level().isClientSide()) {
            this.clearContainer(player, this.inputs);
        }
    }

    /** 输出槽：不可放入；取走时把每个输入各扣 1。 */
    private class OutputSlot extends Slot {

        OutputSlot(net.minecraft.world.Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
            for (int i = 0; i < 6; i++) {
                ItemStack input = SpellbookMenu.this.inputs.getItem(i);
                if (!input.isEmpty()) {
                    SpellbookMenu.this.inputs.removeItem(i, 1);
                }
            }
            SpellbookMenu.this.refreshOutput();
            super.onTake(player, stack);
        }
    }
}


