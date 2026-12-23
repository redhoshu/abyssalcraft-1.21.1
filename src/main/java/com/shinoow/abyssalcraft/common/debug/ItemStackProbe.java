package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 物品堆叠上限核对（{@code -Pstackprobe=true}）。
 *
 * <p>原作用 {@code setMaxStackSize(1)} 的物品共 13 类：解药、水晶袋、骨棒、废弃品、Facebook、
 * 次元笼、死灵之书、书页、经文、法杖、裂魂杖、石板、深渊之眼。其余默认 64。这里把本模组所有
 * 非 64 堆叠的物品全部打出来，便于逐条对照。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class ItemStackProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.stackprobe");
    private static boolean done;

    /** 原作明确 1 堆叠的物品 id（本仓注册名）。 */
    private static final List<String> EXPECT_ONE = List.of(
            "coralium_antidote",
            "dread_antidote",
            "crystal_bag",
            "cudgel",
            "interdimensional_cage",
            "necronomicon",
            "staff_of_rending",
            "stone_tablet",
            "eye_of_the_abyss");

    /** 原作默认 64 堆叠、本仓曾被误设的物品。 */
    private static final List<String> EXPECT_SIXTY_FOUR = List.of(
            "charm",
            "charm_range",
            "cthulhu_charm",
            "spirit_tablet");

    private ItemStackProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED || done) {
            return;
        }
        done = true;
        run();
    }

    private static void run() {
        List<String> one = new ArrayList<>();
        int total = 0;
        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
            if (!key.getNamespace().equals(AbyssalCraft.MOD_ID)) {
                continue;
            }
            total++;
            if (item.getDefaultMaxStackSize() != 64) {
                one.add(key.getPath() + "=" + item.getDefaultMaxStackSize());
            }
        }
        AbyssalCraft.LOGGER.info("[STACK] 本模组物品总数={} 非 64 堆叠={} 个", total, one.size());
        for (String s : one) {
            AbyssalCraft.LOGGER.info("[STACK] {}", s);
        }
        // 逐条核对期望清单
        int miss = 0;
        for (String path : EXPECT_ONE) {
            Item item = BuiltInRegistries.ITEM.get(
                    ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, path));
            if (item == null || item == net.minecraft.world.item.Items.AIR) {
                AbyssalCraft.LOGGER.warn("[STACK] 期望 1 堆叠但物品不存在: {}", path);
                miss++;
                continue;
            }
            int max = item.getDefaultMaxStackSize();
            boolean ok = max == 1;
            if (!ok) {
                miss++;
            }
            AbyssalCraft.LOGGER.info("[STACK] 期望1 {} 实际={} => {}", path, max, ok ? "OK" : "DIFF");
        }
        AbyssalCraft.LOGGER.info("[STACK] ===== 期望清单 {} 项，不符 {} 项 =====", EXPECT_ONE.size(), miss);
        int miss64 = 0;
        for (String path : EXPECT_SIXTY_FOUR) {
            Item item = BuiltInRegistries.ITEM.get(
                    ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, path));
            int max = item.getDefaultMaxStackSize();
            boolean ok = max == 64;
            if (!ok) {
                miss64++;
            }
            AbyssalCraft.LOGGER.info("[STACK] 期望64 {} 实际={} => {}", path, max, ok ? "OK" : "DIFF");
        }
        AbyssalCraft.LOGGER.info("[STACK] ===== 期望64 {} 项，不符 {} 项 =====", EXPECT_SIXTY_FOUR.size(), miss64);
    }
}
