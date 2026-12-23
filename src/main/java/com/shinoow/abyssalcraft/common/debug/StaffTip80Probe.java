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
 * 第 80 批探针（{@code -Pstafftip80probe=true}）：工具 / 法杖族 tooltip 逐行对齐原作
 * {@code addInformation}。
 * <p>
 * 覆盖 {@code ItemSpiritTablet}（三行带金色键名参数）、{@code ItemStaffOfRending}
 *（tier 行 + {@code "%s: %d/%d"}）、{@code ItemStaffOfTheGatekeeper} 与 {@code ItemGatewayKey}
 *（默认色、维度行无条件、不可达时暗红斜体警告行、无多余说明行）、{@code ItemSoulReaper}。
 */
@EventBusSubscriber
public final class StaffTip80Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private StaffTip80Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.stafftip80probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        var level = server.overworld();

        // ---- 灵魂石板：4 行，后三行必须是 "Press <键名> to …"
        List<Component> tablet = tooltip(new ItemStack(ACItems.SPIRIT_TABLET.get()), level);
        check("tablet 4 lines", tablet.size() == 4, "" + tablet.size());
        check("tablet[0] Mode: ", tablet.size() > 0 && tablet.get(0).getString().startsWith("Mode: "),
                tablet.isEmpty() ? "empty" : tablet.get(0).getString());
        expectPress(tablet, 1, "to change mode");
        expectPress(tablet, 2, "to open the filter inventory");
        expectPress(tablet, 3, "to clear the current path");

        // ---- 撕裂法杖：tier 行 + 四行 "能量名: n/max"
        for (Item staffItem : List.of(ACItems.STAFF_OF_RENDING.get(),
                ACItems.ABYSSAL_WASTELAND_STAFF_OF_RENDING.get())) {
            List<Component> tip = tooltip(new ItemStack(staffItem), level);
            check("rending 5 lines", tip.size() == 5, "" + tip.size());
            check("rending[0] tier", tip.size() > 0 && tip.get(0).getString().startsWith("Tier "),
                    tip.isEmpty() ? "empty" : tip.get(0).getString());
            check("rending[1] colon format",
                    tip.size() > 1 && tip.get(1).getString().matches(".+: \\d+/\\d+"),
                    tip.size() < 2 ? "missing" : tip.get(1).getString());
            check("rending[1] abyssal energy",
                    tip.size() > 1 && tip.get(1).getString().startsWith("Abyssal Wasteland Energy:"),
                    tip.size() < 2 ? "missing" : tip.get(1).getString());
        }

        // ---- 守门者之杖：5 行说明 + 维度行 + 主世界里必然出现的警告行
        List<Component> staff = tooltip(new ItemStack(ACItems.STAFF_OF_THE_GATEKEEPER.get()), level);
        check("gatekeeper staff 7 lines", staff.size() == 7, "" + staff.size());
        check("gatekeeper[0] plain staff line",
                staff.size() > 0 && staff.get(0).getString().startsWith("The staff of J'zahar"),
                staff.isEmpty() ? "empty" : staff.get(0).getString());
        check("gatekeeper[5] dimension", staff.size() > 5 && staff.get(5).getString().startsWith("Dimension: "),
                staff.size() < 6 ? "missing" : staff.get(5).getString());
        check("gatekeeper[6] warning",
                staff.size() > 6 && staff.get(6).getString().contains("can't create a portal"),
                staff.size() < 7 ? "missing" : staff.get(6).getString());

        // ---- 传送门钥匙：原作 4 行 + 主世界默认目标时的一行警告 = 5 行，不带额外说明行
        List<Component> key = tooltip(new ItemStack(ACItems.GATEWAY_KEY.get()), level);
        check("gateway key lines", key.size() == 5, "" + key.size());
        check("key[0] tier", key.size() > 0 && key.get(0).getString().startsWith("Tier "),
                key.isEmpty() ? "empty" : key.get(0).getString());
        check("key[1] portalplacer.1",
                key.size() > 1 && key.get(1).getString().startsWith("Right-click or Shift"),
                key.size() < 2 ? "missing" : key.get(1).getString());
        check("key[3] dimension", key.size() > 3 && key.get(3).getString().startsWith("Dimension: "),
                key.size() < 4 ? "missing" : key.get(3).getString());
        check("key[4] warning",
                key.size() > 4 && key.get(4).getString().contains("can't create a portal"),
                key.size() < 5 ? "missing" : key.get(4).getString());
        boolean extra = false;
        for (Component line : key) {
            if (line.getString().contains("Portal Anchor")) {
                extra = true;
            }
        }
        check("key has no extra hint line", !extra, "extra=true");

        // ---- 夺魂刃：一行提示 + 灵魂计数
        List<Component> reaper = tooltip(new ItemStack(ACItems.SOUL_REAPER_BLADE.get()), level);
        check("reaper 1 line", reaper.size() == 1, "" + reaper.size());
        check("reaper counter", !reaper.isEmpty() && reaper.get(0).getString().endsWith(": 0/1000"),
                reaper.isEmpty() ? "empty" : reaper.get(0).getString());

        log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
    }

    private static void expectPress(List<Component> tip, int index, String tail) {
        String text = index < tip.size() ? tip.get(index).getString() : "";
        check("press line[" + index + "] " + tail,
                text.startsWith("Press ") && text.contains(" to ") && text.endsWith(tail), text);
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
        System.out.println("[STIP] " + message);
    }
}
