package com.shinoow.abyssalcraft.common.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * 通用机器容器：槽位坐标全部来自 {@link MachineKind}，与 1.12 的 {@code Container*} 一一对应。
 * <p>
 * 客户端只拿到方块坐标与 {@link ContainerData}，物品栏通过同一个 {@link MachineBlockEntity} 访问，
 * 因此不需要额外的同步包。
 */
public class MachineMenu extends AbstractContainerMenu {

    private final MachineKind kind;
    private final ItemStackHandler machineInventory;
    private final ContainerData data;
    private final BlockPos pos;

    /** 服务端构造。 */
    public MachineMenu(int containerId, Inventory playerInventory, MachineBlockEntity machine) {
        this(containerId, playerInventory, machine.kind(), machine.items(), machine.data, machine.getBlockPos());
    }

    /** 客户端构造：坐标 + 种类序号，方块实体还没同步时也能摆出正确的槽位。 */
    public MachineMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buffer) {
        this(containerId, playerInventory, clientData(playerInventory, buffer.readBlockPos(),
                MachineKind.values()[buffer.readVarInt()]));
    }

    private record ClientData(MachineKind kind, ItemStackHandler inventory, ContainerData data, BlockPos pos) {
    }

    private static ClientData clientData(Inventory playerInventory, BlockPos pos, MachineKind fallback) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(pos);
        if (blockEntity instanceof MachineBlockEntity machine) {
            return new ClientData(machine.kind(), machine.items(), machine.data, pos);
        }
        return new ClientData(fallback, new ItemStackHandler(fallback.slotCount()), new SimpleContainerData(12), pos);
    }

    private MachineMenu(int containerId, Inventory playerInventory, ClientData clientData) {
        this(containerId, playerInventory, clientData.kind(), clientData.inventory(), clientData.data(),
                clientData.pos());
    }

    public MachineMenu(int containerId, Inventory playerInventory, MachineKind kind,
                       ItemStackHandler machineInventory, ContainerData data, BlockPos pos) {
        super(com.shinoow.abyssalcraft.registry.ACMenus.MACHINE.get(), containerId);
        this.kind = kind;
        this.machineInventory = machineInventory;
        this.data = data;
        this.pos = pos;

        int index = 0;
        for (int i = 0; i < kind.inputCount(); ++i) {
            int[] slot = kind.inputSlot(i);
            if (kind.usesFuel() && i == kind.fuelSlot()) {
                // 燃料槽：原作 ContainerCrystallizer / ContainerTransmutator 的 isItemValidForSlot 只放燃料
                this.addSlot(new RuleSlot(machineInventory, index++, slot[0], slot[1], SlotRule.ANY, 64,
                        stack -> kind.fuelBurnTime(stack) > 0));
            } else {
                this.addSlot(new RuleSlot(machineInventory, index++, slot[0], slot[1], kind.inputRule(i)));
            }
        }
        for (int i = 0; i < kind.outputCount(); ++i) {
            int[] slot = kind.outputSlot(i);
            this.addSlot(new RuleSlot(machineInventory, index++, slot[0], slot[1], kind.outputRule(i)));
        }
        for (int i = 0; i < kind.extraCount(); ++i) {
            int[] slot = kind.extraSlot(i);
            this.addSlot(new RuleSlot(machineInventory, index++, slot[0], slot[1], kind.extraRule(i)));
        }

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, kind.playerInvY() + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, kind.hotbarY()));
        }
        if (data != null) {
            this.addDataSlots(data);
        }
    }

    public MachineKind kind() {
        return this.kind;
    }

    public ContainerData data() {
        return this.data;
    }

    public BlockPos blockPos() {
        return this.pos;
    }

    /** 物质化器：可物质化的条目数（由 ContainerData 第 5 位同步过来）。 */
    public int materializeEntries() {
        return this.data == null ? 0 : this.data.get(5);
    }

    /** 物质化器：展示格当前滚动到的行（ContainerData 第 4 位）。 */
    public int materializeScroll() {
        return this.data == null ? 0 : this.data.get(4);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int machineSlots = this.kind.slotCount();
        if (index < machineSlots) {
            if (!this.moveItemStackTo(stack, machineSlots, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            int inputEnd = this.kind.firstInput() + this.kind.inputCount();
            boolean moved = inputEnd > this.kind.firstInput()
                    && this.moveItemStackTo(stack, this.kind.firstInput(), inputEnd, false);
            if (!moved && this.kind.extraCount() > 0) {
                int extraStart = this.kind.firstExtra();
                moved = this.moveItemStackTo(stack, extraStart, extraStart + this.kind.extraCount(), false);
            }
            // 状态转换器的 7×7 网格挂在输出区但可以放东西（原作 SlotNoInventory），
            // 其余机器的输出槽（NONE / Potion）不参与一键入库，与各原作 Container#quickMoveStack 一致。
            if (!moved && this.kind.outputCount() > 0
                    && this.kind.outputRule(0) == SlotRule.NO_INVENTORY) {
                moved = this.moveItemStackTo(stack, this.kind.firstOutput(),
                        this.kind.firstOutput() + this.kind.outputCount(), false);
            }
            if (!moved) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        // 物质化器的滚动条：1 = 下一行，2 = 上一行（原作 Scrollbar 的滚轮方向）
        if (this.kind == MachineKind.MATERIALIZER) {
            if (this.pos != null && player.level().getBlockEntity(this.pos) instanceof MachineBlockEntity machine) {
                if (id == 1) {
                    machine.scrollMaterializer(1);
                } else if (id == 2) {
                    machine.scrollMaterializer(-1);
                }
            }
            return true;
        }
        return super.clickMenuButton(player, id);
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level().getBlockEntity(this.pos) instanceof MachineBlockEntity
                && player.distanceToSqr(this.pos.getX() + 0.5D, this.pos.getY() + 0.5D, this.pos.getZ() + 0.5D)
                        <= 64.0D;
    }

    /**
     * 带原作放置规则与堆叠上限的槽位，替代裸的 {@link SlotItemHandler}。
     * <p>
     * {@code SlotItemHandler} 的 {@code mayPlace} 默认返回 {@code true}，直接用它等于把原作
     * 每个 {@code Slot} 子类里的 {@code isItemValid} 全部丢掉——袋子能装袋子、PE 槽能吃石头、
     * 药水位能塞圆石，都是这么来的。
     */
    private static final class RuleSlot extends SlotItemHandler {

        private final SlotRule rule;
        private final int limitOverride;
        private final java.util.function.Predicate<ItemStack> extraCheck;

        RuleSlot(ItemStackHandler handler, int index, int x, int y, SlotRule rule) {
            this(handler, index, x, y, rule, -1, null);
        }

        RuleSlot(ItemStackHandler handler, int index, int x, int y, SlotRule rule, int limitOverride,
                 java.util.function.Predicate<ItemStack> extraCheck) {
            super(handler, index, x, y);
            this.rule = rule;
            this.limitOverride = limitOverride;
            this.extraCheck = extraCheck;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            if (stack.isEmpty()) {
                return true;
            }
            if (this.extraCheck != null && !this.extraCheck.test(stack)) {
                return false;
            }
            return this.rule.mayPlace(stack);
        }

        @Override
        public int getMaxStackSize() {
            return Math.min(this.limit(), super.getMaxStackSize());
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return Math.min(this.limit(), super.getMaxStackSize(stack));
        }

        private int limit() {
            return this.limitOverride > 0 ? this.limitOverride : this.rule.limit();
        }
    }
}
