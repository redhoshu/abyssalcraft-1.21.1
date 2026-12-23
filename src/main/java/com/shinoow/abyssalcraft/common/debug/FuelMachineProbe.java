package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.machine.MachineBlockEntity;
import com.shinoow.abyssalcraft.common.machine.MachineKind;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 76 批核对：结晶器 / 转化器是「烧燃料」驱动，不烧 PE（{@code -Pfuelprobe=true}）。
 *
 * <p>原作依据：{@code TileEntityCrystallizer#update} 与 {@code TileEntityTransmutator#update}
 * 都只有 {@code currentItemBurnTime} 一条时间线，tick 里扣的是燃料而不是位能；
 * 燃料值表分别来自 {@code getCrystallizationTime} 与 {@code getItemBurnTime}。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class FuelMachineProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.fuelprobe");
    private static boolean done;
    private static int checked;
    private static int diff;

    private FuelMachineProbe() {}

    private static void check(boolean ok, String what) {
        checked++;
        if (!ok) {
            diff++;
            AbyssalCraft.LOGGER.warn("[FUEL] FAIL {}", what);
        }
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED || done) {
            return;
        }
        done = true;
        ServerLevel level = event.getServer().overworld();

        // ---- 1. 燃料值表逐条对照原作
        MachineKind crystal = MachineKind.CRYSTALLIZER;
        check(crystal.fuelBurnTime(new ItemStack(ACItems.DREAD_FRAGMENT.get())) == 100, "dread_fragment=100");
        check(crystal.fuelBurnTime(new ItemStack(ACItems.DREADED_SHARD_OF_ABYSSALNITE.get())) == 1000,
                "dreaded_shard=1000");
        check(crystal.fuelBurnTime(new ItemStack(Items.BLAZE_POWDER)) == 1200, "blaze_powder=1200");
        check(crystal.fuelBurnTime(new ItemStack(Items.BLAZE_ROD)) == 2400, "blaze_rod=2400");
        check(crystal.fuelBurnTime(new ItemStack(ACItems.METHANE.get())) == 10000, "methane=10000");
        check(crystal.fuelBurnTime(new ItemStack(ACItems.CARBON_CLUSTER.get())) == 1600, "carbon_cluster=1600");
        check(crystal.fuelBurnTime(new ItemStack(ACItems.DENSE_CARBON_CLUSTER.get())) == 12800,
                "dense_carbon_cluster=12800");
        check(crystal.fuelBurnTime(new ItemStack(dreadItem("carbon_crystal"))) == 200, "carbon_crystal=200");
        check(crystal.fuelBurnTime(new ItemStack(dreadBlockItem("carbon_crystal_cluster"))) == 1800,
                "carbon_crystal_cluster=1800");
        check(crystal.fuelBurnTime(new ItemStack(Items.STONE)) == 0, "stone 不是燃料");

        MachineKind trans = MachineKind.TRANSMUTATOR;
        check(trans.fuelBurnTime(new ItemStack(ACItems.CORALIUM_PLAGUED_FLESH.get())) == 100,
                "coralium_plagued_flesh=100");
        check(trans.fuelBurnTime(new ItemStack(ACItems.GHOUL_FLESH.get())) == 100, "ghoul_flesh=100");
        check(trans.fuelBurnTime(new ItemStack(ACItems.CORALIUM_BRICK.get())) == 200, "coralium_brick=200");
        check(trans.fuelBurnTime(new ItemStack(ACItems.CORALIUM_GEM.get())) == 200, "coralium_gem=200");
        check(trans.fuelBurnTime(new ItemStack(dreadItem("ccluster2"))) == 400, "ccluster2=400");
        check(trans.fuelBurnTime(new ItemStack(dreadItem("ccluster5"))) == 1000, "ccluster5=1000");
        check(trans.fuelBurnTime(new ItemStack(dreadItem("ccluster9"))) == 1800, "ccluster9=1800");
        check(trans.fuelBurnTime(new ItemStack(ACItems.CORALIUM_PEARL.get())) == 2000, "coralium_pearl=2000");
        check(trans.fuelBurnTime(new ItemStack(ACItems.TRANSMUTATION_GEM.get())) == 10000, "transmutation_gem=10000");
        check(trans.fuelBurnTime(new ItemStack(ACItems.CORALIUM_CHUNK.get())) == 16200, "coralium_chunk=16200");
        check(trans.fuelBurnTime(new ItemStack(ACItems.METHANE.get())) == 10000, "转化器 methane=10000");
        check(trans.fuelBurnTime(new ItemStack(ACItems.DREAD_FRAGMENT.get())) == 0, "转化器不吃 dread_fragment");
        check(crystal.fuelBurnTime(new ItemStack(ACItems.CORALIUM_GEM.get())) == 0, "结晶器不吃 coralium_gem");

        // ---- 1b. 熔炉燃烧时间（原作 ItemACBasic#getItemBurnTime：methane 10000 / charcoal 1600）
        check(burn(new ItemStack(ACItems.METHANE.get())) == 10000, "熔炉 methane=10000");
        check(burn(new ItemStack(ACItems.CHARCOAL_LUMP.get())) == 1600, "熔炉 charcoal_lump=1600");
        check(burn(new ItemStack(Items.COAL)) == 1600, "原版煤炭仍是 1600（未被改坏）");

        // ---- 2. 两台机器都不再吃 PE，周期都是 200 tick
        check(!crystal.usesPe() && crystal.usesFuel(), "结晶器 PE=false 燃料=true");
        check(!trans.usesPe() && trans.usesFuel(), "转化器 PE=false 燃料=true");
        check(crystal.ticks() == 200, "结晶器周期 200");
        check(trans.ticks() == 200, "转化器周期 200（原作 200，此前误做 160）");

        // ---- 3. 真跑一台结晶器：石材 → 硅/镁晶体碎屑，烧烈焰粉
        runMachine(level, ACBlocks.CRYSTALLIZER.get().defaultBlockState(), MachineKind.CRYSTALLIZER,
                new ItemStack(Items.STONE, 4), new ItemStack(Items.BLAZE_POWDER), 400);

        // ---- 4. 转化器：圆石 → 暗石
        runMachine(level, ACBlocks.TRANSMUTATOR.get().defaultBlockState(), MachineKind.TRANSMUTATOR,
                new ItemStack(Items.STONE, 4), new ItemStack(Items.BLAZE_POWDER), 400);

        AbyssalCraft.LOGGER.info("[FUEL] ===== checked={} diff={} =====", checked, diff);
    }

    /**
     * 摆一台机器，塞入原料与燃料，然后手动 tick {@code ticks} 次，检查产物与燃料消耗。
     */
    private static void runMachine(ServerLevel level, BlockState state, MachineKind kind,
                                   ItemStack input, ItemStack fuel, int ticks) {
        BlockPos pos = new BlockPos(60, 120, 60);
        level.setBlockAndUpdate(pos, state);
        if (!(level.getBlockEntity(pos) instanceof MachineBlockEntity machine)) {
            check(false, kind.id() + " 方块实体未创建");
            return;
        }
        machine.items().setStackInSlot(0, input.copy());
        machine.items().setStackInSlot(kind.fuelSlot(), fuel.copy());

        int expected = ticks / kind.ticks();
        int produced = 0;
        for (int t = 0; t < ticks; ++t) {
            MachineBlockEntity.serverTick(level, pos, state, machine);
        }
        // 产物槽：主产物 + 可能的副产物
        for (int i = kind.firstOutput(); i < kind.firstOutput() + kind.outputCount(); ++i) {
            produced += machine.items().getStackInSlot(i).getCount();
        }
        int fuelLeft = machine.items().getStackInSlot(kind.fuelSlot()).getCount();
        int inputLeft = machine.items().getStackInSlot(0).getCount();

        check(produced >= expected,
                kind.id() + " 产物数 " + produced + " < 期望 " + expected);
        check(fuelLeft < fuel.getCount(), kind.id() + " 燃料未被消耗（" + fuelLeft + "）");
        check(inputLeft < input.getCount(), kind.id() + " 原料未被消耗（" + inputLeft + "）");
        check(machine.data.get(0) == 0, kind.id() + " 仍在扣 PE（" + machine.data.get(0) + "）");
        AbyssalCraft.LOGGER.info("[FUEL] {} produced={} fuelLeft={} inputLeft={}", kind.id(), produced,
                fuelLeft, inputLeft);
        level.removeBlock(pos, false);
    }

    private static int burn(ItemStack stack) {
        return stack.getItem().getBurnTime(stack, net.minecraft.world.item.crafting.RecipeType.SMELTING);
    }

    private static net.minecraft.world.item.Item dreadItem(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("abyssalcraft", id));
    }

    private static net.minecraft.world.item.Item dreadBlockItem(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("abyssalcraft", id)).asItem();
    }
}
