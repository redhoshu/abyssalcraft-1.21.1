package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.item.ItemStoneTablet;
import com.shinoow.abyssalcraft.common.machine.MachineBlockEntity;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACDataComponents;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.lang.reflect.Method;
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
 * 第 92 批探针（{@code -Pdepositioner92probe=true}）：能量沉积器的原作语义
 * —— 消耗灵魂石板里的 PE、200 tick 把 9×9 原版方块换成黑暗之地对应方块、清组件、按概率诅咒。
 */
@EventBusSubscriber
public final class Depositioner92Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};
    private static final BlockPos BASE = new BlockPos(260, 100, 260);

    private Depositioner92Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.depositioner92probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();

        // ---------------------------------------------------------- 1. 方块替换表（反射调 private depositionMap）
        Method map = null;
        try {
            map = MachineBlockEntity.class.getDeclaredMethod("depositionMap", BlockState.class);
            map.setAccessible(true);
        } catch (ReflectiveOperationException exception) {
            fail("depositionMap not found: " + exception);
        }
        if (map != null) {
            mapping(map, Blocks.STONE.defaultBlockState(), ACBlocks.DARKSTONE.get().defaultBlockState(), "stone");
            mapping(map, Blocks.COBBLESTONE.defaultBlockState(), ACBlocks.DARKSTONE_COBBLESTONE.get().defaultBlockState(),
                    "cobblestone");
            mapping(map, Blocks.STONE_BRICKS.defaultBlockState(), ACBlocks.DARKSTONE_BRICK.get().defaultBlockState(),
                    "stone_bricks");
            mapping(map, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(),
                    ACBlocks.CHISELED_DARKSTONE_BRICK.get().defaultBlockState(), "chiseled_stone_bricks");
            mapping(map, Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),
                    ACBlocks.CRACKED_DARKSTONE_BRICK.get().defaultBlockState(), "cracked_stone_bricks");
            mapping(map, Blocks.COBBLESTONE_WALL.defaultBlockState(),
                    ACBlocks.DARKSTONE_COBBLESTONE_WALL.get().defaultBlockState(), "cobblestone_wall");
            mapping(map, Blocks.OAK_PLANKS.defaultBlockState(),
                    ACBlocks.DARKLANDS_OAK_PLANKS.get().defaultBlockState(), "oak_planks");
            mapping(map, Blocks.OAK_SLAB.defaultBlockState(), ACBlocks.DARKLANDS_OAK_SLAB.get().defaultBlockState(),
                    "oak_slab");
            mapping(map, Blocks.OAK_FENCE.defaultBlockState(), ACBlocks.DARKLANDS_OAK_FENCE.get().defaultBlockState(),
                    "oak_fence");
            mapping(map, ACBlocks.RITUAL_ALTAR.get().defaultBlockState(),
                    ACBlocks.RITUAL_ALTAR_DARKSTONE.get().defaultBlockState(), "ritual_altar");
            mapping(map, ACBlocks.RITUAL_PEDESTAL.get().defaultBlockState(),
                    ACBlocks.RITUAL_PEDESTAL_DARKSTONE.get().defaultBlockState(), "ritual_pedestal");
            mapping(map, Blocks.STONE_SLAB.defaultBlockState(), ACBlocks.DARKSTONE_SLAB.get().defaultBlockState(),
                    "stone_slab");
            mapping(map, Blocks.COBBLESTONE_SLAB.defaultBlockState(),
                    ACBlocks.DARKSTONE_COBBLESTONE_SLAB.get().defaultBlockState(), "cobblestone_slab");
            mapping(map, Blocks.SMOOTH_STONE_SLAB.defaultBlockState(),
                    ACBlocks.DARKSTONE_BRICK_SLAB.get().defaultBlockState(), "smooth_stone_slab");
            mapping(map, Blocks.STONE_BRICK_STAIRS.defaultBlockState(),
                    ACBlocks.DARKSTONE_BRICK_STAIRS.get().defaultBlockState(), "stone_brick_stairs");
            mapping(map, Blocks.STONE_STAIRS.defaultBlockState(),
                    ACBlocks.DARKSTONE_COBBLESTONE_STAIRS.get().defaultBlockState(), "stone_stairs");
            mapping(map, Blocks.OAK_STAIRS.defaultBlockState(),
                    ACBlocks.DARKLANDS_OAK_STAIRS.get().defaultBlockState(), "oak_stairs");
            mapping(map, Blocks.OAK_LEAVES.defaultBlockState(),
                    ACBlocks.DARKLANDS_OAK_LEAVES.get().defaultBlockState(), "oak_leaves");
            mapping(map, Blocks.OAK_LOG.defaultBlockState(), ACBlocks.DARKLANDS_OAK_LOG.get().defaultBlockState(),
                    "oak_log");
            // 不在表里的方块必须原样不动（map 返回 null）
            mapping(map, Blocks.DIRT.defaultBlockState(), null, "dirt untouched");
        }

        // ---------------------------------------------------------- 2. 石板被取走 + 200 tick 后产物进槽 1
        clear(level, BASE, 9);
        level.setBlockAndUpdate(BASE, ACBlocks.ENERGY_DEPOSITIONER.get().defaultBlockState());
        MachineBlockEntity machine = machineAt(level, BASE);
        if (machine == null) {
            fail("depositioner entity missing");
        } else {
            ItemStack tablet = new ItemStack(ACItems.STONE_TABLET.get());
            tablet.set(ACDataComponents.TABLET_ITEMS.get(), List.of(new ItemStack(Blocks.DIRT)));
            tablet.set(ACDataComponents.TABLET_POT_ENERGY.get(), 1_000.0F);
            check("tablet starts uncursed", !ItemStoneTablet.isCursed(tablet), "expected false");
            machine.items().setStackInSlot(0, tablet);
            machine.setEnergy(0.0F);

            BlockState state = level.getBlockState(BASE);
            // 先跑 3 tick：石板应被取走、能量开始累积
            for (int i = 0; i < 3; i++) {
                MachineBlockEntity.serverTick(level, BASE, state, machine);
            }
            check("slot0 emptied when processing", machine.items().getStackInSlot(0).isEmpty(),
                    "" + machine.items().getStackInSlot(0));
            check("energy accumulating", machine.getContainedEnergy() > 0.0F,
                    "" + machine.getContainedEnergy());

            // 再跑满 200 tick 触发 processItem
            for (int i = 3; i < 200; i++) {
                MachineBlockEntity.serverTick(level, BASE, state, machine);
            }
            ItemStack product = machine.items().getStackInSlot(1);
            check("product in slot1", !product.isEmpty() && product.getItem() == ACItems.STONE_TABLET.get(),
                    "" + product);
            if (!product.isEmpty()) {
                check("product lost item inventory", !product.has(ACDataComponents.TABLET_ITEMS.get()),
                        "" + product.getComponents());
                check("product lost pot energy", !product.has(ACDataComponents.TABLET_POT_ENERGY.get()),
                        "" + product.getComponents());
            }
            check("energy reached ~1000", Math.abs(machine.getContainedEnergy() - 1_000.0F) < 20.0F,
                    "" + machine.getContainedEnergy());
            check("processing stack cleared", machine.items().getStackInSlot(0).isEmpty(),
                    "" + machine.items().getStackInSlot(0));
        }

        // ---------------------------------------------------------- 3. 已诅咒 / 无清单的石板都不开工
        clear(level, BASE, 9);
        level.setBlockAndUpdate(BASE, ACBlocks.ENERGY_DEPOSITIONER.get().defaultBlockState());
        machine = machineAt(level, BASE);
        if (machine != null) {
            ItemStack cursed = new ItemStack(ACItems.STONE_TABLET.get());
            cursed.set(ACDataComponents.TABLET_ITEMS.get(), List.of(new ItemStack(Blocks.DIRT)));
            cursed.set(ACDataComponents.TABLET_POT_ENERGY.get(), 500.0F);
            ItemStoneTablet.setCursed(cursed);
            machine.items().setStackInSlot(0, cursed);
            machine.setEnergy(0.0F);
            BlockState state = level.getBlockState(BASE);
            for (int i = 0; i < 5; i++) {
                MachineBlockEntity.serverTick(level, BASE, state, machine);
            }
            check("cursed tablet not consumed", !machine.items().getStackInSlot(0).isEmpty(),
                    "" + machine.items().getStackInSlot(0));
            check("cursed tablet no energy", machine.getContainedEnergy() < 0.01F,
                    "" + machine.getContainedEnergy());

            ItemStack plain = new ItemStack(ACItems.STONE_TABLET.get());
            machine.items().setStackInSlot(0, plain);
            for (int i = 0; i < 5; i++) {
                MachineBlockEntity.serverTick(level, BASE, state, machine);
            }
            check("plain tablet not consumed", !machine.items().getStackInSlot(0).isEmpty(),
                    "" + machine.items().getStackInSlot(0));
        } else {
            fail("depositioner missing (case 3)");
        }

        // ---------------------------------------------------------- 4. 操纵器语义：quanta 从缓冲里扣
        clear(level, BASE, 9);
        level.setBlockAndUpdate(BASE, ACBlocks.ENERGY_DEPOSITIONER.get().defaultBlockState());
        machine = machineAt(level, BASE);
        if (machine != null) {
            machine.setEnergy(100.0F);
            // 注意：getEnergyQuanta() 有副作用（直接扣内部缓冲），断言里只能调用一次
            float quanta = machine.getEnergyQuanta();
            check("inactive quanta 15", Math.abs(quanta - 15.0F) < 0.01F, "" + quanta);
            check("quanta deducted", Math.abs(machine.getContainedEnergy() - 85.0F) < 0.01F,
                    "" + machine.getContainedEnergy());
            machine.setEnergy(5.0F);
            float rest = machine.getEnergyQuanta();
            check("quanta clamped to buffer", Math.abs(rest - 5.0F) < 0.01F, "" + rest);
            check("buffer emptied", machine.getContainedEnergy() < 0.01F, "" + machine.getContainedEnergy());
            check("cannot transfer empty", !machine.canTransferPE(), "expected false");
            check("amplifier power 1.5 off", Math.abs(machine.getAmplifier(
                    com.shinoow.abyssalcraft.api.energy.AmplifierType.POWER)) < 0.01F,
                    "" + machine.getAmplifier(com.shinoow.abyssalcraft.api.energy.AmplifierType.POWER));
            machine.setActive(com.shinoow.abyssalcraft.api.energy.AmplifierType.POWER, null);
            check("amplifier power 1.5 on", Math.abs(machine.getAmplifier(
                    com.shinoow.abyssalcraft.api.energy.AmplifierType.POWER) - 1.5F) < 0.01F,
                    "" + machine.getAmplifier(com.shinoow.abyssalcraft.api.energy.AmplifierType.POWER));
            check("amplifier duration 0 while power active", Math.abs(machine.getAmplifier(
                    com.shinoow.abyssalcraft.api.energy.AmplifierType.DURATION)) < 0.01F,
                    "" + machine.getAmplifier(com.shinoow.abyssalcraft.api.energy.AmplifierType.DURATION));
        } else {
            fail("depositioner missing (case 4)");
        }

        // ---------------------------------------------------------- 5. 只有沉积器算操纵器
        clear(level, BASE, 9);
        level.setBlockAndUpdate(BASE, ACBlocks.ENERGY_DEPOSITIONER.get().defaultBlockState());
        level.setBlockAndUpdate(BASE.east(3), ACBlocks.CRYSTALLIZER.get().defaultBlockState());
        check("depositioner is manipulator",
                com.shinoow.abyssalcraft.common.energy.PeNetwork.isManipulator(level, BASE), "expected true");
        check("crystallizer is not manipulator",
                !com.shinoow.abyssalcraft.common.energy.PeNetwork.isManipulator(level, BASE.east(3)),
                "expected false");

        clear(level, BASE, 9);
        log("===== checked=" + (OK[0] + BAD[0]) + " diff=" + BAD[0] + " =====");
    }

    private static void mapping(Method map, BlockState from, BlockState expected, String name) {
        try {
            BlockState actual = (BlockState) map.invoke(null, from);
            if (expected == null) {
                check("map " + name, actual == null, "" + actual);
            } else {
                check("map " + name, actual != null && actual.getBlock() == expected.getBlock(),
                        "" + (actual == null ? "null" : actual.getBlock()));
            }
        } catch (ReflectiveOperationException exception) {
            fail("map " + name + " threw " + exception);
        }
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
        System.out.println("[T92] " + message);
    }
}
