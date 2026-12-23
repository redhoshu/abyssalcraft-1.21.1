package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.energy.PeCapacitySource;
import com.shinoow.abyssalcraft.common.item.ItemPEContainer;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 89 批探针（{@code -Prelay89probe=true}）：无维度款能量中继器（原作 {@code ACBlocks.energy_relay}）。
 * <p>
 * 原作 {@code BlockEnergyRelay#getMaxEnergy} 500、{@code getRange} 4、没有 tier。
 * 本仓此前完全没有这个方块（只有 4 台 tiered 款），所以「PE 网络入门级中继器」整条缺失。
 */
@EventBusSubscriber
public final class Relay89Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private Relay89Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.relay89probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();

        relay("pe_relay", ACBlocks.PE_RELAY.get(), 500, 0, 4, level);
        relay("overworld_energy_relay", ACBlocks.OVERWORLD_ENERGY_RELAY.get(), 600, 1, 6, level);
        relay("abyssal_wasteland_energy_relay", ACBlocks.ABYSSAL_WASTELAND_ENERGY_RELAY.get(), 700, 2, 8, level);
        relay("dreadlands_energy_relay", ACBlocks.DREADLANDS_ENERGY_RELAY.get(), 800, 3, 10, level);
        relay("omothol_energy_relay", ACBlocks.OMOTHOL_ENERGY_RELAY.get(), 900, 4, 12, level);

        // 无维款基座不该出现 Range / Tier 行（原作它不是 IEnergyRelayBlock 也不是 ITieredBlock）
        List<Component> pedestalLines = tooltip(new ItemStack(ACBlocks.ENERGY_PEDESTAL.get()), level);
        check("基座无 Range 行", pedestalLines.stream().noneMatch(c -> c.getString().startsWith("Range:")),
                pedestalLines.toString());
        check("基座无 Tier 行", pedestalLines.stream().noneMatch(c -> c.getString().contains("Tier")),
                pedestalLines.toString());

        // 放到世界里：方块实体容量取自方块
        BlockPos pos = new BlockPos(20, 100, 20);
        for (int dy = 0; dy <= 1; dy++) {
            level.setBlockAndUpdate(pos.above(dy), Blocks.AIR.defaultBlockState());
        }
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, ACBlocks.PE_RELAY.get().defaultBlockState());
        if (level.getBlockEntity(pos) instanceof com.shinoow.abyssalcraft.common.blockentity.PeRelayBlockEntity be) {
            check("方块实体容量 500", be.getMaxEnergy() == 500, "" + be.getMaxEnergy());
            be.setEnergy(499.0F);
            check("写入能量成功", be.getContainedEnergy() == 499.0F, "" + be.getContainedEnergy());
            be.setEnergy(9_999.0F);
            check("超容量被 clamp 到 500", be.getContainedEnergy() == 500.0F, "" + be.getContainedEnergy());
        } else {
            BAD[0]++;
            log("[DIFF] 没有 PeRelayBlockEntity pos=" + pos);
        }

        log("===== checked=" + (OK[0] + BAD[0]) + " diff=" + BAD[0] + " =====");
    }

    private static void relay(String name, Block block, int capacity, int tier, int range, ServerLevel level) {
        check(name + " 是 PeCapacitySource", block instanceof PeCapacitySource, block.getClass().getSimpleName());
        PeCapacitySource src = (PeCapacitySource) block;
        check(name + " 容量 " + capacity, src.peCapacity() == capacity, "" + src.peCapacity());
        check(name + " tier " + tier, src.peTier() == tier, "" + src.peTier());
        check(name + " range " + range, src.peRange() == range, "" + src.peRange());

        ItemStack stack = new ItemStack(block);
        check(name + " 物品是 ItemPEContainer", stack.getItem() instanceof ItemPEContainer,
                stack.getItem().getClass().getSimpleName());
        check(name + " 物品容量一致", Math.abs(ItemPE.capacity(stack) - capacity) < 0.01F,
                "" + ItemPE.capacity(stack));

        List<Component> lines = tooltip(stack, level);
        check(name + " 有 Range 行", lines.stream().anyMatch(c -> c.getString().equals("Range: " + range + " Blocks")),
                lines.toString());
        if (tier > 0) {
            check(name + " 有 Tier " + tier + " 行", lines.stream().anyMatch(c -> c.getString().contains("Tier " + tier)),
                    lines.toString());
        } else {
            check(name + " 无 Tier 行", lines.stream().noneMatch(c -> c.getString().contains("Tier")), lines.toString());
        }
        check(name + " 可进创造栏", block.asItem() != net.minecraft.world.item.Items.AIR,
                "" + block.asItem());
    }

    private static List<Component> tooltip(ItemStack stack, ServerLevel level) {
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
        System.out.println("[T89] " + message);
    }
}
