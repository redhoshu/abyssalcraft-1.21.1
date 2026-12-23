package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.energy.PEItemCapacity;
import com.shinoow.abyssalcraft.common.item.ItemPEContainer;
import com.shinoow.abyssalcraft.common.machine.MachineBlock;
import com.shinoow.abyssalcraft.common.machine.MachineBlockEntity;
import com.shinoow.abyssalcraft.common.machine.MachineKind;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 第 88 批探针（{@code -Pcontainer88probe=true}）：tiered 能量容器（原作
 * {@code BlockTieredEnergyContainer extends BlockEnergyContainer}）。
 * <p>
 * 原作四台维度容器跟无维度款 `energy_container` **是同一套 GUI**（PE 物品槽 + 充放电），
 * 只有容量和 tier 不同。本仓此前把它们做成了没有 GUI 的裸 {@code PeDeviceBlock}。
 * 本探针校验：方块类型、容量 20000/60000/240000/1200000、tier 1~4、
 * 有菜单（{@code getMenuProvider} 非 null）、方块实体容量、物品可存 PE、tooltip 带 Tier、
 * 掉落保 {@code PotEnergy}、放置读回。
 */
@EventBusSubscriber
public final class Container88Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private static ServerLevel level;
    private static BlockPos pos;
    private static MachineBlockEntity machine;
    private static int tick;
    private static boolean armed;

    private Container88Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.container88probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        level = server.overworld();

        container("overworld", (MachineBlock) ACBlocks.OVERWORLD_ENERGY_CONTAINER.get(), 20_000, 1);
        container("abyssal", (MachineBlock) ACBlocks.ABYSSAL_WASTELAND_ENERGY_CONTAINER.get(), 60_000, 2);
        container("dreadlands", (MachineBlock) ACBlocks.DREADLANDS_ENERGY_CONTAINER.get(), 240_000, 3);
        container("omothol", (MachineBlock) ACBlocks.OMOTHOL_ENERGY_CONTAINER.get(), 1_200_000, 4);

        // 无维度款不该被带偏：容量仍是 10000、没有 tier 提示
        MachineBlock plain = ACBlocks.ENERGY_CONTAINER.get();
        check("energy_container 容量 10000", plain.peCapacity() == 10_000, "" + plain.peCapacity());
        check("energy_container 无 tier", plain.peTier() == 0, "" + plain.peTier());

        // --- 运行时：放一台 omothol 容器 ---
        pos = new BlockPos(80, 100, 80);
        for (int dy = 0; dy <= 2; dy++) {
            level.setBlockAndUpdate(pos.above(dy), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        }
        level.setBlockAndUpdate(pos.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        MachineBlock omothol = (MachineBlock) ACBlocks.OMOTHOL_ENERGY_CONTAINER.get();
        level.setBlockAndUpdate(pos, omothol.defaultBlockState());

        if (level.getBlockEntity(pos) instanceof MachineBlockEntity be) {
            machine = be;
            check("方块实体是 MachineBlockEntity", true, "ok");
            check("方块实体种类 ENERGY_CONTAINER", be.kind() == MachineKind.ENERGY_CONTAINER, "" + be.kind());
            check("方块实体容量 1200000", be.getMaxEnergy() == 1_200_000, "" + be.getMaxEnergy());
            check("有菜单（右键能开 GUI）", omothol.getMenuProvider(level.getBlockState(pos), level, pos) != null,
                    "null");
            be.setEnergy(1_000_000.0F);
            check("设置能量被 clamp 到容量内", be.getContainedEnergy() == 1_000_000.0F, "" + be.getContainedEnergy());
        } else {
            BAD[0]++;
            log("[DIFF] 没有 MachineBlockEntity pos=" + pos);
        }

        armed = true;
        log("armed at " + pos);
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (!armed) {
            return;
        }
        tick++;
        if (tick == 2 && machine != null) {
            BlockState state = level.getBlockState(pos);
            MachineBlock block = (MachineBlock) state.getBlock();

            // 掉落：带 BLOCK_ENTITY 参数 → 一件带 PotEnergy 的方块物品
            LootParams.Builder params = new LootParams.Builder(level)
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                    .withParameter(LootContextParams.TOOL,
                            new ItemStack(net.minecraft.world.item.Items.NETHERITE_PICKAXE))
                    .withParameter(LootContextParams.BLOCK_ENTITY, machine);
            List<ItemStack> drops = block.getDrops(state, params);
            check("掉落一件", drops.size() == 1, "" + drops.size());
            boolean hasEnergy = drops.size() == 1 && drops.get(0).get(DataComponents.CUSTOM_DATA) != null
                    && drops.get(0).get(DataComponents.CUSTOM_DATA).copyTag().getFloat("PotEnergy") > 0.0F;
            check("掉落带 PotEnergy", hasEnergy, drops.isEmpty() ? "空" : "" + drops.get(0));

            // 放置读回
            if (drops.size() == 1) {
                BlockPos fresh = new BlockPos(80, 100, 86);
                level.setBlockAndUpdate(fresh, block.defaultBlockState());
                block.setPlacedBy(level, fresh, level.getBlockState(fresh), null, drops.get(0));
                if (level.getBlockEntity(fresh) instanceof MachineBlockEntity placed) {
                    check("放置读回 1000000 PE", placed.getContainedEnergy() == 1_000_000.0F,
                            "" + placed.getContainedEnergy());
                } else {
                    BAD[0]++;
                    log("[DIFF] 放置后没有方块实体");
                }
            }

            log("===== checked=" + (OK[0] + BAD[0]) + " diff=" + BAD[0] + " =====");
            armed = false;
        }
    }

    private static void container(String label, MachineBlock block, int capacity, int tier) {
        check(label + " 是 MachineBlock", true, block.getClass().getSimpleName());
        check(label + " 容量 " + capacity, block.peCapacity() == capacity, "" + block.peCapacity());
        check(label + " tier " + tier, block.peTier() == tier, "" + block.peTier());
        check(label + " 种类 ENERGY_CONTAINER", block.kind() == MachineKind.ENERGY_CONTAINER, "" + block.kind());

        ItemStack stack = new ItemStack(block);
        check(label + " 物品是 ItemPEContainer", stack.getItem() instanceof ItemPEContainer,
                stack.getItem().getClass().getSimpleName());
        check(label + " 物品可存 PE", stack.getItem() instanceof PEItemCapacity, "否");
        check(label + " 物品容量一致", Math.abs(ItemPE.capacity(stack) - capacity) < 0.01F, "" + ItemPE.capacity(stack));

        List<Component> lines = tooltip(stack);
        boolean hasTier = lines.stream().anyMatch(c -> c.getString().contains("Tier " + tier));
        check(label + " tooltip 带 Tier " + tier, hasTier, lines.toString());
    }

    private static List<Component> tooltip(ItemStack stack) {
        List<Component> lines = new ArrayList<>();
        stack.getItem().appendHoverText(stack, Item.TooltipContext.of(level), lines, TooltipFlag.NORMAL);
        return lines;
    }

    private static void check(String name, boolean ok, String actual) {
        if (ok) {
            OK[0]++;
        } else {
            BAD[0]++;
            log("[DIFF] " + name + " actual=" + actual);
        }
    }

    private static void log(String message) {
        System.out.println("[T88] " + message);
    }
}
