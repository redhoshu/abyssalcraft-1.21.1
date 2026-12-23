package com.shinoow.abyssalcraft.registry;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 创造模式物品栏。
 * <p>
 * 原版 {@code lib/ACTabs} 里是固定几个 {@code CreativeTabs}；1.21.1 改为
 * {@link CreativeModeTab} 注册，条目通过 {@code displayItems} 回调添加。
 */
public final class ACCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AbyssalCraft.MOD_ID);

    /** 主物品栏，图标为死灵之书。 */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN =
            TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.abyssalcraft.main"))
                    .icon(() -> new ItemStack(ACItems.NECRONOMICON.get()))
                    .displayItems((params, output) -> {
                        // 没有 BlockItem 的方块（液态反物质、传送门等）asItem() 是空气，
                        // 直接 accept 会塞进一个空栈，创造栏与 JEI 都会因此报「stack count must be 1」。
                        ACBlocks.BLOCKS.getEntries().forEach(block -> {
                            if (block.value().asItem() != Items.AIR) {
                                output.accept(new ItemStack(block.value()));
                                // 原作 ItemPEContainerBlock#getSubItems：每台 PE 机器紧跟一件「满能量」版，
                                // 否则创造模式里想搬能量还得先找能量收集器慢慢攒。
                                if (block.value().asItem() instanceof com.shinoow.abyssalcraft.common.energy.PEItemCapacity) {
                                    ItemStack full = new ItemStack(block.value());
                                    com.shinoow.abyssalcraft.common.energy.ItemPE.set(full,
                                            com.shinoow.abyssalcraft.common.energy.ItemPE.capacity(full));
                                    output.accept(full);
                                }
                            }
                        });
                        ACItems.ITEMS.getEntries().forEach(item -> {
                            ItemStack stack = new ItemStack(item.value());
                            if (!stack.isEmpty()) {
                                // 原作 AbyssalCraftTool 是 setCreativeTab(null)：开发者彩蛋武器不进创造栏
                                if (item.value() instanceof com.shinoow.abyssalcraft.common.item.ItemDevBlade) {
                                    return;
                                }
                                output.accept(stack);
                            }
                        });
                        // 原作 ItemNecronomicon#getSubItems：除了空书，再放一本满能量的书，
                        // 否则 50000 PE 的汇聚附魔之类的仪式在创造模式里根本没法开局。
                        ACItems.ITEMS.getEntries().forEach(item -> {
                            if (item.value() instanceof com.shinoow.abyssalcraft.common.item.NecronomiconItem) {
                                ItemStack full = new ItemStack(item.value());
                                com.shinoow.abyssalcraft.common.energy.ItemPE.set(full,
                                        com.shinoow.abyssalcraft.common.energy.ItemPE.capacity(full));
                                output.accept(full);
                            }
                        });
                        // 原作 ItemInterdimensionalCage#getSubItems：空笼 + 一笼满 PE 的版本，
                        // 否则创造模式里想试捕获还得先找能量容器。
                        {
                            ItemStack fullCage = new ItemStack(ACItems.INTERDIMENSIONAL_CAGE.get());
                            com.shinoow.abyssalcraft.common.energy.ItemPE.set(fullCage,
                                    com.shinoow.abyssalcraft.common.energy.ItemPE.capacity(fullCage));
                            output.accept(fullCage);
                        }
                        // 原作 ItemStoneTablet#getSubItems：空石板 + 一块"有容器但空着"的 + 一块被诅咒的。
                        {
                            ItemStack empty = new ItemStack(ACItems.STONE_TABLET.get());
                            empty.set(com.shinoow.abyssalcraft.registry.ACDataComponents.TABLET_ITEMS.get(),
                                    java.util.List.of());
                            empty.set(com.shinoow.abyssalcraft.registry.ACDataComponents.TABLET_POT_ENERGY.get(),
                                    0.0F);
                            output.accept(empty);
                            ItemStack cursed = new ItemStack(ACItems.STONE_TABLET.get());
                            com.shinoow.abyssalcraft.common.item.ItemStoneTablet.setCursed(cursed);
                            output.accept(cursed);
                        }
                        // 原作 ItemScroll#getSubItems：把所有法术分别刻进高级/反物质/湮灭卷轴副本。
                        for (com.shinoow.abyssalcraft.common.spell.SpellKind spell
                                : com.shinoow.abyssalcraft.common.spell.SpellKind.values()) {
                            // 两张新增的专属卷轴只由自己的卷轴承载（品质 UNIQUE），不再刻到别的卷轴上。
                            if (spell == com.shinoow.abyssalcraft.common.spell.SpellKind.MINER
                                    || spell == com.shinoow.abyssalcraft.common.spell.SpellKind.FREEDOM) {
                                continue;
                            }
                            for (var holder : java.util.List.of(ACItems.GREATER_SCROLL,
                                    ACItems.ANTIMATTER_SCROLL, ACItems.OBLIVION_SCROLL)) {
                                output.accept(com.shinoow.abyssalcraft.common.item.ItemScroll.inscribe(
                                        new ItemStack(holder.get()), spell));
                            }
                        }
                    })
                    .build());

    private ACCreativeTabs() {}

    public static void register(IEventBus modBus) {
        TABS.register(modBus);
    }
}
