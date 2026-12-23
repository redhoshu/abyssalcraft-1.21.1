package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.item.ItemStoneTablet;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACDataComponents;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 81 批探针（{@code -Ptablet81probe=true}）：灵魂石板的物品行为 + 七尊装饰雕像。
 * <p>
 * 石板部分对齐原作 {@code ItemStoneTablet}：{@code hasInventory}（两个标签同时存在）才出两行提示、
 * {@code Cursed} 出暗紫提示、{@code hasEffect} 只在有货时亮。
 */
@EventBusSubscriber
public final class StoneTablet81Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private StoneTablet81Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.tablet81probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        var level = server.overworld();

        // ---- 空石板：没有任何提示，也不发光
        ItemStack blank = new ItemStack(ACItems.STONE_TABLET.get());
        check("blank no inventory", !ItemStoneTablet.hasInventory(blank), "true");
        check("blank no foil", !blank.getItem().isFoil(blank), "true");
        check("blank no tooltip", tooltip(blank, level).isEmpty(),
                "" + tooltip(blank, level).size());

        // ---- 装了 2 个泥土：PE = 2 × (64/64) = 2，内容 1 组
        ItemStack loaded = new ItemStack(ACItems.STONE_TABLET.get());
        loaded.set(ACDataComponents.TABLET_ITEMS.get(), List.of(new ItemStack(Items.DIRT, 2)));
        loaded.set(ACDataComponents.TABLET_POT_ENERGY.get(), 2.0F);
        check("loaded has inventory", ItemStoneTablet.hasInventory(loaded), "false");
        check("loaded foil", loaded.getItem().isFoil(loaded), "false");
        check("loaded stack count", ItemStoneTablet.storedStacks(loaded) == 1,
                "" + ItemStoneTablet.storedStacks(loaded));
        List<Component> loadedTip = tooltip(loaded, level);
        check("loaded tip 2 lines", loadedTip.size() == 2, "" + loadedTip.size());
        check("loaded tip[0] 2 PE", loadedTip.size() > 0 && loadedTip.get(0).getString().equals("2 PE"),
                loadedTip.isEmpty() ? "empty" : loadedTip.get(0).getString());
        check("loaded tip[1] 1 stacks",
                loadedTip.size() > 1 && loadedTip.get(1).getString().equals("1 stacks"),
                loadedTip.size() < 2 ? "missing" : loadedTip.get(1).getString());

        // ---- 只写列表、不写 PE：原作要求两个标签都在，所以既不算有货也不出提示
        ItemStack half = new ItemStack(ACItems.STONE_TABLET.get());
        half.set(ACDataComponents.TABLET_ITEMS.get(), List.of(new ItemStack(Items.DIRT, 1)));
        check("half tag not inventory", !ItemStoneTablet.hasInventory(half), "true");
        check("half tag no tooltip", tooltip(half, level).isEmpty(), "" + tooltip(half, level).size());

        // ---- 被诅咒：暗紫提示（首行），有无内容都会出现
        ItemStack cursed = new ItemStack(ACItems.STONE_TABLET.get());
        ItemStoneTablet.setCursed(cursed);
        check("cursed flag", ItemStoneTablet.isCursed(cursed), "false");
        List<Component> cursedTip = tooltip(cursed, level);
        check("cursed tip 1 line", cursedTip.size() == 1, "" + cursedTip.size());
        check("cursed tip text", !cursedTip.isEmpty() && cursedTip.get(0).getString().equals("Cursed"),
                cursedTip.isEmpty() ? "empty" : cursedTip.get(0).getString());
        check("cursed tip dark purple",
                !cursedTip.isEmpty() && cursedTip.get(0).getStyle().getColor() != null
                        && cursedTip.get(0).getStyle().getColor().getValue() == 0xAA00AA,
                cursedTip.isEmpty() ? "empty" : String.valueOf(cursedTip.get(0).getStyle().getColor()));

        // ---- 七尊装饰雕像：注册、硬度/抗性、名字前缀、一行提示
        int index = 0;
        for (var statue : ACBlocks.DECORATIVE_STATUES) {
            String label = "deco[" + index + "]";
            var block = statue.get();
            ItemStack stack = new ItemStack(block);
            check(label + " has item", !stack.isEmpty(), "empty");
            check(label + " hardness 6", block.defaultBlockState().getDestroySpeed(level, null) == 6.0F,
                    "" + block.defaultBlockState().getDestroySpeed(level, null));
            check(label + " blast 12", block.getExplosionResistance() == 12.0F,
                    "" + block.getExplosionResistance());
            check(label + " name prefixed", stack.getHoverName().getString().startsWith("Decorative "),
                    stack.getHoverName().getString());
            List<Component> tip = tooltip(stack, level);
            check(label + " 1 tooltip line", tip.size() == 1, "" + tip.size());
            check(label + " tooltip text",
                    !tip.isEmpty() && tip.get(0).getString().startsWith("This block is purely for decoration"),
                    tip.isEmpty() ? "empty" : tip.get(0).getString());
            index++;
        }

        log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
    }

    private static List<Component> tooltip(ItemStack stack, net.minecraft.world.level.Level level) {
        List<Component> lines = new ArrayList<>();
        stack.getItem().appendHoverText(stack, Item.TooltipContext.of(level), lines, TooltipFlag.NORMAL);
        return lines;
    }

    private static void check(String name, boolean ok, String actual) {
        if (ok) {
            OK[0]++;
        } else {
            BAD[0]++;
            log("[DIFF] " + name + " actual=" + actual);
        }
    }

    private static void log(String message) {
        System.out.println("[T81] " + message);
    }
}
