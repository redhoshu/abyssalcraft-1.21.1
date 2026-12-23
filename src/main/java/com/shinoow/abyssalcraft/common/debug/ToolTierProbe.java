package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.tool.TierHarvestEvents;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 挖掘等级核对（{@code -Ptooltierprobe=true}）。
 *
 * <p>原作 1.12.2 用 {@code setHarvestLevel("pickaxe", N)} 表达采集等级（0 木 / 2 铁 / 3 钻石 / 4 渊素 /
 * 5 精炼珊瑚 / 6 惧质 / 8 以太）。1.21 没有这套数字，本模组用自定义标签 +
 * {@link TierHarvestEvents#resolve} 还原。这里对每个方块拿八档镐分别算「最终能否出掉落」，
 * 与按原作等级推出的期望表逐格比对。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class ToolTierProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.tooltierprobe");
    private static boolean done;

    /** 方块 id -> 原作 harvestLevel。 */
    private static final Map<String, Integer> LEVEL = new LinkedHashMap<>();

    static {
        // 原作 0 级（木镐）
        LEVEL.put("darkstone", 0);
        LEVEL.put("coralium_stone", 0);
        LEVEL.put("monolithstone", 0);
        // 原作 2 级（铁镐）
        LEVEL.put("abyssal_stone", 2);
        LEVEL.put("abyssal_cobblestone", 2);
        LEVEL.put("coralium_ore", 2);
        LEVEL.put("abyssalnite_ore", 2);
        LEVEL.put("nitre_ore", 2);
        LEVEL.put("abyssal_iron_ore", 2);
        LEVEL.put("abyssal_gold_ore", 2);
        LEVEL.put("abyssal_diamond_ore", 2);
        LEVEL.put("abyssal_nitre_ore", 2);
        LEVEL.put("abyssal_abyssalnite_ore", 2);
        LEVEL.put("block_of_abyssalnite", 2);
        LEVEL.put("abyssal_stone_brick", 2);
        // 原作 3 级（钻石镐）
        LEVEL.put("coralium_infused_stone", 3);
        LEVEL.put("glowing_darkstone_bricks", 3);
        LEVEL.put("abyssal_coralium_ore", 3);
        LEVEL.put("calcified_stone", 3);
        LEVEL.put("odb_core", 3);
        LEVEL.put("altar", 3);
        // 原作 4 级（渊素镐）
        LEVEL.put("dreadstone", 4);
        LEVEL.put("dreadstone_cobblestone", 4);
        LEVEL.put("dreadstone_brick", 4);
        LEVEL.put("chiseled_dreadstone_brick", 4);
        LEVEL.put("cracked_dreadstone_brick", 4);
        LEVEL.put("dreadstone_brick_slab", 4);
        LEVEL.put("dreadstone_brick_stairs", 4);
        LEVEL.put("dreadstone_brick_fence", 4);
        LEVEL.put("dreadstone_cobblestone_slab", 4);
        LEVEL.put("dreadstone_cobblestone_stairs", 4);
        LEVEL.put("dreadstone_cobblestone_wall", 4);
        LEVEL.put("elysian_stone", 4);
        LEVEL.put("elysian_cobblestone", 4);
        LEVEL.put("elysian_cobblestone_slab", 4);
        LEVEL.put("elysian_cobblestone_stairs", 4);
        LEVEL.put("elysian_cobblestone_wall", 4);
        LEVEL.put("elysian_stone_brick", 4);
        LEVEL.put("chiseled_elysian_stone_brick", 4);
        LEVEL.put("cracked_elysian_stone_brick", 4);
        LEVEL.put("elysian_stone_brick_slab", 4);
        LEVEL.put("elysian_stone_brick_stairs", 4);
        LEVEL.put("elysian_stone_brick_fence", 4);
        LEVEL.put("dreadlands_abyssalnite_ore", 4);
        LEVEL.put("dreaded_abyssalnite_ore", 4);
        LEVEL.put("liquified_coralium_ore", 4);
        // 原作 5 级（精炼珊瑚镐）
        LEVEL.put("pearlescent_coralium_ore", 5);
        LEVEL.put("block_of_refined_coralium", 5);
        LEVEL.put("dreadlands_infused_powerstone", 5);
        // 原作 6 级（惧质镐）
        LEVEL.put("omothol_stone", 6);
        LEVEL.put("dreadium_block", 6);
        // 原作 8 级（以太镐）
        LEVEL.put("ethaxium", 8);
        LEVEL.put("ethaxium_brick", 8);
        LEVEL.put("chiseled_ethaxium_brick", 8);
        LEVEL.put("cracked_ethaxium_brick", 8);
        LEVEL.put("ethaxium_brick_slab", 8);
        LEVEL.put("ethaxium_brick_stairs", 8);
        LEVEL.put("ethaxium_fence", 8);
        LEVEL.put("ethaxium_pillar", 8);
        LEVEL.put("dark_ethaxium_brick", 8);
        LEVEL.put("chiseled_dark_ethaxium_brick", 8);
        LEVEL.put("cracked_dark_ethaxium_brick", 8);
        LEVEL.put("dark_ethaxium_brick_slab", 8);
        LEVEL.put("dark_ethaxium_brick_stairs", 8);
        LEVEL.put("dark_ethaxium_brick_fence", 8);
        LEVEL.put("dark_ethaxium_pillar", 8);
        LEVEL.put("block_of_ethaxium", 8);
        LEVEL.put("materializer", 8);
    }

    private ToolTierProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED || done) {
            return;
        }
        done = true;
        run();
    }

    private static void run() {
        Map<String, ItemStack> picks = new LinkedHashMap<>();
        picks.put("wood", new ItemStack(Items.WOODEN_PICKAXE));
        picks.put("stone", new ItemStack(Items.STONE_PICKAXE));
        picks.put("iron", new ItemStack(Items.IRON_PICKAXE));
        picks.put("diamond", new ItemStack(Items.DIAMOND_PICKAXE));
        picks.put("netherite", new ItemStack(Items.NETHERITE_PICKAXE));
        picks.put("abyssalnite", new ItemStack(ACItems.ABYSSALNITE_PICKAXE.get()));
        picks.put("refined_coralium", new ItemStack(ACItems.REFINED_CORALIUM_PICKAXE.get()));
        picks.put("dreadium", new ItemStack(ACItems.DREADIUM_PICKAXE.get()));
        picks.put("ethaxium", new ItemStack(ACItems.ETHAXIUM_PICKAXE.get()));

        Map<String, Integer> tierOf = new LinkedHashMap<>();
        tierOf.put("wood", 0);
        tierOf.put("stone", 1);
        tierOf.put("iron", 2);
        tierOf.put("diamond", 3);
        tierOf.put("netherite", 3); // 原作没有下界合金，按钻石档看（1.21 里它比钻石高半档，单独记）
        tierOf.put("abyssalnite", 4);
        tierOf.put("refined_coralium", 5);
        tierOf.put("dreadium", 6);
        tierOf.put("ethaxium", 8);

        int checked = 0;
        int diffs = 0;
        for (Map.Entry<String, Integer> e : LEVEL.entrySet()) {
            Block block = BuiltInRegistries.BLOCK.get(
                    ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, e.getKey()));
            if (block == Blocks.AIR) {
                AbyssalCraft.LOGGER.warn("[TOOLTIER] {} NOT-FOUND", e.getKey());
                continue;
            }
            BlockState state = block.defaultBlockState();
            int need = e.getValue();
            StringBuilder detail = new StringBuilder();
            boolean diff = false;
            for (Map.Entry<String, ItemStack> p : picks.entrySet()) {
                Boolean custom = TierHarvestEvents.resolve(state, p.getValue(), false);
                boolean ok = custom != null ? custom : p.getValue().isCorrectToolForDrops(state);
                // 下界合金镐原作不存在，只要它能挖 3 档及以下即可，8 档必须挖不动
                int tier = tierOf.get(p.getKey());
                boolean expect = tier >= need;
                if (p.getKey().equals("netherite")) {
                    expect = need <= 3;
                }
                detail.append(' ').append(p.getKey()).append('=').append(ok ? 1 : 0);
                if (ok != expect) {
                    diff = true;
                    detail.append("!exp").append(expect ? 1 : 0);
                }
            }
            if (diff) {
                diffs++;
            }
            checked++;
            AbyssalCraft.LOGGER.info("[TOOLTIER] {} lv={}{} => {}", e.getKey(), need, detail, diff ? "DIFF" : "OK");
        }
        AbyssalCraft.LOGGER.info("[TOOLTIER] ===== checked={} diff={} =====", checked, diffs);
    }
}
