package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.registry.ACBlocks;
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
 * 第 78 批探针（{@code -Pblocktip78probe=true}）：方块物品层的原作 {@code addInformation}。
 * <p>
 * 原作 {@code ItemBlockAC} 只给壁画加一行硬编码 "WIP"；{@code ItemPEContainerBlock} 给衰败神像加两行。
 * 这两处以前完全没有对应实现，这里直接跑真实的 {@code appendHoverText} 并核对语言键解析结果。
 */
@EventBusSubscriber
public final class BlockTip78Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private BlockTip78Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.blocktip78probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        var level = server.overworld();

        // 1. 壁画：只多一行 "WIP"（原作硬编码，不翻译）
        List<Component> mural = tooltip(ACBlocks.MURAL.get().asItem(), level);
        check("mural lines==1", mural.size() == 1, "" + mural.size());
        check("mural[0]==WIP", !mural.isEmpty() && mural.get(0).getString().equals("WIP"),
                mural.isEmpty() ? "empty" : mural.get(0).getString());

        // 2. 衰败神像：两行说明
        List<Component> idol = tooltip(ACBlocks.IDOL_OF_FADING.get().asItem(), level);
        check("idol lines==2", idol.size() == 2, "" + idol.size());
        check("idol[0] summon", idol.size() > 0 && idol.get(0).getString().contains("summon"),
                idol.isEmpty() ? "empty" : idol.get(0).getString());
        check("idol[1] sky", idol.size() > 1 && idol.get(1).getString().contains("sky"),
                idol.size() < 2 ? "missing" : idol.get(1).getString());

        // 3. 普通方块物品不应多出行（对照：独石柱）
        List<Component> plain = tooltip(ACBlocks.MONOLITH_PILLAR.get().asItem(), level);
        check("plain block lines==0", plain.isEmpty(), "" + plain.size());

        // 4. 等级文案：原作 "Tier %s"（无冒号）
        String tier = Component.translatable("tooltip.tiereditem.tier", "Overworld").getString();
        check("tier text", tier.equals("Tier Overworld"), tier);

        // 5. 已存在但曾“只写在代码里”的两条 charm 键能解析
        check("charm amplifier key",
                !Component.translatable("ac.text.amplifier").getString().startsWith("ac.text"),
                Component.translatable("ac.text.amplifier").getString());
        check("charm deity key",
                !Component.translatable("ac.text.deity").getString().startsWith("ac.text"),
                Component.translatable("ac.text.deity").getString());

        log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
    }

    private static List<Component> tooltip(Item item, net.minecraft.world.level.Level level) {
        List<Component> lines = new ArrayList<>();
        ItemStack stack = new ItemStack(item);
        item.appendHoverText(stack, Item.TooltipContext.of(level), lines, TooltipFlag.NORMAL);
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
        System.out.println("[BTIP] " + message);
    }
}
