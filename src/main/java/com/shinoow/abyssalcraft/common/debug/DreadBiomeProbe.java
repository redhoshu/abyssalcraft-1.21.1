package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.util.List;

/**
 * 第 37 批探针：恐惧之地三个子群系（森林 / 山地 / 海洋）是否按原作落地。
 * -P dreadbiomeprobe=true
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class DreadBiomeProbe {
    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.dreadbiomeprobe");
    private static int pass = 0;
    private static int fail = 0;

    private DreadBiomeProbe() {
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            pass++;
            System.out.println("[PASS] " + name + (detail.isEmpty() ? "" : " -> " + detail));
        } else {
            fail++;
            System.out.println("[FAIL] " + name + (detail.isEmpty() ? "" : " -> " + detail));
        }
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        MinecraftServer server = event.getServer();
        System.out.println("=== DREADBIOME PROBE ===");

        var biomes = server.registryAccess().registryOrThrow(Registries.BIOME);
        String[] ids = {"dreadlands", "dreadlands_forest", "dreadlands_mountains", "dreadlands_ocean"};
        for (String id : ids) {
            check("群系存在 " + id,
                    biomes.containsKey(ResourceLocation.parse("abyssalcraft:" + id)), "");
        }

        Biome forest = biomes.get(ResourceLocation.parse("abyssalcraft:dreadlands_forest"));
        Biome mountain = biomes.get(ResourceLocation.parse("abyssalcraft:dreadlands_mountains"));
        Biome ocean = biomes.get(ResourceLocation.parse("abyssalcraft:dreadlands_ocean"));
        Biome base = biomes.get(ResourceLocation.parse("abyssalcraft:dreadlands"));

        List<MobSpawnSettings.SpawnerData> baseMonster = base.getMobSettings().getMobs(MobCategory.MONSTER).unwrap();
        List<MobSpawnSettings.SpawnerData> forestMonster = forest.getMobSettings().getMobs(MobCategory.MONSTER).unwrap();
        List<MobSpawnSettings.SpawnerData> mountainMonster = mountain.getMobSettings().getMobs(MobCategory.MONSTER).unwrap();
        List<MobSpawnSettings.SpawnerData> oceanMonster = ocean.getMobSettings().getMobs(MobCategory.MONSTER).unwrap();

        check("森林 = 基础表 + 5 项", forestMonster.size() == baseMonster.size() + 5,
                "base=" + baseMonster.size() + " forest=" + forestMonster.size());
        check("森林 恶魔四兽各 40(1-3)", has(forestMonster, "demon_pig", 40, 1, 3)
                        && has(forestMonster, "demon_cow", 40, 1, 3)
                        && has(forestMonster, "demon_chicken", 40, 1, 3)
                        && has(forestMonster, "demon_sheep", 40, 1, 3), "");
        check("森林 恐惧孽生追加 50(1-2)", count(forestMonster, "dread_spawn") == 2 && has(forestMonster, "dread_spawn", 50, 1, 2),
                "dread_spawn 条目=" + count(forestMonster, "dread_spawn"));

        check("山地 = 基础表 + 4 项", mountainMonster.size() == baseMonster.size() + 4,
                "base=" + baseMonster.size() + " mountain=" + mountainMonster.size());
        check("山地 恐惧幼体 40(1-3)", has(mountainMonster, "dreadling", 40, 1, 3), "");
        check("山地 恐惧守卫 20(1-2)", has(mountainMonster, "dreadguard", 20, 1, 2), "");
        check("山地 查加罗斯之拳 25(1-2)", has(mountainMonster, "chagaroth_fist", 25, 1, 2), "");
        check("山地 查加罗斯孽生 30(1-2)", has(mountainMonster, "chagaroth_spawn", 30, 1, 2), "");

        int oceanTotal = 0;
        for (MobCategory cat : MobCategory.values()) {
            oceanTotal += ocean.getMobSettings().getMobs(cat).unwrap().size();
        }
        check("海洋群系刷怪表全空", oceanTotal == 0, "total=" + oceanTotal);

        boolean noRain = !forest.getModifiedClimateSettings().hasPrecipitation()
                && !mountain.getModifiedClimateSettings().hasPrecipitation()
                && !ocean.getModifiedClimateSettings().hasPrecipitation();
        check("三个子群系均禁用降水", noRain, "");

        ServerLevel dreadlands = server.getLevel(ACDimensionIds.DREADLANDS);
        if (dreadlands == null) {
            check("恐惧之地维度存在", false, "null");
        } else {
            var possible = dreadlands.getChunkSource().getGenerator().getBiomeSource().possibleBiomes();
            long hit = possible.stream()
                    .filter(h -> h.unwrapKey().map(k -> k.location().getNamespace().equals("abyssalcraft")
                            && k.location().getPath().startsWith("dreadlands")).orElse(false))
                    .count();
            check("恐惧之地维度群系源含 4 个恐惧系群系", hit == 4, "hit=" + hit + " total=" + possible.size());
            // 原作 BiomeProviderDreadlands 的 allowedBiomes 正好 5 项：四个恐惧系 + darklands
            // （本仓 darklands 拆成子群系，用 darklands_plains 顶替），不含珊瑚沼泽等其他维度群系。
            List<String> paths = possible.stream()
                    .map(h -> h.unwrapKey().map(k -> k.location().getPath()).orElse("?")).sorted().toList();
            check("恐惧之地维度群系源 == 5 项", possible.size() == 5, "total=" + possible.size() + " " + paths);
            check("恐惧之地维度无 cor_swamp", !paths.contains("cor_swamp"), paths.toString());
            check("恐惧之地维度含 darklands 系群系", paths.stream().anyMatch(p -> p.startsWith("darklands")), paths.toString());
        }

        ServerLevel darkRealm = server.getLevel(ACDimensionIds.DARK_REALM);
        check("暗黑领域维度群系源仅 1 个（原作 BiomeProviderSingle(dark_realm)）",
                darkRealm != null && darkRealm.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().size() == 1,
                darkRealm == null ? "null"
                        : "size=" + darkRealm.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().size());

        // 实地生成：恐惧之地维度里四大子群系的表层材质与高差是否真的按群系走
        if (dreadlands != null) {
            int grass = 0;
            int muck = 0;
            int dirt = 0;
            int plainTop = 0;
            int mountTop = 0;
            int oceanTop = 0;
            long plainSum = 0;
            long mountSum = 0;
            long oceanSum = 0;
            int plainN = 0;
            int mountN = 0;
            int oceanN = 0;
            java.util.Map<String, Integer> biomeHits = new java.util.HashMap<>();
            for (int cx = 0; cx < 6; cx++) {
                for (int cz = 0; cz < 6; cz++) {
                    if (cx == 0 && cz == 0) {
                        continue;
                    }
                    var chunk = dreadlands.getChunk(cx, cz);
                    for (int lx = 0; lx < 16; lx += 4) {
                        for (int lz = 0; lz < 16; lz += 4) {
                            int wx = cx * 16 + lx;
                            int wz = cz * 16 + lz;
                            // 只看地表本体：从高往低找第一个非空气、非树叶、非原木的方块
                            int wy = -1;
                            var state = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
                            for (int y = 220; y > 1; y--) {
                                var probe = dreadlands.getBlockState(new net.minecraft.core.BlockPos(wx, y, wz));
                                if (probe.isAir() || probe.is(net.minecraft.tags.BlockTags.LEAVES)
                                        || probe.is(net.minecraft.tags.BlockTags.LOGS)) {
                                    continue;
                                }
                                wy = y;
                                state = probe;
                                break;
                            }
                            if (wy < 0) {
                                continue;
                            }
                            String path = dreadlands.getBiome(new net.minecraft.core.BlockPos(wx, wy, wz))
                                    .unwrapKey().map(k -> k.location().getPath()).orElse("?");
                            biomeHits.merge(path, 1, Integer::sum);
                            if (state.is(com.shinoow.abyssalcraft.registry.ACBlocks.DREADLANDS_GRASS.get())) {
                                grass++;
                            } else if (state.is(com.shinoow.abyssalcraft.registry.ACBlocks.DREADLANDS_MUCK.get())) {
                                muck++;
                            } else if (state.is(com.shinoow.abyssalcraft.registry.ACBlocks.DREADLANDS_DIRT.get())) {
                                dirt++;
                            }
                            switch (path) {
                                case "dreadlands" -> {
                                    plainTop = Math.max(plainTop, wy);
                                    plainSum += wy;
                                    plainN++;
                                }
                                case "dreadlands_mountains" -> {
                                    mountTop = Math.max(mountTop, wy);
                                    mountSum += wy;
                                    mountN++;
                                }
                                case "dreadlands_ocean" -> {
                                    oceanTop = Math.max(oceanTop, wy);
                                    oceanSum += wy;
                                    oceanN++;
                                }
                                default -> {
                                }
                            }
                            // 抽样时顺手统计 3 层以下的填充块是不是暗木土
                            var under = dreadlands.getBlockState(new net.minecraft.core.BlockPos(wx, wy - 2, wz));
                            if (under.is(com.shinoow.abyssalcraft.registry.ACBlocks.DREADLANDS_DIRT.get())) {
                                dirt++;
                            }
                        }
                    }
                    if (chunk.getPos().x >= 3 || chunk.getPos().z >= 3) {
                        break;
                    }
                }
            }
            System.out.println("[INFO] 群系取样 " + biomeHits);
            check("实地：森林群系出现暗木草表层", grass > 0, "grass=" + grass);
            check("实地：森林群系地表下是暗木土", dirt > 0, "dirt=" + dirt);
            check("实地：海洋群系出现恐惧淤泥", muck > 0, "muck=" + muck);
            double plainAvg = plainN == 0 ? 0 : (double) plainSum / plainN;
            double mountAvg = mountN == 0 ? 0 : (double) mountSum / mountN;
            double oceanAvg = oceanN == 0 ? 0 : (double) oceanSum / oceanN;
            System.out.println("[INFO] 地表均值 plain=" + String.format(java.util.Locale.ROOT, "%.1f", plainAvg) + "(" + plainN + ")"
                    + " mountain=" + String.format(java.util.Locale.ROOT, "%.1f", mountAvg) + "(" + mountN + ")"
                    + " ocean=" + String.format(java.util.Locale.ROOT, "%.1f", oceanAvg) + "(" + oceanN + ")");
            check("实地：山地比平原高（均值差 > 5）", mountAvg > plainAvg + 5,
                    "plainAvg=" + plainAvg + " mountainAvg=" + mountAvg);
            check("实地：海洋在平原以下（均值差 > 5）", oceanN > 0 && oceanAvg < plainAvg - 5,
                    "oceanAvg=" + oceanAvg + " plainAvg=" + plainAvg);
        }
        boolean placed = server.registryAccess().registryOrThrow(Registries.PLACED_FEATURE)
                .containsKey(ResourceLocation.parse("abyssalcraft:dreadwood_tree_mountains"));
        check("山地稀疏暗木 placed_feature 已注册", placed, "");

        System.out.println("[SUMMARY] DREADBIOME PASS=" + pass + " FAIL=" + fail);
        server.halt(false);
    }

    private static boolean has(List<MobSpawnSettings.SpawnerData> list, String path, int weight, int min, int max) {
        for (MobSpawnSettings.SpawnerData data : list) {
            ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(data.type);
            if (id != null && id.getPath().equals(path) && data.getWeight().asInt() == weight
                    && data.minCount == min && data.maxCount == max) {
                return true;
            }
        }
        return false;
    }

    private static int count(List<MobSpawnSettings.SpawnerData> list, String path) {
        int n = 0;
        for (MobSpawnSettings.SpawnerData data : list) {
            ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(data.type);
            if (id != null && id.getPath().equals(path)) {
                n++;
            }
        }
        return n;
    }
}
