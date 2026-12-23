package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.worldgen.ACOmotholStructureMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 44 批自检：奥莫托城市坐标表（神殿 / 塔的「离城市 200 格」互斥依据）。
 */
@EventBusSubscriber(modid = "abyssalcraft")
public final class OmotholMutexProbe {

    private static int pass;
    private static int fail;

    private OmotholMutexProbe() {
    }

    private static void expect(String name, boolean ok, String detail) {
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
        if (!Boolean.getBoolean("abyssalcraft.mutexprobe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        System.out.println("[MUTEX] ===== 第 44 批：奥莫托城市 200 格互斥 =====");

        // 空表时任何地方都算「没有城市」
        expect("empty_memory_allows_placement",
                !ACOmotholStructureMemory.cityWithin(new BlockPos(1_000_000, 64, 1_000_000), 200), "");

        BlockPos city = new BlockPos(1_000_096, 64, 999_840);
        ACOmotholStructureMemory.markCity(city);
        expect("city_within_200_blocked",
                ACOmotholStructureMemory.cityWithin(city.offset(120, 0, 40), 200),
                "dist≈" + Math.round(Math.sqrt(120 * 120 + 40 * 40)));
        expect("city_beyond_200_allowed",
                !ACOmotholStructureMemory.cityWithin(city.offset(240, 0, 0), 200), "dist=240");
        expect("city_edges_at_200", ACOmotholStructureMemory.cityWithin(city.offset(200, 0, 0), 200)
                        || ACOmotholStructureMemory.cityWithin(city.offset(199, 0, 0), 200), "");

        // 同一坐标重复登记不应影响判定
        ACOmotholStructureMemory.markCity(city);
        expect("duplicate_mark_still_blocked",
                ACOmotholStructureMemory.cityWithin(city, 200), "");

        System.out.println("[SUMMARY] PASS=" + pass + " FAIL=" + fail);
        System.out.println("[MUTEX] ===== 结束 =====");
        server.halt(false);
    }
}
