package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 82 批探针（{@code -Pscroll82probe=true}）：卷轴提示回到原作的一行。
 * <p>
 * 原作 {@code ItemScroll#addInformation} 只写 {@code tooltip.tiereditem.tier}+质量：
 * BASIC 0 / LESSER 1 / MODERATE 2 / GREATER 3 / UNIQUE 4。本仓此前把"品质名 + 法术名 + 充能 + PE"四行都塞进提示里。
 */
@EventBusSubscriber
public final class Scroll82Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private Scroll82Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.scroll82probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        var level = server.overworld();

        expectTier("basic", ACItems.BASIC_SCROLL.get(), 0, level);
        expectTier("lesser", ACItems.LESSER_SCROLL.get(), 1, level);
        expectTier("moderate", ACItems.MODERATE_SCROLL.get(), 2, level);
        expectTier("greater", ACItems.GREATER_SCROLL.get(), 3, level);
        expectTier("antimatter", ACItems.ANTIMATTER_SCROLL.get(), 4, level);
        expectTier("oblivion", ACItems.OBLIVION_SCROLL.get(), 4, level);

        // 刻了法术之后仍然只有一行（原作不把法术写进提示）
        ItemStack inscribed = com.shinoow.abyssalcraft.common.item.ItemScroll.inscribe(
                new ItemStack(ACItems.GREATER_SCROLL.get()),
                com.shinoow.abyssalcraft.common.spell.SpellKind.values()[0]);
        List<Component> tip = tooltip(inscribed, level);
        check("inscribed scroll still 1 line", tip.size() == 1, "" + tip.size());

        log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
    }

    private static void expectTier(String tag, Item item, int quality, net.minecraft.world.level.Level level) {
        List<Component> tip = tooltip(new ItemStack(item), level);
        check(tag + " 1 line", tip.size() == 1, "" + tip.size());
        check(tag + " tier line", !tip.isEmpty() && tip.get(0).getString().equals("Tier " + quality),
                tip.isEmpty() ? "empty" : tip.get(0).getString());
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
        System.out.println("[S82] " + message);
    }
}
