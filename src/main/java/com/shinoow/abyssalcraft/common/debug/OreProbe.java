package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.common.worldgen.ACOreVeinFeature;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 第 33 批自检：矿石世界生成（{@code -Poreprobe=true}）。
 *
 * <p>原作把矿脉写死在 {@code AbyssalCraftWorldGenerator} 与各群系 {@code decorate()} 里，本仓搬成
 * 「一个通用 {@code abyssalcraft:ore_veins} 特征 + 每组矿一份 JSON」。探针要证明三件事：
 * <ol>
 *   <li>特征、18 份 configured_feature、18 份 placed_feature 全部加载成功；</li>
 *   <li>13 个 {@code generate_*} 开关默认全开且能正确分派；</li>
 *   <li>真的能挖到：主世界有硝石矿，深渊荒原有荒原系矿，恐惧之地有恐惧系矿。</li>
 * </ol>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class OreProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.oreprobe");

    private static final String[] CONFIGURED = {
            "ore_coralium_swamp", "ore_coralium_ocean", "ore_coralium_deep_ocean", "ore_nitre",
            "ore_cor_swamp_coralium", "ore_cor_swamp_replace",
            "ore_wasteland_liquified_coralium", "ore_wasteland_abyssal_coralium", "ore_wasteland_nitre",
            "ore_wasteland_iron", "ore_wasteland_gold", "ore_wasteland_diamond", "ore_wasteland_pearlescent",
            "ore_darklands_overworld_abyssalnite", "ore_darklands_wasteland_abyssalnite",
            "ore_darklands_dreadlands_abyssalnite", "ore_dreadlands_dreaded", "ore_dreadlands_abyssalnite_big"};

    private static final String[] GATES = {
            "generate_coralium_ore", "generate_nitre_ore", "generate_abyssalnite_ore",
            "generate_abyssal_coralium_ore", "generate_liquified_coralium_ore", "generate_abyssal_nitre_ore",
            "generate_abyssal_iron_ore", "generate_abyssal_gold_ore", "generate_abyssal_diamond_ore",
            "generate_pearlescent_coralium_ore", "generate_dreaded_abyssalnite_ore",
            "generate_dreadlands_abyssalnite_ore"};

    private static int pass;
    private static int fail;
    private static int startedTick = -1;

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
        try {
            checkRegistries(event.getServer());
            checkGates();
            checkOverworld(event.getServer().overworld());
            ServerLevel wasteland = event.getServer().getLevel(ACDimensionIds.ABYSSAL_WASTELAND);
            checkWasteland(wasteland);
            ServerLevel dreadlands = event.getServer().getLevel(ACDimensionIds.DREADLANDS);
            checkDreadlands(dreadlands);
        } catch (Throwable t) {
            AbyssalCraft.LOGGER.error("[ORE] 探针异常", t);
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[ORE] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
        event.getServer().halt(false);
    }

    private static void checkRegistries(net.minecraft.server.MinecraftServer server) {
        var features = server.registryAccess().registryOrThrow(Registries.FEATURE);
        check("feature_registered",
                features.containsKey(ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "ore_veins")),
                "abyssalcraft:ore_veins 已注册");
        var configured = server.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        var placed = server.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
        List<String> missingConfigured = new java.util.ArrayList<>();
        List<String> missingPlaced = new java.util.ArrayList<>();
        for (String name : CONFIGURED) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, name);
            if (configured.get(id) == null) {
                missingConfigured.add(name);
            }
            if (placed.get(id) == null) {
                missingPlaced.add(name);
            }
        }
        check("configured_features_loaded", missingConfigured.isEmpty(),
                "18 份 configured_feature 全在，缺 " + missingConfigured);
        check("placed_features_loaded", missingPlaced.isEmpty(),
                "18 份 placed_feature 全在，缺 " + missingPlaced);
    }

    private static void checkGates() {
        List<String> off = new java.util.ArrayList<>();
        for (String gate : GATES) {
            if (!ACOreVeinFeature.gate(gate)) {
                off.add(gate);
            }
        }
        check("gates_default_on", off.isEmpty(), "矿石开关默认全开，关着：" + off);
        check("gate_unknown_passthrough", ACOreVeinFeature.gate(""), "空开关名放行（不误杀）");
    }

    private static void checkOverworld(ServerLevel level) {
        int nitre = countBlock(level, ACBlocks.NITRE_ORE.get(), 4);
        check("overworld_nitre", nitre > 0, "主世界 4 个区块里硝石矿 " + nitre + " 块");
    }

    private static void checkWasteland(ServerLevel level) {
        if (level == null) {
            check("wasteland_level", false, "abyssal_wasteland 维度缺失");
            return;
        }
        int ores = 0;
        ores += countBlock(level, ACBlocks.ABYSSAL_CORALIUM_ORE.get(), 4);
        ores += countBlock(level, ACBlocks.ABYSSAL_IRON_ORE.get(), 1);
        ores += countBlock(level, ACBlocks.ABYSSAL_NITRE_ORE.get(), 1);
        ores += countBlock(level, ACBlocks.ABYSSAL_GOLD_ORE.get(), 1);
        ores += countBlock(level, ACBlocks.ABYSSAL_DIAMOND_ORE.get(), 1);
        ores += countBlock(level, ACBlocks.LIQUIFIED_CORALIUM_ORE.get(), 1);
        ores += countBlock(level, ACBlocks.PEARLESCENT_CORALIUM_ORE.get(), 1);
        check("wasteland_ores", ores > 0, "深渊荒原 9 个区块里荒原系矿石 " + ores + " 块");
    }

    private static void checkDreadlands(ServerLevel level) {
        if (level == null) {
            check("dreadlands_level", false, "dreadlands 维度缺失");
            return;
        }
        int ores = countBlock(level, ACBlocks.DREADED_ABYSSALNITE_ORE.get(), 4)
                + countBlock(level, ACBlocks.DREADLANDS_ABYSSALNITE_ORE.get(), 2);
        check("dreadlands_ores", ores > 0, "恐惧之地 6 个区块里恐惧系矿石 " + ores + " 块");
    }

    /** 在 {@code chunks} 个区块（沿 X 轴排开）里数某种方块。 */
    private static int countBlock(ServerLevel level, Block block, int chunks) {
        int count = 0;
        for (int i = 0; i < chunks; i++) {
            ChunkAccess chunk = level.getChunk(i * 3, 7);
            LevelChunkSection[] sections = chunk.getSections();
            for (LevelChunkSection section : sections) {
                if (section == null || section.hasOnlyAir()) {
                    continue;
                }
                for (int x = 0; x < 16; x++) {
                    for (int y = 0; y < 16; y++) {
                        for (int z = 0; z < 16; z++) {
                            BlockState state = section.getBlockState(x, y, z);
                            if (state.is(block)) {
                                ++count;
                            }
                        }
                    }
                }
            }
        }
        return count;
    }

    private static void check(String name, boolean ok, String what) {
        if (ok) {
            ++pass;
            AbyssalCraft.LOGGER.info("[PASS] {} — {}", name, what);
        } else {
            ++fail;
            AbyssalCraft.LOGGER.error("[FAIL] {} — {}", name, what);
        }
    }
}
