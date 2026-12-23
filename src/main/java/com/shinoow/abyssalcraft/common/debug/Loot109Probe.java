package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.registry.ACEntities;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 109 批探针（{@code -Ploot109probe=true}）：战利品表的加载与抽样。
 * <p>
 * 本批把 78 张表逐条按 1.12 原作归一化比对过（见 {@code build/compare_loot.mjs}），
 * 修了 5 张的真偏差（黑羊毛、诅咒书、白染料、旗帜图案颜色、盾牌图案颜色），
 * 并把 1.12 用 meta 表达的多变体（鱼 / 灵魂石板碎片）展开成 1.21 的多条 entry。
 * 这里负责确认改完以后数据包能被正常解析、抽样不抛异常。
 */
@EventBusSubscriber
public final class Loot109Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private Loot109Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.loot109probe")) {
            return;
        }
        try {
            ServerLevel level = event.getServer().overworld();
            var registries = event.getServer().reloadableRegistries();
            var keys = registries.getKeys(Registries.LOOT_TABLE);

            LootParams chestParams = new LootParams.Builder(level)
                    .withParameter(LootContextParams.ORIGIN, Vec3.ZERO)
                    .create(LootContextParamSets.CHEST);

            int tables = 0;
            int chests = 0;
            int entityTables = 0;
            int blockTables = 0;
            for (ResourceLocation id : keys) {
                if (!"abyssalcraft".equals(id.getNamespace())) {
                    continue;
                }
                tables++;
                LootTable table = registries.getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id));
                check("table resolvable: " + id, table != null, "null");
                if (id.getPath().startsWith("chests/")) {
                    chests++;
                    for (int roll = 0; roll < 40; roll++) {
                        List<ItemStack> items = table.getRandomItems(chestParams);
                        for (ItemStack stack : items) {
                            check("sample " + id, !stack.isEmpty(), "empty stack");
                        }
                    }
                } else if (id.getPath().startsWith("entities/")) {
                    entityTables++;
                } else if (id.getPath().startsWith("blocks/")) {
                    blockTables++;
                }
            }

            check("336 tables loaded", tables == 336, String.valueOf(tables));
            check("9 chest tables", chests == 9, String.valueOf(chests));
            check("69 entity tables", entityTables == 69, String.valueOf(entityTables));
            check("258 block tables", blockTables == 258, String.valueOf(blockTables));

            checkVariantTables(level);

            log("===== checked=" + OK[0] + " diff=" + BAD[0] + " tables=" + tables
                    + " chests=" + chests + " entities=" + entityTables + " blocks=" + blockTables + " =====");
        } catch (Throwable t) {
            log("[ERROR] " + t);
            t.printStackTrace();
        }
    }

    /**
     * 变体实体靠覆写 {@code getDefaultLootTable()} 选表：注册名只有一个，
     * 但原作按「名字变体 / 职业 / 体型×皮」分表。这里用真实体核对指向。
     */
    private static void checkVariantTables(ServerLevel level) {
        String[] ghoulTables = {"entities/depths_ghoul", "entities/depths_ghoul_pete",
                "entities/depths_ghoul_wilson", "entities/depths_ghoul_orange"};
        for (int type = 0; type < 4; type++) {
            var ghoul = ACEntities.DEPTHS_GHOUL.get().create(level);
            if (ghoul == null) {
                check("depths_ghoul type " + type + " create", false, "null");
                continue;
            }
            ghoul.setGhoulType(type);
            String actual = ghoul.getLootTable().location().getPath();
            check("depths_ghoul type " + type + " -> " + ghoulTables[type],
                    actual.equals(ghoulTables[type]), actual);
        }

        var boss = ACEntities.DRAGON_BOSS.get().create(level);
        if (boss != null) {
            String actual = boss.getLootTable().location().getPath();
            check("dragon_boss -> entities/asorah", actual.equals("entities/asorah"), actual);
        } else {
            check("dragon_boss create", false, "null");
        }

        var minion = ACEntities.DRAGON_MINION.get().create(level);
        if (minion != null) {
            String actual = minion.getLootTable().location().getPath();
            check("dragon_minion -> entities/spectral_dragon",
                    actual.equals("entities/spectral_dragon"), actual);
        } else {
            check("dragon_minion create", false, "null");
        }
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
        System.out.println("[T109] " + message);
    }
}
