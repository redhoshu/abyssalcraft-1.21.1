package com.shinoow.abyssalcraft.common.item;

import com.shinoow.abyssalcraft.api.spell.ScrollType;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.spell.SpellKind;
import com.shinoow.abyssalcraft.registry.ACItems;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 98 批探针（{@code -Pscroll98probe=true}）：卷轴施法的 PE 支付语义。
 * <p>
 * 原作 {@code SpellUtils#hasEnoughPE / drainPE} 的两条硬规则：
 * ①只查「副手 + 快捷栏 0..8」，副手够了就用副手，否则用快捷栏里第一个够的；
 * ②必须**单件容器**本身就 ≥ 需求，不做跨容器拼凑。另外原作不认识创造模式。
 */
@EventBusSubscriber
public final class Scroll98Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};
    private static final String TAG = "[T98] ";

    private Scroll98Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.scroll98probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        FakePlayer player = FakePlayerFactory.getMinecraft(server.overworld());

        holders(player);
        payments(player);
        creative(player);

        System.out.println(TAG + "===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
    }

    // ------------------------------------------------------------ 1. 选容器

    private static void holders(FakePlayer player) {
        // 副手优先：副手与快捷栏都够，取副手
        wipe(player);
        ItemStack off = book(3000);
        setOffhand(player, off);
        player.getInventory().setItem(2, book(3000));
        ItemStack picked = ItemScroll.findPEHolder(player, 2000.0F);
        check("offhand first", picked == off, "picked something else");

        // 副手不够就看快捷栏第一个够的
        wipe(player);
        setOffhand(player, book(100));
        player.getInventory().setItem(1, book(500));
        player.getInventory().setItem(3, book(3000));
        picked = ItemScroll.findPEHolder(player, 2000.0F);
        check("quick bar fallback", !picked.isEmpty(), "nothing picked");
        check("quick bar index 3", ItemStack.isSameItemSameComponents(picked, player.getInventory().getItem(3)),
                "picked another slot");

        // 不拼凑：两件各 600，需求 1000
        wipe(player);
        setOffhand(player, book(600));
        player.getInventory().setItem(0, book(600));
        check("no pooling", ItemScroll.findPEHolder(player, 1000.0F).isEmpty(), "pooled two containers");

        // 需求 0（用于报错文案）时只要有能量就算
        wipe(player);
        setOffhand(player, ItemStack.EMPTY);
        player.getInventory().setItem(4, book(1));
        check("zero need picks any", !ItemScroll.findPEHolder(player, 0.0F).isEmpty(), "nothing picked");
    }

    // ------------------------------------------------------------ 2. canPay

    private static void payments(FakePlayer player) {
        ItemScroll basic = (ItemScroll) ACItems.BASIC_SCROLL.get();
        ItemScroll greater = (ItemScroll) ACItems.GREATER_SCROLL.get();

        wipe(player);
        player.getInventory().setItem(0, book(3000));
        check("basic pays life drain", basic.canPay(player, SpellKind.LIFE_DRAIN), "blocked with 3000 PE");

        wipe(player);
        check("empty inventory blocks", !basic.canPay(player, SpellKind.LIFE_DRAIN), "allowed without PE");

        // 卷轴等级不足：BASIC 卷轴放不了需要 GREATER 的熵
        wipe(player);
        player.getInventory().setItem(0, book(3000));
        check("basic rejects entropy", !basic.canPay(player, SpellKind.ENTROPY), "basic scroll cast greater spell");
        check("greater allows entropy", greater.canPay(player, SpellKind.ENTROPY), "greater scroll rejected");
    }

    // ------------------------------------------------------------ 3. 创造模式不再豁免

    private static void creative(FakePlayer player) {
        wipe(player);
        FakePlayer creative = FakePlayerFactory.getMinecraft(player.serverLevel());
        // FakePlayer 固定为生存模式，用 setGameModeForPlayer 造一个创造态
        creative.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        check("fake player is creative", creative.isCreative(), "mode not applied");

        ItemScroll basic = (ItemScroll) ACItems.BASIC_SCROLL.get();
        check("creative still needs PE", !basic.canPay(creative, SpellKind.LIFE_DRAIN),
                "creative bypassed PE check");

        creative.getInventory().setItem(0, book(1000));
        check("creative pays with PE", basic.canPay(creative, SpellKind.LIFE_DRAIN), "creative blocked with PE");
    }

    // ------------------------------------------------------------ 工具

    private static ItemStack book(float pe) {
        ItemStack stack = new ItemStack(ACItems.NECRONOMICON.get());
        ItemPE.set(stack, pe);
        return stack;
    }

    private static void setOffhand(FakePlayer player, ItemStack stack) {
        player.getInventory().offhand.set(0, stack);
    }

    private static void wipe(FakePlayer player) {
        player.getInventory().offhand.set(0, ItemStack.EMPTY);
        for (int i = 0; i < 9; i++) {
            player.getInventory().setItem(i, ItemStack.EMPTY);
        }
        // 顺手清掉可能残留在其它槽位的杂物
        for (int i = 9; i < player.getInventory().getContainerSize(); i++) {
            player.getInventory().setItem(i, ItemStack.EMPTY);
        }
        if (!player.getMainHandItem().isEmpty() && !(player.getMainHandItem().getItem() == Items.AIR)) {
            player.getInventory().setItem(player.getInventory().selected, ItemStack.EMPTY);
        }
    }

    private static void check(String name, boolean ok, String actual) {
        if (ok) {
            OK[0]++;
        } else {
            BAD[0]++;
            System.out.println(TAG + "[DIFF] " + name + " actual=" + actual);
        }
    }
}
