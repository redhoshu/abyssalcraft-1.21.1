package com.shinoow.abyssalcraft.common.machine;

import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.item.ItemStaffOfRending;
import com.shinoow.abyssalcraft.common.item.NecronomiconItem;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.ShulkerBoxBlock;

/**
 * 机器槽位的放置规则，逐个对应 1.12.2 原作 {@code common/inventory/Slot*.java} 里的 {@code isItemValid}。
 * <p>
 * 原作每台机器、每个槽位都是一个独立的 {@code Slot} 子类，校验写在子类里；
 * 本仓的机器界面是通用实现（一份 {@link MachineMenu} 服务九台机器），规则就下沉到本枚举，
 * 由 {@link MachineKind} 按槽位索引给出。少了这一层，所有槽位都退化成"什么都能放"。
 */
public enum SlotRule {

    /** 无限制（原作直接用裸 {@code Slot}，例如结晶器 / 转化器的输入槽）。 */
    ANY(64) {
        @Override
        public boolean mayPlace(ItemStack stack) {
            return true;
        }
    },

    /** 输出槽：原作 {@code SlotCrystallizer} / {@code SlotTransmutator} / {@code SlotMaterializer} / {@code SlotRendingOutput} / {@code SlotDepositionerOutput} 一律 {@code return false}。 */
    NONE(64) {
        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    },

    /** 只收晶体：原作 {@code SlotCrystal} + {@code APIUtils.isCrystal}（水晶袋 36 格用它）。 */
    CRYSTAL(64) {
        @Override
        public boolean mayPlace(ItemStack stack) {
            return ACItems.isCrystal(stack);
        }
    },

    /** 只收水晶袋：原作 {@code SlotCrystalBag}（物质化器第 1 格）。 */
    CRYSTAL_BAG(1) {
        @Override
        public boolean mayPlace(ItemStack stack) {
            Item item = stack.getItem();
            return item == ACItems.CRYSTAL_BAG.get()
                    || item == ACItems.CRYSTAL_BAG_SMALL.get()
                    || item == ACItems.CRYSTAL_BAG_MEDIUM.get()
                    || item == ACItems.CRYSTAL_BAG_LARGE.get()
                    || item == ACItems.CRYSTAL_BAG_HUGE.get();
        }
    },

    /** 只收死灵之书：原作 {@code SlotNecronomicon}（物质化器第 2 格）。 */
    NECRONOMICON(1) {
        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.getItem() instanceof NecronomiconItem;
        }
    },

    /** 只收未诅咒石板：原作 {@code SlotStoneTablet}（沉积器 / 状态转换器的石板格）。 */
    STONE_TABLET(1) {
        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.getItem() == ACItems.STONE_TABLET.get() && !isCursedTablet(stack);
        }
    },

    /** 只收「自己没有物品栏」的东西：原作 {@code SlotNoInventory}（灵魂石板 5 格、状态转换器 7×7 网格）。 */
    NO_INVENTORY(64) {
        @Override
        public boolean mayPlace(ItemStack stack) {
            return !hasAnInventory(stack);
        }
    },

    /** 只收能存 PE 的物品：原作 {@code SlotEnergyContainer}（能量容器两格、撕裂基座第一格）。 */
    PE_ITEM(1) {
        @Override
        public boolean mayPlace(ItemStack stack) {
            return ItemPE.accepts(stack);
        }
    },

    /** 只收撕裂之杖：原作 {@code SlotRendingStaff}（撕裂基座第二格）。 */
    RENDING_STAFF(1) {
        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.getItem() instanceof ItemStaffOfRending;
        }
    },

    /** 药水位，堆叠上限 1：原作 {@code ContainerSequentialBrewingStand.Potion}。 */
    POTION(1) {
        @Override
        public boolean mayPlace(ItemStack stack) {
            return canHoldPotion(stack);
        }
    },

    /** 酿造材料位：只收本机配方表认得的下料。 */
    BREW_INGREDIENT(64) {
        @Override
        public boolean mayPlace(ItemStack stack) {
            return MachineKind.BREWING_STAND.isBrewIngredient(stack);
        }
    },

    /** 燃料位：原作 {@code Fuel} 只收烈焰粉，上限 64。 */
    BREW_FUEL(64) {
        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.is(Items.BLAZE_POWDER);
        }
    };

    private final int limit;

    SlotRule(int limit) {
        this.limit = limit;
    }

    /** 该槽位能放这件东西吗（原作 {@code Slot#isItemValid}）。 */
    public abstract boolean mayPlace(ItemStack stack);

    /** 该槽位的堆叠上限（原作 {@code Slot#getSlotStackLimit}）。 */
    public int limit() {
        return this.limit;
    }

    /** 原作 {@code ContainerSequentialBrewingStand.Potion.canHoldPotion}：三种药水 + 空玻璃瓶。 */
    public static boolean canHoldPotion(ItemStack stack) {
        return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION)
                || stack.is(Items.LINGERING_POTION) || stack.is(Items.GLASS_BOTTLE);
    }

    /** 原作 {@code ItemStoneTablet#isCursed}：灌满 PE 被取走后留下 {@code "Cursed"} 标记。 */
    public static boolean isCursedTablet(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().getBoolean("Cursed");
    }

    /** 标记石板为已诅咒（原作 {@code ItemStoneTablet#setCursed}）。 */
    public static void curseTablet(ItemStack stack) {
        CustomData existing = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        net.minecraft.nbt.CompoundTag tag = existing.copyTag();
        tag.putBoolean("Cursed", true);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    /**
     * 原作 {@code APIUtils.hasAnInventory}：白名单式判断，不认「任意带容器组件的物品」。
     * <p>
     * 原文只列了灵魂石板、任意潜影盒、四种尺寸水晶袋、石板这七类。
     */
    public static boolean hasAnInventory(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        if (item == ACItems.SPIRIT_TABLET.get() || item == ACItems.STONE_TABLET.get()
                || item == ACItems.CRYSTAL_BAG.get()
                || item == ACItems.CRYSTAL_BAG_SMALL.get()
                || item == ACItems.CRYSTAL_BAG_MEDIUM.get()
                || item == ACItems.CRYSTAL_BAG_LARGE.get()
                || item == ACItems.CRYSTAL_BAG_HUGE.get()) {
            return true;
        }
        return item instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock;
    }
}
