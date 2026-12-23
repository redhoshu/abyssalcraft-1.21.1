package com.shinoow.abyssalcraft.common.debug;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.loot.ACLootInject;

import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 29 批自检（{@code -Plootprobe=true}）：核对 8 张原版战利品表的 main 池里是否真的多了原作那几条。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class LootProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.lootprobe");

    private static int pass;
    private static int fail;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, event.getServer().registryAccess());
        Map<String, List<String>> expected = ACLootInject.expected();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String tableId : expected.keySet()) {
            LootTable table = event.getServer().reloadableRegistries()
                    .getLootTable(ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
                            ResourceLocation.parse(tableId)));
            int injected = countInjected(ops, table);
            counts.put(tableId, injected);
            check(tableId + "(" + injected + "/" + expected.get(tableId).size() + ")",
                    injected == expected.get(tableId).size());
        }
        log("===== 汇总 PASS=" + pass + " FAIL=" + fail + " =====");
        event.getServer().halt(false);
    }

    /** 数 main 池里名字以 abyssalcraft: 开头的 item 条目。 */
    private static int countInjected(RegistryOps<JsonElement> ops, LootTable table) {
        try {
            JsonObject root = LootTable.DIRECT_CODEC.encodeStart(ops, table).getOrThrow().getAsJsonObject();
            if (!root.has("pools")) {
                return 0;
            }
            for (JsonElement element : root.getAsJsonArray("pools")) {
                JsonObject pool = element.getAsJsonObject();
                if (!"main".equals(GsonHelper.getAsString(pool, "name", ""))) {
                    continue;
                }
                int n = 0;
                if (pool.has("entries")) {
                    for (JsonElement entryElement : pool.getAsJsonArray("entries")) {
                        String name = GsonHelper.getAsString(entryElement.getAsJsonObject(), "name", "");
                        if (name.startsWith("abyssalcraft:")) {
                            n++;
                        }
                    }
                }
                return n;
            }
        } catch (Exception e) {
            log("[FAIL] encode_error " + e);
        }
        return 0;
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            pass++;
            log("[PASS] " + name);
        } else {
            fail++;
            log("[FAIL] " + name);
        }
    }

    private static void log(String msg) {
        AbyssalCraft.LOGGER.info("[LOOT] {}", msg);
    }

    private LootProbe() {}
}
