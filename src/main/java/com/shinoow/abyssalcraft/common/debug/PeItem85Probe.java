package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.block.PeDeviceBlock;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.item.ItemPEContainer;
import com.shinoow.abyssalcraft.common.machine.MachineBlockEntity;
import com.shinoow.abyssalcraft.common.machine.MachineKind;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 85 批探针（{@code -Ppeitem85probe=true}）：PE 机器方块物品层（原作 {@code ItemPEContainerBlock}）。
 * <p>
 * 断言三件事：
 * <ol>
 *   <li>21 台 PE 机器的容量/层级/范围与原作 {@code getMaxEnergy / getTier / getRange} 逐项相等；</li>
 *   <li>方块物品本身是 PE 容器（可被基座充电、能搬能量），提示行按 tier / range 补齐；</li>
 *   <li>破坏时掉落物带 {@code PotEnergy}、放置时还原；能量沉积器不在这条链上。</li>
 * </ol>
 */
@EventBusSubscriber
public final class PeItem85Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private PeItem85Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.peitem85probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        var level = server.overworld();

        // --- 1. 容量 / 层级 / 范围表（原作常数） ---
        device(level, "energy_pedestal", ACBlocks.ENERGY_PEDESTAL.get(), 5_000, 0, 0);
        device(level, "energy_collector", ACBlocks.ENERGY_COLLECTOR.get(), 1_000, 0, 0);
        device(level, "overworld_pedestal", ACBlocks.OVERWORLD_ENERGY_PEDESTAL.get(), 7_500, 1, 0);
        device(level, "overworld_collector", ACBlocks.OVERWORLD_ENERGY_COLLECTOR.get(), 1_500, 1, 0);
        device(level, "overworld_relay", ACBlocks.OVERWORLD_ENERGY_RELAY.get(), 600, 1, 6);
        device(level, "overworld_container", ACBlocks.OVERWORLD_ENERGY_CONTAINER.get(), 20_000, 1, 0);
        device(level, "abyssal_pedestal", ACBlocks.ABYSSAL_WASTELAND_ENERGY_PEDESTAL.get(), 10_000, 2, 0);
        device(level, "abyssal_collector", ACBlocks.ABYSSAL_WASTELAND_ENERGY_COLLECTOR.get(), 2_000, 2, 0);
        device(level, "abyssal_relay", ACBlocks.ABYSSAL_WASTELAND_ENERGY_RELAY.get(), 700, 2, 8);
        device(level, "abyssal_container", ACBlocks.ABYSSAL_WASTELAND_ENERGY_CONTAINER.get(), 60_000, 2, 0);
        device(level, "dreadlands_pedestal", ACBlocks.DREADLANDS_ENERGY_PEDESTAL.get(), 12_500, 3, 0);
        device(level, "dreadlands_collector", ACBlocks.DREADLANDS_ENERGY_COLLECTOR.get(), 2_500, 3, 0);
        device(level, "dreadlands_relay", ACBlocks.DREADLANDS_ENERGY_RELAY.get(), 800, 3, 10);
        device(level, "dreadlands_container", ACBlocks.DREADLANDS_ENERGY_CONTAINER.get(), 240_000, 3, 0);
        device(level, "omothol_pedestal", ACBlocks.OMOTHOL_ENERGY_PEDESTAL.get(), 15_000, 4, 0);
        device(level, "omothol_collector", ACBlocks.OMOTHOL_ENERGY_COLLECTOR.get(), 3_000, 4, 0);
        device(level, "omothol_relay", ACBlocks.OMOTHOL_ENERGY_RELAY.get(), 900, 4, 12);
        device(level, "omothol_container", ACBlocks.OMOTHOL_ENERGY_CONTAINER.get(), 1_200_000, 4, 0);
        // 无前缀的收集器/基座之外，本仓没有无前缀 relay/container（那两个名字给了带 GUI 的机器）。
        check("energy_container 10000", MachineKind.ENERGY_CONTAINER.peCapacity() == 10_000,
                "" + MachineKind.ENERGY_CONTAINER.peCapacity());
        check("energy_depositioner 10000", MachineKind.ENERGY_DEPOSITIONER.peCapacity() == 10_000,
                "" + MachineKind.ENERGY_DEPOSITIONER.peCapacity());

        // --- 2. 物品层：可存 PE + 提示行 ---
        checkDeviceItem("overworld_pedestal", ACBlocks.OVERWORLD_ENERGY_PEDESTAL.get(), 7_500);
        checkDeviceItem("omothol_container", ACBlocks.OMOTHOL_ENERGY_CONTAINER.get(), 1_200_000);
        checkDeviceItem("energy_pedestal", ACBlocks.ENERGY_PEDESTAL.get(), 5_000);

        List<Component> plain = tooltip(level, new ItemStack(ACBlocks.ENERGY_PEDESTAL.get()));
        check("无维度款 0 行提示", plain.isEmpty(), plain.toString());

        List<Component> relay = tooltip(level, new ItemStack(ACBlocks.OVERWORLD_ENERGY_RELAY.get()));
        check("overworld_relay 2 行", relay.size() == 2, relay.toString());
        check("overworld_relay tier 1", relay.get(0).getString().contains("Tier 1"), relay.toString());
        check("overworld_relay range 6", relay.toString().contains("Range: 6 Blocks"), relay.toString());

        List<Component> omotholRelay = tooltip(level, new ItemStack(ACBlocks.OMOTHOL_ENERGY_RELAY.get()));
        check("omothol_relay tier 4", omotholRelay.get(0).getString().contains("Tier 4"), omotholRelay.toString());
        check("omothol_relay range 12", omotholRelay.toString().contains("Range: 12 Blocks"),
                omotholRelay.toString());

        // 能量能真的搬进方块物品里
        ItemStack carrier = new ItemStack(ACBlocks.OMOTHOL_ENERGY_PEDESTAL.get());
        float overflow = ItemPE.add(carrier, 20_000.0F);
        check("方块物品装得下 15000", Math.abs(ItemPE.get(carrier) - 15_000.0F) < 0.01F,
                "" + ItemPE.get(carrier));
        check("溢出 5000", Math.abs(overflow - 5_000.0F) < 0.01F, "" + overflow);

        // --- 3. 掉落保能量 / 放置还原；沉积器不掉能量 ---
        BlockPos pos = new BlockPos(6, 100, 6);
        BlockState state = ACBlocks.OVERWORLD_ENERGY_PEDESTAL.get().defaultBlockState();
        level.setBlockAndUpdate(pos, state);
        if (level.getBlockEntity(pos) instanceof com.shinoow.abyssalcraft.common.blockentity.PeDeviceBlockEntity pedestal) {
            check("be max 7500", pedestal.getMaxEnergy() == 7_500, "" + pedestal.getMaxEnergy());
            pedestal.setEnergy(3_210.0F);
            List<ItemStack> drops = state.getDrops(new LootParams.Builder(level)
                    .withParameter(LootContextParams.BLOCK_ENTITY, pedestal)
                    .withParameter(LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.atCenterOf(pos))
                    .withParameter(LootContextParams.TOOL, ItemStack.EMPTY));
            check("one drop", drops.size() == 1, "" + drops.size());
            ItemStack drop = drops.isEmpty() ? ItemStack.EMPTY : drops.get(0);
            CustomData data = drop.get(DataComponents.CUSTOM_DATA);
            check("drop has PotEnergy", data != null && data.copyTag().contains("PotEnergy"),
                    data == null ? "null" : data.copyTag().toString());
            if (data != null) {
                check("drop pe 3210", Math.abs(data.copyTag().getFloat("PotEnergy") - 3_210.0F) < 0.01F,
                        "" + data.copyTag().getFloat("PotEnergy"));
            }
            BlockPos pos2 = pos.offset(4, 0, 0);
            level.setBlockAndUpdate(pos2, state);
            ACBlocks.OVERWORLD_ENERGY_PEDESTAL.get().setPlacedBy(level, pos2, state, null, drop);
            if (level.getBlockEntity(pos2) instanceof com.shinoow.abyssalcraft.common.blockentity.PeDeviceBlockEntity restored) {
                check("restored 3210", Math.abs(restored.getContainedEnergy() - 3_210.0F) < 0.01F,
                        "" + restored.getContainedEnergy());
            } else {
                check("restored be", false, "null");
            }
        } else {
            check("pedestal be", false, "null");
        }

        // 能量沉积器：有 PE 缓冲但掉落不写 PotEnergy（原作 getDrops 返回空表、breakBlock 不写 NBT）
        BlockPos dpos = new BlockPos(6, 100, 12);
        BlockState dstate = ACBlocks.ENERGY_DEPOSITIONER.get().defaultBlockState();
        level.setBlockAndUpdate(dpos, dstate);
        if (level.getBlockEntity(dpos) instanceof MachineBlockEntity depo) {
            depo.setEnergy(500.0F);
            List<ItemStack> ddrops = dstate.getDrops(new LootParams.Builder(level)
                    .withParameter(LootContextParams.BLOCK_ENTITY, depo)
                    .withParameter(LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.atCenterOf(dpos))
                    .withParameter(LootContextParams.TOOL, ItemStack.EMPTY));
            boolean carries = false;
            for (ItemStack s : ddrops) {
                CustomData d = s.get(DataComponents.CUSTOM_DATA);
                if (d != null && d.copyTag().contains("PotEnergy")) {
                    carries = true;
                }
            }
            check("depositioner 掉落不带 PotEnergy", !carries, "" + ddrops);
        } else {
            check("depositioner be", false, "null");
        }

        log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
    }

    private static void device(net.minecraft.server.level.ServerLevel level, String name, Block block, int capacity, int tier, int range) {
        if (!(block instanceof PeDeviceBlock device)) {
            check(name + " is PeDeviceBlock", false, block.getClass().getSimpleName());
            return;
        }
        check(name + " capacity " + capacity, device.peCapacity() == capacity, "" + device.peCapacity());
        check(name + " tier " + tier, device.peTier() == tier, "" + device.peTier());
        check(name + " range " + range, device.peRange() == range, "" + device.peRange());
    }

    private static void checkDeviceItem(String name, Block block, float capacity) {
        ItemStack stack = new ItemStack(block);
        check(name + " item 是 ItemPEContainer", stack.getItem() instanceof ItemPEContainer,
                stack.getItem().getClass().getSimpleName());
        check(name + " item 容量 " + capacity,
                Math.abs(ItemPE.capacity(stack) - capacity) < 0.01F, "" + ItemPE.capacity(stack));
        check(name + " 可装 PE", ItemPE.accepts(stack), "false");
    }

    private static List<Component> tooltip(net.minecraft.server.level.ServerLevel level, ItemStack stack) {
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
        System.out.println("[T85] " + message);
    }
}
