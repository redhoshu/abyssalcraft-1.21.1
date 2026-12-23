package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.worldgen.ACStructureSpacingRegistry;
import com.shinoow.abyssalcraft.config.ACConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 25 批自检：结构最小间距（{@code -Pstructurespacingprobe=true}）。
 *
 * <p>原作 {@code StructureGraveyard#tooClose} / {@code StructureShoggothPit#tooClose}：
 * 同类结构 3D 距离小于 {@code graveyardGenerationDistance}（默认 150）/
 * {@code shoggothLairGenerationDistance}（默认 100）就放弃生成。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class StructureSpacingProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.structurespacingprobe");

    private static int pass;
    private static int fail;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        ServerLevel level = event.getServer().overworld();
        ACStructureSpacingRegistry.clear();

        check("config_graveyard_distance_150", ACConfig.graveyardGenerationDistance() == 150);
        check("config_graveyard_chance_50", ACConfig.graveyardGenerationChance() == 50);
        check("config_shoggoth_distance_100", ACConfig.shoggothLairGenerationDistance() == 100);

        BlockPos origin = new BlockPos(0, 64, 0);
        check("empty_no_conflict", !ACStructureSpacingRegistry.tooClose(level,
                ACStructureSpacingRegistry.Kind.GRAVEYARD, origin, 150));

        ACStructureSpacingRegistry.remember(level, ACStructureSpacingRegistry.Kind.GRAVEYARD, origin);
        check("same_point_conflict", ACStructureSpacingRegistry.tooClose(level,
                ACStructureSpacingRegistry.Kind.GRAVEYARD, origin, 150));
        check("dist_100_conflict", ACStructureSpacingRegistry.tooClose(level,
                ACStructureSpacingRegistry.Kind.GRAVEYARD, origin.offset(100, 0, 0), 150));
        check("dist_149_conflict", ACStructureSpacingRegistry.tooClose(level,
                ACStructureSpacingRegistry.Kind.GRAVEYARD, origin.offset(0, 0, 149), 150));
        check("dist_151_ok", !ACStructureSpacingRegistry.tooClose(level,
                ACStructureSpacingRegistry.Kind.GRAVEYARD, origin.offset(0, 0, 151), 150));
        check("dist_200_ok", !ACStructureSpacingRegistry.tooClose(level,
                ACStructureSpacingRegistry.Kind.GRAVEYARD, origin.offset(200, 0, 0), 150));

        check("other_kind_independent", !ACStructureSpacingRegistry.tooClose(level,
                ACStructureSpacingRegistry.Kind.SHOGGOTH_LAIR, origin, 100));

        ACStructureSpacingRegistry.remember(level, ACStructureSpacingRegistry.Kind.SHOGGOTH_LAIR, origin);
        check("shoggoth_dist_99_conflict", ACStructureSpacingRegistry.tooClose(level,
                ACStructureSpacingRegistry.Kind.SHOGGOTH_LAIR, origin.offset(99, 0, 0), 100));
        check("shoggoth_dist_101_ok", !ACStructureSpacingRegistry.tooClose(level,
                ACStructureSpacingRegistry.Kind.SHOGGOTH_LAIR, origin.offset(101, 0, 0), 100));

        check("graveyard_count_1", ACStructureSpacingRegistry.count(level,
                ACStructureSpacingRegistry.Kind.GRAVEYARD) == 1);

        log("===== 汇总 PASS=" + pass + " FAIL=" + fail + " =====");
        event.getServer().halt(false);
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
        AbyssalCraft.LOGGER.info("[SPACING] {}", msg);
    }

    private StructureSpacingProbe() {}
}
