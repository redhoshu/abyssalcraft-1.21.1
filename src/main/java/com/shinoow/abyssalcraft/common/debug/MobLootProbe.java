package com.shinoow.abyssalcraft.common.debug;

import java.util.LinkedHashSet;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.shinoow.abyssalcraft.AbyssalCraft;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 54 批自检（{@code -Pmoblootprobe=true}）：实体掉落表连通性。
 * <p>
 * 1.21 里生物掉落完全靠 {@code data/<ns>/loot_table/entities/<实体id>.json}，
 * 表名与实体注册 id 一旦对不上就**静默什么都不掉**。这个探针遍历本模组所有 Mob 实体，
 * 检查对应战利品表是否存在、是否为空，并把表里的物品条目打出来供与原作逐条比对。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class MobLootProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.moblootprobe");

    private static int pass;
    private static int fail;

    /** 原作战利品表本身就是空的（或没有表）的实体，不能当作缺陷。 */
    private static final Set<String> KNOWN_EMPTY = Set.of(
            "anti_bat", "anti_player", "shub_offspring", "chagaroth_fist",
            "chagaroth", "jzahar", "sacthoth", "dragon_minion");

    private MobLootProbe() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        MinecraftServer server = event.getServer();
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, server.registryAccess());
        AbyssalCraft.LOGGER.info("[MOBLOOT] ===== 实体掉落表自检 =====");
        int total = 0;
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (!id.getNamespace().equals(AbyssalCraft.MOD_ID)) {
                continue;
            }
            if (!(type.getCategory() != net.minecraft.world.entity.MobCategory.MISC
                    || Mob.class.isAssignableFrom(type.getBaseClass()))) {
                AbyssalCraft.LOGGER.info("[MOBLOOT] skip_misc {}", id.getPath());
                continue;
            }
            total++;
            ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "entities/" + id.getPath()));
            LootTable table = server.reloadableRegistries().getLootTable(key);
            boolean missing = table == LootTable.EMPTY;
            Set<String> items = missing ? Set.of() : collectItems(ops, table);
            AbyssalCraft.LOGGER.info("[MOBLOOT] {} missing={} items={}", id.getPath(), missing, items);
            if (KNOWN_EMPTY.contains(id.getPath())) {
                // 原作这几张表本身就是 {} 或压根没表：anti_bat / anti_player / shub_offspring / chagaroth_fist /
                // chagaroth / jzahar / sacthoth（Boss 奖励在死亡动画里手动掉落）、dragon_minion（原作无表）
                AbyssalCraft.LOGGER.info("[MOBLOOT] [EMPTY_OK] {} 原作即空表", id.getPath());
                continue;
            }
            check(id.getPath(), !missing && !items.isEmpty(), missing ? "表缺失" : "无物品条目");
        }
        AbyssalCraft.LOGGER.info("[MOBLOOT] 实体数={}", total);
        AbyssalCraft.LOGGER.info("[MOBLOOT] [SUMMARY] PASS={} FAIL={}", pass, fail);
        server.halt(false);
    }

    private static Set<String> collectItems(RegistryOps<JsonElement> ops, LootTable table) {
        Set<String> names = new LinkedHashSet<>();
        try {
            JsonObject root = LootTable.DIRECT_CODEC.encodeStart(ops, table).getOrThrow().getAsJsonObject();
            walk(root, names);
        } catch (Exception e) {
            AbyssalCraft.LOGGER.warn("[MOBLOOT] encode_error {}", e.toString());
        }
        return names;
    }

    private static void walk(JsonElement element, Set<String> out) {
        if (element.isJsonArray()) {
            element.getAsJsonArray().forEach(child -> walk(child, out));
        } else if (element.isJsonObject()) {
            JsonObject obj = element.getAsJsonObject();
            if (obj.has("type") && obj.has("name")) {
                String typeStr = obj.get("type").getAsString();
                if (typeStr.endsWith("item") || typeStr.endsWith("loot_table")) {
                    out.add(obj.get("name").getAsString());
                }
            }
            obj.entrySet().forEach(entry -> walk(entry.getValue(), out));
        }
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            pass++;
        } else {
            fail++;
            AbyssalCraft.LOGGER.warn("[MOBLOOT] [FAIL] {} -> {}", name, detail);
        }
    }
}
