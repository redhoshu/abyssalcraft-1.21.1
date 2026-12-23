package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.api.energy.IEnergyContainer;
import com.shinoow.abyssalcraft.common.block.PeDeviceBlock;
import com.shinoow.abyssalcraft.common.block.PeRelayBlock;
import com.shinoow.abyssalcraft.common.blockentity.PeDeviceBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.PeRelayBlockEntity;
import com.shinoow.abyssalcraft.common.energy.PeNetwork;
import com.shinoow.abyssalcraft.common.machine.MachineBlockEntity;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 90 批探针（{@code -Prelay90probe=true}）：能量中继器的定向收 / 发语义。
 */
@EventBusSubscriber
public final class Relay90Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};
    private static final BlockPos BASE = new BlockPos(220, 100, 220);

    private Relay90Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.relay90probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();

        // ---------------------------------------------------------------- state definition
        Block relayBlock = ACBlocks.PE_RELAY.get();
        BlockState def = relayBlock.defaultBlockState();
        check("pe_relay has FACING", def.hasProperty(PeRelayBlock.FACING), "" + def.getProperties());
        check("pe_relay 6 states", relayBlock.getStateDefinition().getPossibleStates().size() == 6,
                "" + relayBlock.getStateDefinition().getPossibleStates().size());
        check("pe_relay default north", def.getValue(PeRelayBlock.FACING) == Direction.NORTH,
                "" + def.getValue(PeRelayBlock.FACING));
        BlockState cycled = def;
        for (int i = 0; i < 6; i++) {
            cycled = cycled.cycle(PeRelayBlock.FACING);
        }
        check("cycle6 back to north", cycled.getValue(PeRelayBlock.FACING) == Direction.NORTH,
                "" + cycled.getValue(PeRelayBlock.FACING));

        for (Object[] row : new Object[][]{
                {"overworld_energy_relay", ACBlocks.OVERWORLD_ENERGY_RELAY.get()},
                {"abyssal_wasteland_energy_relay", ACBlocks.ABYSSAL_WASTELAND_ENERGY_RELAY.get()},
                {"dreadlands_energy_relay", ACBlocks.DREADLANDS_ENERGY_RELAY.get()},
                {"omothol_energy_relay", ACBlocks.OMOTHOL_ENERGY_RELAY.get()}}) {
            String name = (String) row[0];
            Block block = (Block) row[1];
            check(name + " has FACING", block.defaultBlockState().hasProperty(PeDeviceBlock.FACING),
                    "" + block.defaultBlockState().getProperties());
            check(name + " 6 states", block.getStateDefinition().getPossibleStates().size() == 6,
                    "" + block.getStateDefinition().getPossibleStates().size());
        }
        check("energy_pedestal no FACING",
                !ACBlocks.ENERGY_PEDESTAL.get().defaultBlockState().hasProperty(PeDeviceBlock.FACING), "");
        check("energy_collector no FACING",
                !ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState().hasProperty(PeDeviceBlock.FACING), "");

        // ---------------------------------------------------------------- quanta
        float[] drains = {10.0F, 20.0F, 30.0F, 40.0F, 50.0F};
        float[] transfers = {20.0F, 30.0F, 40.0F, 50.0F, 60.0F};
        for (int tier = 0; tier <= 4; tier++) {
            check("drain tier" + tier, Math.abs(PeDeviceBlockEntity.drainQuanta(tier) - drains[tier]) < 0.01F,
                    "" + PeDeviceBlockEntity.drainQuanta(tier));
            check("transfer tier" + tier, Math.abs(PeDeviceBlockEntity.transferQuanta(tier) - transfers[tier]) < 0.01F,
                    "" + PeDeviceBlockEntity.transferQuanta(tier));
        }

        // ---------------------------------------------------------------- A: suck from back, push to front
        // 两段分开测：先只测"背面抽"，再只测"正面推"。混在一起时 ticksExisted 的随机初值会让
        // %40 落在第 1 个还是第 2 个 %20 上，推出去的总量会在 30/40 之间浮动（不是 bug）。
        clear(level, BASE, 7);
        placeRelay(level, BASE, Direction.EAST);
        level.setBlockAndUpdate(BASE.west(), ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState());

        MachineBlockEntity container = null;
        PeRelayBlockEntity relay = relayAt(level, BASE);
        PeDeviceBlockEntity collector = deviceAt(level, BASE.west());
        check("A entities", relay != null && collector != null, relay + "/" + collector);
        if (relay != null && collector != null) {
            collector.setEnergy(500.0F);
            IEnergyContainer west = PeNetwork.getContainer(level, BASE, Direction.WEST, 1);
            log("A pre collector=" + collector.getContainedEnergy() + "/" + collector.getMaxEnergy()
                    + " relay=" + relay.getContainedEnergy() + "/" + relay.getMaxEnergy()
                    + " westContainer=" + (west == null ? "null" : west.getClass().getSimpleName())
                    + " westIsCollector=" + (west == collector));
            BlockState state = level.getBlockState(BASE);
            for (int i = 0; i < 80; i++) {
                PeRelayBlockEntity.serverTick(level, BASE, state, relay);
            }
            log("A post collector=" + collector.getContainedEnergy() + " relay=" + relay.getContainedEnergy());
            check("A back sucked 40", Math.abs((500.0F - collector.getContainedEnergy()) - 40.0F) < 0.01F,
                    "" + (500.0F - collector.getContainedEnergy()));
            check("A relay holds 40", Math.abs(relay.getContainedEnergy() - 40.0F) < 0.01F,
                    "" + relay.getContainedEnergy());

            // 正面推：撤掉背面源，手动给 40，前面 2 格放容器 → 两次 %40 正好推完 40
            level.setBlockAndUpdate(BASE.west(), Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(BASE.east(2), ACBlocks.OVERWORLD_ENERGY_CONTAINER.get().defaultBlockState());
            container = machineAt(level, BASE.east(2));
            if (container != null) {
                relay.setEnergy(40.0F);
                container.setEnergy(0.0F);
                for (int i = 0; i < 80; i++) {
                    PeRelayBlockEntity.serverTick(level, BASE, state, relay);
                }
                check("A front pushed 40", Math.abs(container.getContainedEnergy() - 40.0F) < 0.01F,
                        "" + container.getContainedEnergy());
                check("A relay empty", relay.getContainedEnergy() < 0.01F, "" + relay.getContainedEnergy());
            } else {
                fail("A container missing");
            }
        }

        // ---------------------------------------------------------------- B: source in front is not sucked
        clear(level, BASE, 7);
        placeRelay(level, BASE, Direction.EAST);
        level.setBlockAndUpdate(BASE.east(), ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState());
        relay = relayAt(level, BASE);
        collector = deviceAt(level, BASE.east());
        if (relay != null && collector != null) {
            collector.setEnergy(500.0F);
            BlockState state = level.getBlockState(BASE);
            for (int i = 0; i < 80; i++) {
                PeRelayBlockEntity.serverTick(level, BASE, state, relay);
            }
            check("B front source not sucked", relay.getContainedEnergy() < 0.01F, "" + relay.getContainedEnergy());
        } else {
            fail("B entities missing");
        }

        // ---------------------------------------------------------------- C: range 4 vs 5
        clear(level, BASE, 7);
        placeRelay(level, BASE, Direction.EAST);
        level.setBlockAndUpdate(BASE.east(5), ACBlocks.OVERWORLD_ENERGY_CONTAINER.get().defaultBlockState());
        relay = relayAt(level, BASE);
        container = machineAt(level, BASE.east(5));
        if (relay != null && container != null) {
            relay.setEnergy(100.0F);
            BlockState state = level.getBlockState(BASE);
            for (int i = 0; i < 80; i++) {
                PeRelayBlockEntity.serverTick(level, BASE, state, relay);
            }
            check("C out of range not pushed", container.getContainedEnergy() < 0.01F,
                    "" + container.getContainedEnergy());
            check("C relay still 100", Math.abs(relay.getContainedEnergy() - 100.0F) < 0.01F,
                    "" + relay.getContainedEnergy());

            level.setBlockAndUpdate(BASE.east(5), Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(BASE.east(4), ACBlocks.OVERWORLD_ENERGY_CONTAINER.get().defaultBlockState());
            MachineBlockEntity near = machineAt(level, BASE.east(4));
            if (near != null) {
                near.setEnergy(0.0F);
                for (int i = 0; i < 80; i++) {
                    PeRelayBlockEntity.serverTick(level, BASE, state, relay);
                }
                check("C in range pushed 40", Math.abs(near.getContainedEnergy() - 40.0F) < 0.01F,
                        "" + near.getContainedEnergy());
            } else {
                fail("C near container missing");
            }
        } else {
            fail("C entities missing");
        }

        // ---------------------------------------------------------------- D: stone blocks the line
        clear(level, BASE, 7);
        placeRelay(level, BASE, Direction.EAST);
        level.setBlockAndUpdate(BASE.east(1), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(BASE.east(2), ACBlocks.OVERWORLD_ENERGY_CONTAINER.get().defaultBlockState());
        relay = relayAt(level, BASE);
        container = machineAt(level, BASE.east(2));
        if (relay != null && container != null) {
            relay.setEnergy(100.0F);
            BlockState state = level.getBlockState(BASE);
            for (int i = 0; i < 80; i++) {
                PeRelayBlockEntity.serverTick(level, BASE, state, relay);
            }
            check("D stone blocks", container.getContainedEnergy() < 0.01F, "" + container.getContainedEnergy());
            check("D relay keeps 100", Math.abs(relay.getContainedEnergy() - 100.0F) < 0.01F,
                    "" + relay.getContainedEnergy());
        } else {
            fail("D entities missing");
        }

        // ---------------------------------------------------------------- E: redstone stops everything
        clear(level, BASE, 7);
        placeRelay(level, BASE, Direction.EAST);
        level.setBlockAndUpdate(BASE.above(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        level.setBlockAndUpdate(BASE.east(2), ACBlocks.OVERWORLD_ENERGY_CONTAINER.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.west(), ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState());
        relay = relayAt(level, BASE);
        container = machineAt(level, BASE.east(2));
        collector = deviceAt(level, BASE.west());
        if (relay != null && container != null && collector != null) {
            relay.setEnergy(100.0F);
            collector.setEnergy(500.0F);
            BlockState state = level.getBlockState(BASE);
            for (int i = 0; i < 80; i++) {
                PeRelayBlockEntity.serverTick(level, BASE, state, relay);
            }
            check("E powered no push", container.getContainedEnergy() < 0.01F, "" + container.getContainedEnergy());
            check("E powered no suck", Math.abs(collector.getContainedEnergy() - 500.0F) < 0.01F,
                    "" + collector.getContainedEnergy());
            check("E powered relay still", Math.abs(relay.getContainedEnergy() - 100.0F) < 0.01F,
                    "" + relay.getContainedEnergy());
        } else {
            fail("E entities missing");
        }

        // ---------------------------------------------------------------- F: UP sucks below, pushes above
        clear(level, BASE, 7);
        placeRelay(level, BASE, Direction.UP);
        level.setBlockAndUpdate(BASE.below(), ACBlocks.ENERGY_COLLECTOR.get().defaultBlockState());
        relay = relayAt(level, BASE);
        collector = deviceAt(level, BASE.below());
        if (relay != null && collector != null) {
            collector.setEnergy(500.0F);
            BlockState state = level.getBlockState(BASE);
            for (int i = 0; i < 80; i++) {
                PeRelayBlockEntity.serverTick(level, BASE, state, relay);
            }
            check("F up sucked 40 from below", Math.abs((500.0F - collector.getContainedEnergy()) - 40.0F) < 0.01F,
                    "" + (500.0F - collector.getContainedEnergy()));

            level.setBlockAndUpdate(BASE.below(), Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(BASE.above(2), ACBlocks.OVERWORLD_ENERGY_CONTAINER.get().defaultBlockState());
            container = machineAt(level, BASE.above(2));
            if (container != null) {
                relay.setEnergy(40.0F);
                container.setEnergy(0.0F);
                for (int i = 0; i < 80; i++) {
                    PeRelayBlockEntity.serverTick(level, BASE, state, relay);
                }
                check("F up pushed 40 above", Math.abs(container.getContainedEnergy() - 40.0F) < 0.01F,
                        "" + container.getContainedEnergy());
            } else {
                fail("F upper container missing");
            }
        } else {
            fail("F entities missing");
        }

        clear(level, BASE, 7);
        log("===== checked=" + (OK[0] + BAD[0]) + " diff=" + BAD[0] + " =====");
    }

    private static void placeRelay(ServerLevel level, BlockPos pos, Direction facing) {
        level.setBlockAndUpdate(pos, ACBlocks.PE_RELAY.get().defaultBlockState()
                .setValue(PeRelayBlock.FACING, facing));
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

    private static PeRelayBlockEntity relayAt(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof PeRelayBlockEntity relay ? relay : null;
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
        System.out.println("[T90] " + message);
    }
}
