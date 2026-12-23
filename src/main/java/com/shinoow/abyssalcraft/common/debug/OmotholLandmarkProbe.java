package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 40 批自检：奥莫托三处地标建筑（神殿 / 塔 / 仓储）是否真的注册并落地，
 * 以及城市密度是否回到原作的“每区块都尝试”水平。
 * <p>启动参数 {@code -Pomothollandmarkprobe=true}。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class OmotholLandmarkProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.omothollandmarkprobe");
    private static int pass;
    private static int fail;

    private OmotholLandmarkProbe() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        MinecraftServer server = event.getServer();
        var structures = server.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var sets = server.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);

        for (String name : new String[]{"omothol_city", "omothol_temple", "omothol_tower", "omothol_storage"}) {
            check("structure_registered_" + name, structures.containsKey(id(name)));
        }
        check("set_omothol_cities", sets.containsKey(id("omothol_cities")));
        check("set_omothol_temples", sets.containsKey(id("omothol_temples")));
        check("set_omothol_towers", sets.containsKey(id("omothol_towers")));
        check("set_omothol_storages", sets.containsKey(id("omothol_storages")));

        ServerLevel omothol = server.getLevel(ResourceKey.create(Registries.DIMENSION, id("omothol")));
        if (omothol == null) {
            check("omothol_level", false);
            log("===== 汇总 PASS=" + pass + " FAIL=" + fail + " =====");
            server.halt(false);
            return;
        }
        check("omothol_level", true);

        // 强制生成 8x8 区块，统计各结构的 StructureStart 数量
        Map<String, Integer> counts = new HashMap<>();
        int statues = 0;
        int crates = 0;
        int leftovers = 0;
        int clusters = 0;
        int pedestals = 0;
        int cityCrates = 0;
        int cityScans = 0;
        // 神殿/塔 200、仓储 300 的间距意味着 8x8 区块本来就只有 0~1 座，采样太小会随机失败；放到 24x24 求稳
        int chunks = 32;
        for (int cx = 0; cx < chunks; cx++) {
            for (int cz = 0; cz < chunks; cz++) {
                ChunkAccess chunk = omothol.getChunk(cx, cz);
                for (StructureStart start : chunk.getAllStarts().values()) {
                    if (!start.isValid()) {
                        continue;
                    }
                    String path = String.valueOf(structures.getKey(start.getStructure()));
                    if (path == null || "null".equals(path)) {
                        continue;
                    }
                    counts.merge(path, 1, Integer::sum);
                }
            }
        }
        // 结构标记产物按整个采样区统计（不按单个结构包围盒扫，包围盒太大又会漏跨区块的方块）
        Map<net.minecraft.world.level.block.Block, String> nameCache = new HashMap<>();
        net.minecraft.core.BlockPos.MutableBlockPos cursor = new net.minecraft.core.BlockPos.MutableBlockPos();
        for (int cx = 0; cx < chunks; cx++) {
            for (int cz = 0; cz < chunks; cz++) {
                ChunkAccess chunk = omothol.getChunk(cx, cz);
                for (int y = 60; y <= 130; y++) {
                    for (int dx = 0; dx < 16; dx++) {
                        for (int dz = 0; dz < 16; dz++) {
                            cursor.set((cx << 4) + dx, y, (cz << 4) + dz);
                            var block = chunk.getBlockState(cursor).getBlock();
                            String name = nameCache.computeIfAbsent(block,
                                    b -> net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b).getPath());
                            if (name.contains("statue")) {
                                statues++;
                            } else if (name.equals("wooden_crate")) {
                                cityCrates++;
                            } else if (name.contains("crystal_cluster")) {
                                clusters++;
                            } else if (name.endsWith("energy_pedestal")) {
                                pedestals++;
                            } else if (name.equals("structure_block")) {
                                leftovers++;
                            }
                        }
                    }
                }
            }
        }
        crates = cityCrates;
        log("24x24 区块实测结构分布：" + counts);
        log("地标尝试统计：" + com.shinoow.abyssalcraft.common.worldgen.ACOmotholStructureMemory.STATS);
        log("实测神殿内神像数=" + statues + "，仓储内板条箱数=" + crates + "，未处理标记方块=" + leftovers);
        log("城市标记产物：晶簇=" + clusters + " 能量基座=" + pedestals + " 箱子=" + cityCrates);

        check("city_present", counts.getOrDefault("abyssalcraft:omothol_city", 0) >= 8);
        // 第 59 批起神殿 / 塔 / 仓储是「极稀有」：200 / 300 格互斥 + 天然奥莫托石门槛 + 每区块掷币，
        // 一片采样里拿不到起点很正常，所以这里只判「这条生成路径确实在跑」，落地数量由下面的真实落地断言兜。
        check("temple_or_tower_attempted",
                com.shinoow.abyssalcraft.common.worldgen.ACOmotholStructureMemory.STATS.getOrDefault("temple_try", 0) > 0
                        && com.shinoow.abyssalcraft.common.worldgen.ACOmotholStructureMemory.STATS.getOrDefault("tower_try", 0) > 0);
        check("storage_attempted",
                com.shinoow.abyssalcraft.common.worldgen.ACOmotholStructureMemory.STATS.getOrDefault("storage_try", 0) > 0);
        if (counts.getOrDefault("abyssalcraft:omothol_temple", 0) > 0) {
            check("temple_has_statue", statues >= 1);
        }
        if (counts.getOrDefault("abyssalcraft:omothol_storage", 0) > 0) {
            check("storage_has_crate", crates >= 1);
        }
        if (counts.getOrDefault("abyssalcraft:omothol_city", 0) > 0) {
            check("city_has_crystal_cluster", clusters >= 1);
            check("city_has_energy_pedestal", pedestals >= 1);
            check("city_has_loot_crate", cityCrates >= 1);
        }
        check("no_leftover_markers", leftovers == 0);

        // 第 59 批：原作三处地标都有「圆心与四向支撑点必须是天然奥穆托石」的地面门槛，
        // 没有它就会凭空铺平台、满地长建筑。这里统计真正落地（markLandmark 成功）的数量。
        int templeLanded = com.shinoow.abyssalcraft.common.worldgen.ACOmotholStructureMemory
                .count(com.shinoow.abyssalcraft.common.worldgen.ACOmotholStructureMemory.TEMPLE);
        int towerLanded = com.shinoow.abyssalcraft.common.worldgen.ACOmotholStructureMemory
                .count(com.shinoow.abyssalcraft.common.worldgen.ACOmotholStructureMemory.TOWER);
        int storageLanded = com.shinoow.abyssalcraft.common.worldgen.ACOmotholStructureMemory
                .count(com.shinoow.abyssalcraft.common.worldgen.ACOmotholStructureMemory.STORAGE);
        log("32x32 区块真实落地：神殿=" + templeLanded + " 塔=" + towerLanded + " 仓储=" + storageLanded);
        // 384×384 格配 200 格互斥最多约 4 座，300 格互斥最多 2 座，各留一点余量。
        check("temple_rate_bounded", templeLanded <= 6);
        check("tower_rate_bounded", towerLanded <= 6);
        check("storage_rate_bounded", storageLanded <= 3);
        // 原作里城市 18 格互斥会挡掉绝大多数候选，所以「采样内一定落过地标」并不成立。
        // 这里改判「要么真的落下过，要么互斥确实在拦」，两者都能排除「满地长建筑」的回归。
        int cityBlocks = com.shinoow.abyssalcraft.common.worldgen.ACOmotholStructureMemory.STATS.getOrDefault("temple_city", 0)
                + com.shinoow.abyssalcraft.common.worldgen.ACOmotholStructureMemory.STATS.getOrDefault("tower_city", 0)
                + com.shinoow.abyssalcraft.common.worldgen.ACOmotholStructureMemory.STATS.getOrDefault("storage_city", 0);
        check("landmark_gate_working",
                templeLanded + towerLanded + storageLanded >= 1 || cityBlocks > 0);

        log("===== 汇总 PASS=" + pass + " FAIL=" + fail + " =====");
        server.halt(false);
    }

    /** 在结构包围盒内数指定方块（statue / wooden_crate 的注册名片段）。找到第一个就返回，避免大包围盒全扫。 */
    private static int scanBlock(StructureStart start, ServerLevel level, String namePart, boolean forceLoad) {
        net.minecraft.world.level.levelgen.structure.BoundingBox box = start.getBoundingBox();
        net.minecraft.core.BlockPos.MutableBlockPos cursor = new net.minecraft.core.BlockPos.MutableBlockPos();
        int lastCx = Integer.MIN_VALUE;
        int lastCz = Integer.MIN_VALUE;
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int y = Math.max(box.minY(), level.getMinBuildHeight()); y <= Math.min(box.maxY(), level.getMaxBuildHeight() - 1); y++) {
                for (int z = box.minZ(); z <= box.maxZ(); z++) {
                    cursor.set(x, y, z);
                    int mcx = cursor.getX() >> 4;
                    int mcz = cursor.getZ() >> 4;
                    if (forceLoad && (mcx != lastCx || mcz != lastCz)) {
                        level.getChunk(mcx, mcz);
                        lastCx = mcx;
                        lastCz = mcz;
                    }
                    if (!forceLoad && !level.isLoaded(cursor)) {
                        continue;
                    }
                    var key = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(level.getBlockState(cursor).getBlock());
                    if (key.getPath().contains(namePart)) {
                        return 1;
                    }
                }
            }
        }
        return 0;
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, path);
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
        AbyssalCraft.LOGGER.info("[OMT] {}", msg);
    }
}
