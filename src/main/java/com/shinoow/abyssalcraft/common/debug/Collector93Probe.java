package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.blockentity.PeDeviceBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.SacrificialAltarBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.StatueBlockEntity;
import com.shinoow.abyssalcraft.common.energy.PeNetwork;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 93 批探针（{@code -Pcollector93probe=true}）：原作 {@code IEnergyCollector} 的三种实现
 * —— 能量收集器、能量基座（含 tiered）、献祭祭坛（含 tiered），雕像都要能把 PE 灌进去。
 */
@EventBusSubscriber
public final class Collector93Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};
    private static final BlockPos BASE = new BlockPos(280, 100, 280);

    private Collector93Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.collector93probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();

        // ---------------------------------------------------------- 1. 哪些方块算「收集器」
        clear(level, BASE, 8);
        level.setBlockAndUpdate(BASE.offset(0, 0, 0), ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.offset(2, 0, 0), ACBlocks.ENERGY_PEDESTAL.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.offset(-2, 0, 0), ACBlocks.OVERWORLD_ENERGY_PEDESTAL.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.offset(0, 0, 2), ACBlocks.SACRIFICIAL_ALTAR.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.offset(0, 0, -2),
                ACBlocks.OVERWORLD_SACRIFICIAL_ALTAR.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.offset(2, 0, 2), ACBlocks.PE_RELAY.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.offset(2, 0, -2), ACBlocks.OVERWORLD_ENERGY_CONTAINER.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.offset(-2, 0, 2), ACBlocks.CRYSTALLIZER.get().defaultBlockState());

        check("collector is collector", PeNetwork.isCollector(level, BASE), "expected true");
        check("pedestal is collector", PeNetwork.isCollector(level, BASE.offset(2, 0, 0)), "expected true");
        check("tiered pedestal is collector", PeNetwork.isCollector(level, BASE.offset(-2, 0, 0)), "expected true");
        check("altar is collector", PeNetwork.isCollector(level, BASE.offset(0, 0, 2)), "expected true");
        check("tiered altar is collector", PeNetwork.isCollector(level, BASE.offset(0, 0, -2)), "expected true");
        check("relay is not collector", !PeNetwork.isCollector(level, BASE.offset(2, 0, 2)), "expected false");
        check("container is not collector",
                !PeNetwork.isCollector(level, BASE.offset(2, 0, -2)), "expected false");
        check("crystallizer is not collector",
                !PeNetwork.isCollector(level, BASE.offset(-2, 0, 2)), "expected false");

        // ---------------------------------------------------------- 2. locateCollectors 收录三种
        clear(level, BASE, 8);
        level.setBlockAndUpdate(BASE, ACBlocks.CTHULHU_STATUE.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.offset(3, 0, 0), ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.offset(-3, 0, 0), ACBlocks.ENERGY_PEDESTAL.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.offset(0, 0, 3), ACBlocks.SACRIFICIAL_ALTAR.get().defaultBlockState());
        StatueBlockEntity statue = statueAt(level, BASE);
        if (statue == null) {
            fail("statue missing");
        } else {
            PeNetwork.locateCollectors(level, BASE, statue);
            check("locate keeps 3 kinds", statue.getEnergyCollectors().size() == 3,
                    "" + statue.getEnergyCollectors());
            check("locate contains pedestal", statue.getEnergyCollectors().contains(BASE.offset(-3, 0, 0)),
                    "" + statue.getEnergyCollectors());
            check("locate contains altar", statue.getEnergyCollectors().contains(BASE.offset(0, 0, 3)),
                    "" + statue.getEnergyCollectors());

            // ------------------------------------------------ 3. 真的能灌进基座和祭坛
            PeDeviceBlockEntity pedestal = deviceAt(level, BASE.offset(-3, 0, 0));
            SacrificialAltarBlockEntity altar = altarAt(level, BASE.offset(0, 0, 3));
            PeDeviceBlockEntity collector = deviceAt(level, BASE.offset(3, 0, 0));
            if (pedestal == null || altar == null || collector == null) {
                fail("entities missing: pedestal=" + pedestal + " altar=" + altar + " collector=" + collector);
            } else {
                pedestal.setEnergy(0.0F);
                altar.setEnergy(0.0F);
                collector.setEnergy(0.0F);
                for (int i = 0; i < 2500; i++) {
                    PeNetwork.transferPEToCollectors(level, BASE, statue);
                }
                check("pedestal fed", pedestal.getContainedEnergy() > 0.0F, "" + pedestal.getContainedEnergy());
                // 原作 TileEntitySacrificialAltar#canAcceptPE 返回 false：祭坛的 PE 只由献祭产生，
                // 所以它会被 locateCollectors 收录，但雕像永远灌不进去。
                check("altar refuses PE like original", !altar.canAcceptPE(), "expected false");
                check("altar not fed", altar.getContainedEnergy() < 0.01F, "" + altar.getContainedEnergy());
                check("collector fed", collector.getContainedEnergy() > 0.0F, "" + collector.getContainedEnergy());
            }
        }

        // ---------------------------------------------------------- 4. 相邻判定：基座挨着收集器不算独立
        clear(level, BASE, 8);
        level.setBlockAndUpdate(BASE, ACBlocks.ENERGY_PEDESTAL.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.east(), ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState());
        check("pedestal next to collector not independent",
                !PeNetwork.checkForAdjacentCollectors(level, BASE), "expected false");
        level.setBlockAndUpdate(BASE.east(), ACBlocks.PE_RELAY.get().defaultBlockState());
        check("pedestal next to non-collector independent",
                PeNetwork.checkForAdjacentCollectors(level, BASE), "expected true");

        clear(level, BASE, 8);
        log("===== checked=" + (OK[0] + BAD[0]) + " diff=" + BAD[0] + " =====");
    }

    private static void clear(ServerLevel level, BlockPos center, int r) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dy = -2; dy <= 2; dy++) {
                    BlockPos p = center.offset(dx, dy, dz);
                    level.setBlockAndUpdate(p, dy == -2 ? Blocks.STONE.defaultBlockState()
                            : Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    private static StatueBlockEntity statueAt(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof StatueBlockEntity statue ? statue : null;
    }

    private static PeDeviceBlockEntity deviceAt(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof PeDeviceBlockEntity device ? device : null;
    }

    private static SacrificialAltarBlockEntity altarAt(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof SacrificialAltarBlockEntity altar ? altar : null;
    }

    private static void check(String name, boolean ok, String actual) {
        if (ok) {
            OK[0]++;
        } else {
            BAD[0]++;
            log("[DIFF] " + name + " actual=" + actual);
        }
    }

    private static void fail(String what) {
        BAD[0]++;
        log("[DIFF] " + what);
    }

    private static void log(String message) {
        System.out.println("[T93] " + message);
    }
}
