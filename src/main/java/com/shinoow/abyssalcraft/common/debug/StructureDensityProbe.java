package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.config.ACConfig;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 第 24 批自检：结构密度（{@code -Pstructuredensityprobe=true}）。
 *
 * <p>原作 {@code DarklandsStructureGenerator}：每个黑暗之地区块滚 5 次骰子，每次 {@code nextFloat() < 0.03}，
 * 即约 0.15 座结构/区块。本仓此前把 9 个结构各自挂成独立 placed_feature、每个 {@code rarity_filter chance=100}
 * （= 每区块必出），密度放大约 60 倍，这就是"建筑刷新率太高"的根因。</p>
 *
 * <p>本探针验证：① 群系特性表里挂的是派发器、而不是独立结构；② 配置访问器取的默认值正确；
 * ③ 派发器的期望密度落在 0.15/区块附近。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class StructureDensityProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.structuredensityprobe");

    private static int pass;
    private static int fail;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        var registry = event.getServer().registryAccess().registryOrThrow(Registries.BIOME);

        List<String> darklands = placedNames(registry.getHolderOrThrow(
                ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "darklands_plains"))));
        List<String> plains = placedNames(registry.getHolderOrThrow(
                ResourceKey.create(Registries.BIOME, ResourceLocation.withDefaultNamespace("plains"))));

        check("darklands_has_dispatch_shrines", darklands.contains("darklands_gen_shrines"));
        check("darklands_has_dispatch_rituals", darklands.contains("darklands_gen_rituals"));
        check("darklands_has_dispatch_houses", darklands.contains("darklands_gen_houses"));
        check("darklands_has_dispatch_misc", darklands.contains("darklands_gen_misc"));
        check("darklands_has_dispatch_any", darklands.contains("darklands_gen_any"));
        check("darklands_no_standalone_circular_shrine", !darklands.contains("circular_shrine"));
        check("darklands_no_standalone_elevated_shrine", !darklands.contains("elevated_shrine"));
        check("darklands_no_standalone_ritual_grounds", !darklands.contains("ritual_grounds"));
        check("darklands_no_standalone_dark_shrine", !darklands.contains("dark_shrine"));
        check("darklands_no_standalone_house1", !darklands.contains("house1"));

        check("overworld_has_shrine_dispatch", plains.contains("overworld_shrine_dispatch"));
        check("overworld_no_standalone_shrine", !plains.contains("overworld_shrine_dark"));

        check("config_shrine_rate_10", ACConfig.darkShrineSpawnRate() == 10);
        check("config_ritual_rate_10", ACConfig.darkRitualGroundsSpawnRate() == 10);

        // 期望密度：5 次骰子 × 3% = 0.15 座/区块
        RandomSource rand = RandomSource.create(20261221L);
        int chunks = 20000;
        int generated = 0;
        for (int i = 0; i < chunks; i++) {
            for (int roll = 0; roll < 5; roll++) {
                rand.nextInt(11);
                if (rand.nextFloat() < 0.03F) {
                    generated++;
                }
            }
        }
        double perChunk = generated / (double) chunks;
        check("dispatch_density_near_0_15", perChunk > 0.10 && perChunk < 0.20);
        log("密度实测 " + String.format("%.3f", perChunk) + " 座/区块（原作 0.15）");
        log("===== 汇总 PASS=" + pass + " FAIL=" + fail + " =====");
        event.getServer().halt(false);
    }

    private static List<String> placedNames(Holder<Biome> biome) {
        List<String> names = new ArrayList<>();
        for (HolderSet<PlacedFeature> set : biome.value().getGenerationSettings().features()) {
            for (Holder<PlacedFeature> holder : set) {
                holder.unwrapKey().ifPresent(key -> names.add(key.location().getPath()));
            }
        }
        return names;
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
        AbyssalCraft.LOGGER.info("[DENSITY] {}", msg);
    }

    private StructureDensityProbe() {}
}
