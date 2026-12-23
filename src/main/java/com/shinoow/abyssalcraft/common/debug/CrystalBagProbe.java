package com.shinoow.abyssalcraft.common.debug;

import com.mojang.authlib.GameProfile;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.menu.ItemContainerMenu;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 水晶袋槽位过滤自检（{@code -Pcrystalbagprobe=true}）。
 *
 * <p>原作 {@code ContainerCrystalBag} 的槽是 {@code SlotCrystal}，{@code isItemValid} 走
 * {@code APIUtils#isCrystal}，所以袋子里只能放晶体；袋子本身、石头、钻石一概进不去。
 * 这条探针就是给这条限制做回归：既验判定函数，也验真实菜单槽位的 {@code mayPlace}。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class CrystalBagProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.crystalbagprobe");

    private static int startedTick = -1;
    private static int pass;
    private static int fail;

    private CrystalBagProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        startedTick = event.getServer().getTickCount();
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        if (event.getServer().getTickCount() - startedTick < 40) {
            return;
        }
        startedTick = -1;
        ServerLevel level = event.getServer().overworld();
        FakePlayer player = new FakePlayer(level, new GameProfile(
                UUID.nameUUIDFromBytes("ac-crystalbag-probe".getBytes()), "CrystalBagProbe"));

        // 1. 判定函数本身：晶体三种形态 + 晶体簇方块都算，袋子本身/杂项都不算
        ItemStack crystal = new ItemStack(ACItems.CRYSTAL_ITEMS.get(0).get());          // iron_crystal
        ItemStack shard = new ItemStack(ACItems.CRYSTAL_ITEMS.get(1).get());            // iron_crystal_shard
        ItemStack fragment = new ItemStack(ACItems.CRYSTAL_ITEMS.get(2).get());         // iron_crystal_fragment
        ItemStack clusterBlock = new ItemStack(ACBlocks.CRYSTAL_CLUSTERS.get(0).get().asItem());
        ItemStack bag = new ItemStack(ACItems.CRYSTAL_BAG.get());
        ItemStack dirt = new ItemStack(Items.DIRT);

        check("is_crystal", ACItems.isCrystal(crystal), "iron_crystal");
        check("is_crystal_shard", ACItems.isCrystal(shard), "iron_crystal_shard");
        check("is_crystal_fragment", ACItems.isCrystal(fragment), "iron_crystal_fragment");
        check("is_crystal_cluster_block", ACItems.isCrystal(clusterBlock), "iron_crystal_cluster");
        check("not_crystal_bag", !ACItems.isCrystal(bag), "crystal_bag 不该被当成晶体");
        check("not_crystal_dirt", !ACItems.isCrystal(dirt), "dirt");
        check("not_crystal_empty", !ACItems.isCrystal(ItemStack.EMPTY), "空栈");

        // 2. 真实菜单：把袋子拿在主手，逐个槽位试放置
        player.setItemInHand(InteractionHand.MAIN_HAND, bag);
        ItemContainerMenu menu = new ItemContainerMenu(0, player.getInventory(), InteractionHand.MAIN_HAND);
        int containerSlots = ACItems.CRYSTAL_BAG.get().slotCount();
        var slot = menu.slots.get(0);
        check("slot_accepts_crystal", slot.mayPlace(new ItemStack(ACItems.CRYSTAL_ITEMS.get(0).get())), "slot0");
        check("slot_rejects_bag", !slot.mayPlace(new ItemStack(ACItems.CRYSTAL_BAG.get())), "slot0 拒绝水晶袋");
        check("slot_rejects_dirt", !slot.mayPlace(new ItemStack(Items.DIRT)), "slot0 拒绝泥土");
        check("slot_count", containerSlots == 36, "槽位数=" + containerSlots);
        check("slot_allows_empty", slot.mayPlace(ItemStack.EMPTY), "空栈仍允许（等同清空）");

        AbyssalCraft.LOGGER.info("[CRYSTALBAG] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
        event.getServer().halt(false);
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            ++pass;
        } else {
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[CRYSTALBAG] {} {} {}", name, ok ? "PASS" : "FAIL", detail);
    }
}
