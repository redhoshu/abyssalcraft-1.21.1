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
 * 第 79 批探针（{@code -Pitemtip79probe=true}）：物品层原作 {@code addInformation} 全表。
 * <p>
 * 覆盖 {@code ItemCorb / ItemOC / ItemFaceBook / ItemGatekeeperEssence / ItemScriptures /
 * ItemCoraliumBow / ItemNecronomicon}，其中嬗变宝石还带「容器物品」行为（磨损而非消耗）。
 */
@EventBusSubscriber
public final class ItemTip79Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private ItemTip79Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.itemtip79probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        var level = server.overworld();

        // ---- 嬗变宝石：耐久 10 / 容器物品 / 两行提示
        ItemStack gem = new ItemStack(ACItems.TRANSMUTATION_GEM.get());
        check("gem maxDamage==10", gem.getMaxDamage() == 10, "" + gem.getMaxDamage());
        check("gem stacksTo 1", gem.getMaxStackSize() == 1, "" + gem.getMaxStackSize());
        check("gem has remaining", gem.getItem().hasCraftingRemainingItem(gem), "false");
        ItemStack worn = gem.getItem().getCraftingRemainingItem(gem);
        check("gem wears by 1", worn.getDamageValue() == 1, "" + worn.getDamageValue());
        ItemStack broken = gem.copy();
        broken.setDamageValue(10);
        check("gem no remaining at 10", !broken.getItem().hasCraftingRemainingItem(broken), "true");
        check("gem name aqua",
                gem.getHoverName().getStyle().getColor() != null
                        && gem.getHoverName().getStyle().getColor().getValue() == 0x55FFFF,
                String.valueOf(gem.getHoverName().getStyle().getColor()));
        List<Component> gemTip = tooltip(gem, level);
        check("gem tip 2 lines", gemTip.size() == 2, "" + gemTip.size());
        check("gem tip[0] corb", !gemTip.isEmpty() && gemTip.get(0).getString().contains("alter properties"),
                gemTip.isEmpty() ? "empty" : gemTip.get(0).getString());
        check("gem tip[1] 10/10", gemTip.size() > 1 && gemTip.get(1).getString().equals("10/10"),
                gemTip.size() < 2 ? "missing" : gemTip.get(1).getString());
        check("gem tip hides counter in advanced",
                tooltip(gem, level, TooltipFlag.ADVANCED).size() == 1,
                "" + tooltip(gem, level, TooltipFlag.ADVANCED).size());

        // ---- 湮灭催化剂 / 千面之书 / 守门者精华 / 万知圣典
        expect2("oc", ACItems.OBLIVION_CATALYST.get(), level, "stare", "where you are");
        expect2("facebook", ACItems.BOOK_OF_MANY_FACES.get(), level, "listen closely", "lost souls");
        expect2("gatekeeperessence", ACItems.ESSENCE_OF_THE_GATEKEEPER.get(), level,
                "fragment", "pulsating");
        List<Component> sc = tooltip(new ItemStack(ACItems.SCRIPTURES_OF_OMNISCIENCE.get()), level);
        check("scriptures 1 line", sc.size() == 1, "" + sc.size());
        check("scriptures text", !sc.isEmpty() && sc.get(0).getString().contains("all in your hands"),
                sc.isEmpty() ? "empty" : sc.get(0).getString());

        // ---- 珊瑚长弓
        expect2("corbow", ACItems.CORALIUM_LONGBOW.get(), level, "Arrows will apply", "Coralium Plague");

        // ---- 死灵之书五本：首行是等级
        for (int tier = 0; tier <= 4; tier++) {
            Item book = switch (tier) {
                case 0 -> ACItems.NECRONOMICON.get();
                case 1 -> ACItems.NECRONOMICON_ABYSSAL_WASTELAND.get();
                case 2 -> ACItems.NECRONOMICON_DREADLANDS.get();
                case 3 -> ACItems.NECRONOMICON_OMOTHOL.get();
                default -> ACItems.ABYSSALNOMICON.get();
            };
            List<Component> tip = tooltip(new ItemStack(book), level);
            check("book tier " + tier,
                    !tip.isEmpty() && tip.get(0).getString().equals("Tier " + tier),
                    tip.isEmpty() ? "empty" : tip.get(0).getString());
        }

        log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
    }

    private static void expect2(String tag, Item item, net.minecraft.world.level.Level level,
            String first, String second) {
        List<Component> tip = tooltip(new ItemStack(item), level);
        check(tag + " 2 lines", tip.size() == 2, "" + tip.size());
        check(tag + " [0]=" + first, tip.size() > 0 && tip.get(0).getString().contains(first),
                tip.isEmpty() ? "empty" : tip.get(0).getString());
        check(tag + " [1]=" + second, tip.size() > 1 && tip.get(1).getString().contains(second),
                tip.size() < 2 ? "missing" : tip.get(1).getString());
    }

    private static List<Component> tooltip(ItemStack stack, net.minecraft.world.level.Level level) {
        return tooltip(stack, level, TooltipFlag.NORMAL);
    }

    private static List<Component> tooltip(ItemStack stack, net.minecraft.world.level.Level level,
            TooltipFlag flag) {
        List<Component> lines = new ArrayList<>();
        stack.getItem().appendHoverText(stack, Item.TooltipContext.of(level), lines, flag);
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
        System.out.println("[ITIP] " + message);
    }
}
