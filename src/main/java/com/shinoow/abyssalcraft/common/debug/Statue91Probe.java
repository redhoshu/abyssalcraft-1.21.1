package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.blockentity.PeDeviceBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.StatueBlockEntity;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.energy.PeDeviceKind;
import com.shinoow.abyssalcraft.common.energy.PeNetwork;
import com.shinoow.abyssalcraft.common.machine.MachineBlockEntity;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 91 批探针（{@code -Pstatue91probe=true}）：雕像 → 收集器供能链路、收集器不再自产、
 * 能量容器 20/tick 双槽并行。
 */
@EventBusSubscriber
public final class Statue91Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};
    private static final BlockPos BASE = new BlockPos(240, 100, 240);

    private Statue91Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.statue91probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();

        // ---------------------------------------------------------- 1. 收集器不再自产
        check("collector generation == 0", PeDeviceKind.COLLECTOR.generation() == 0.0F,
                "" + PeDeviceKind.COLLECTOR.generation());
        check("collector capacity 1000", PeDeviceKind.COLLECTOR.capacity() == 1_000,
                "" + PeDeviceKind.COLLECTOR.capacity());

        clear(level, BASE, 8);
        level.setBlockAndUpdate(BASE, ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState());
        PeDeviceBlockEntity collector = deviceAt(level, BASE);
        if (collector == null) {
            fail("collector entity missing");
        } else {
            BlockState state = level.getBlockState(BASE);
            for (int i = 0; i < 200; i++) {
                PeDeviceBlockEntity.serverTick(level, BASE, state, collector);
            }
            check("collector self-generates nothing after 200 ticks", collector.getContainedEnergy() < 0.01F,
                    "" + collector.getContainedEnergy());
        }

        // ---------------------------------------------------------- 2. locateCollectors 基本范围
        clear(level, BASE, 8);
        level.setBlockAndUpdate(BASE, ACBlocks.CTHULHU_STATUE.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.offset(3, 0, 0), ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.offset(0, 0, 3), ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.offset(-3, 0, -3), ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState());
        // 中心 5×5 竖井内的收集器（|x|<=2 && |z|<=2）必须被跳过
        level.setBlockAndUpdate(BASE.offset(1, 0, 1), ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState());
        StatueBlockEntity statue = statueAt(level, BASE);
        if (statue == null) {
            fail("statue entity missing");
        } else {
            PeNetwork.locateCollectors(level, BASE, statue);
            check("locate found 3 collectors", statue.getEnergyCollectors().size() == 3,
                    "" + statue.getEnergyCollectors().size() + " " + statue.getEnergyCollectors());
            check("center shaft skipped",
                    !statue.getEnergyCollectors().contains(BASE.offset(1, 0, 1)),
                    "" + statue.getEnergyCollectors());
            check("far corner found", statue.getEnergyCollectors().contains(BASE.offset(-3, 0, -3)),
                    "" + statue.getEnergyCollectors());

            // ------------------------------------------------------ 3. 上限 20
            clear(level, BASE, 8);
            level.setBlockAndUpdate(BASE, ACBlocks.CTHULHU_STATUE.get().defaultBlockState());
            List<BlockPos> ring = new ArrayList<>();
            for (int x = -3; x <= 3 && ring.size() < 21; x++) {
                for (int z = -3; z <= 3 && ring.size() < 21; z++) {
                    if (x < -2 || x > 2 || z < -2 || z > 2) {
                        ring.add(BASE.offset(x, 0, z));
                    }
                }
            }
            for (BlockPos p : ring) {
                level.setBlockAndUpdate(p, ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState());
            }
            statue = statueAt(level, BASE);
            if (statue != null) {
                PeNetwork.locateCollectors(level, BASE, statue);
                check("candidate points >= 21", ring.size() >= 21, "" + ring.size());
                check("locate caps at 20", statue.getEnergyCollectors().size() == 20,
                        "" + statue.getEnergyCollectors().size());
            } else {
                fail("statue missing (cap case)");
            }
        }

        // ---------------------------------------------------------- 4. 相邻判定
        clear(level, BASE, 8);
        level.setBlockAndUpdate(BASE, ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.east(), ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState());
        check("adjacent collectors not independent",
                !PeNetwork.checkForAdjacentCollectors(level, BASE), "expected false");
        level.setBlockAndUpdate(BASE.east(), Blocks.AIR.defaultBlockState());
        check("isolated collector independent",
                PeNetwork.checkForAdjacentCollectors(level, BASE), "expected true");

        clear(level, BASE, 8);
        level.setBlockAndUpdate(BASE, ACBlocks.CTHULHU_STATUE.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.east(), ACBlocks.HASTUR_STATUE.get().defaultBlockState());
        check("adjacent manipulators false",
                !PeNetwork.checkForAdjacentManipulators(level, BASE), "expected false");
        level.setBlockAndUpdate(BASE.east(), Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(BASE.above(2), ACBlocks.HASTUR_STATUE.get().defaultBlockState());
        check("manipulator 2 above false",
                !PeNetwork.checkForAdjacentManipulators(level, BASE), "expected false");
        level.setBlockAndUpdate(BASE.above(2), Blocks.AIR.defaultBlockState());
        check("lone manipulator true",
                PeNetwork.checkForAdjacentManipulators(level, BASE), "expected true");

        // ---------------------------------------------------------- 5. transferPEToCollectors 真的灌进去
        clear(level, BASE, 8);
        level.setBlockAndUpdate(BASE, ACBlocks.CTHULHU_STATUE.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.offset(3, 0, 0), ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState());
        statue = statueAt(level, BASE);
        PeDeviceBlockEntity fed = deviceAt(level, BASE.offset(3, 0, 0));
        if (statue != null && fed != null) {
            fed.setEnergy(0.0F);
            PeNetwork.locateCollectors(level, BASE, statue);
            for (int i = 0; i < 2000; i++) {
                PeNetwork.transferPEToCollectors(level, BASE, statue);
            }
            check("collector got fed", fed.getContainedEnergy() > 0.0F, "" + fed.getContainedEnergy());
            check("feed equals quanta multiples",
                    Math.abs(fed.getContainedEnergy() % statue.getEnergyQuanta()) < 0.01F,
                    fed.getContainedEnergy() + " / quanta " + statue.getEnergyQuanta());
            check("tolerance accumulated", statue.getTolerance() > 0, "" + statue.getTolerance());
        } else {
            fail("feed entities missing");
        }

        // ---------------------------------------------------------- 6. 能量容器 20/tick 双槽并行
        clear(level, BASE, 8);
        level.setBlockAndUpdate(BASE, ACBlocks.OVERWORLD_ENERGY_CONTAINER.get().defaultBlockState());
        MachineBlockEntity container = machineAt(level, BASE);
        if (container == null) {
            fail("energy container missing");
        } else {
            ItemStack in = new ItemStack(ACItems.NECRONOMICON.get());
            ItemPE.set(in, 1_000.0F);
            ItemStack out = new ItemStack(ACItems.NECRONOMICON.get());
            ItemPE.set(out, 0.0F);
            container.items().setStackInSlot(0, in);
            container.items().setStackInSlot(1, out);
            container.setEnergy(0.0F);
            BlockState state = level.getBlockState(BASE);
            for (int i = 0; i < 10; i++) {
                MachineBlockEntity.serverTick(level, BASE, state, container);
            }
            ItemStack afterIn = container.items().getStackInSlot(0);
            ItemStack afterOut = container.items().getStackInSlot(1);
            check("container slot0 drained 200 in 10 ticks",
                    Math.abs((1_000.0F - ItemPE.get(afterIn)) - 200.0F) < 0.01F,
                    "" + (1_000.0F - ItemPE.get(afterIn)));
            check("container slot1 charged 200 in 10 ticks",
                    Math.abs(ItemPE.get(afterOut) - 200.0F) < 0.01F, "" + ItemPE.get(afterOut));
            check("container buffer settled back to 0", Math.abs(container.getContainedEnergy()) < 0.01F,
                    "" + container.getContainedEnergy());
        }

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

    private static MachineBlockEntity machineAt(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof MachineBlockEntity machine ? machine : null;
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
        System.out.println("[T91] " + message);
    }
}
