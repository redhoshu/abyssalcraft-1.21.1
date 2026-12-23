package com.shinoow.abyssalcraft.common.debug;

import java.util.List;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 55 批自检（{@code -Pblockdropprobe=true}）：方块掉落物实测。
 * <p>
 * 直接把每个方块在「无附魔铁镐 / 精准采集铁镐」下真正会掉出来的物品算一遍（走的是 1.21 的
 * loot table 管线，不是读 json），用来核对原作 {@code getItemDropped} / {@code quantityDropped}：
 * 矿石掉宝石、石头掉圆石、棺石与刷怪器什么都不掉、带内部数据的机器掉自身等。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class BlockDropProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.blockdropprobe");

    private static int pass;
    private static int fail;

    private BlockDropProbe() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        BlockPos pos = BlockPos.ZERO;
        ItemStack pick = new ItemStack(Items.IRON_PICKAXE);
        ItemStack diamondPick = new ItemStack(Items.DIAMOND_PICKAXE);
        ItemStack silkPick = new ItemStack(Items.IRON_PICKAXE);
        silkPick.enchant(level.registryAccess().holderOrThrow(Enchantments.SILK_TOUCH), 1);

        AbyssalCraft.LOGGER.info("[BLOCKDROP] ===== 方块掉落实测 =====");

        // 矿石：非精准采矿 → 掉材料；精准采集 → 掉方块本身
        expect("coralium_ore -> coralium_gem", drop(level, pos, ACBlocks.CORALIUM_ORE.get(), pick), ACItems.CORALIUM_GEM.get(), 1, 3);
        expect("coralium_ore+silk -> self", drop(level, pos, ACBlocks.CORALIUM_ORE.get(), silkPick), ACBlocks.CORALIUM_ORE.get().asItem(), 1, 1);
        expect("abyssal_coralium_ore -> coralium_gem", drop(level, pos, ACBlocks.ABYSSAL_CORALIUM_ORE.get(), diamondPick), ACItems.CORALIUM_GEM.get(), 1, 3);
        expect("pearlescent_coralium_ore -> coralium_pearl", drop(level, pos, ACBlocks.PEARLESCENT_CORALIUM_ORE.get(), diamondPick), ACItems.CORALIUM_PEARL.get(), 1, 2);
        expect("abyssal_diamond_ore -> diamond", drop(level, pos, ACBlocks.ABYSSAL_DIAMOND_ORE.get(), diamondPick), Items.DIAMOND, 1, 1);
        expect("nitre_ore -> nitre", drop(level, pos, ACBlocks.NITRE_ORE.get(), pick), ACItems.NITRE.get(), 1, 3);
        expect("coralium_infused_stone -> coralium_pearl", drop(level, pos, ACBlocks.CORALIUM_INFUSED_STONE.get(), pick), ACItems.CORALIUM_PEARL.get(), 1, 1);

        // 石头 → 圆石变体
        expect("darkstone -> darkstone_cobblestone", drop(level, pos, ACBlocks.DARKSTONE.get(), pick), ACBlocks.DARKSTONE_COBBLESTONE.get().asItem(), 1, 1);
        expect("abyssal_stone -> abyssal_cobblestone", drop(level, pos, ACBlocks.ABYSSAL_STONE.get(), pick), ACBlocks.ABYSSAL_COBBLESTONE.get().asItem(), 1, 1);
        expect("dreadstone -> dreadstone_cobblestone", drop(level, pos, ACBlocks.DREADSTONE.get(), diamondPick), ACBlocks.DREADSTONE_COBBLESTONE.get().asItem(), 1, 1);
        expect("omothol_stone -> self", drop(level, pos, ACBlocks.OMOTHOL_STONE.get(), diamondPick), ACBlocks.OMOTHOL_STONE.get().asItem(), 1, 1);

        // 原作明确「什么都不掉」的方块
        expect("tombstone_darkstone -> nothing", drop(level, pos, ACBlocks.TOMBSTONE_DARKSTONE.get(), diamondPick), null, 0, 0);
        expect("tombstone_ethaxium -> nothing", drop(level, pos, ACBlocks.TOMBSTONE_ETHAXIUM.get(), diamondPick), null, 0, 0);
        expect("chagaroth_spawner -> nothing", drop(level, pos, ACBlocks.CHAGAROTH_SPAWNER.get(), diamondPick), null, 0, 0);
        expect("shoggoth_ooze -> nothing", drop(level, pos, ACBlocks.SHOGGOTH_OOZE.get(), pick), null, 0, 0);

        // 结构部件掉基础方块
        expect("multi_block -> monolithstone", drop(level, pos, ACBlocks.MULTI_BLOCK.get(), pick), ACBlocks.MONOLITHSTONE.get().asItem(), 1, 1);
        expect("sealing_lock -> chiseled_elysian_brick", drop(level, pos, ACBlocks.SEALING_LOCK.get(), diamondPick), ACBlocks.CHISELED_ELYSIAN_STONE_BRICK.get().asItem(), 1, 1);
        expect("unchained_portal_anchor -> omothol_stone", drop(level, pos, ACBlocks.UNCHAINED_PORTAL_ANCHOR.get(), diamondPick), ACBlocks.OMOTHOL_STONE.get().asItem(), 1, 1);

        // 机器掉自身
        expect("crystallizer -> self", drop(level, pos, ACBlocks.CRYSTALLIZER.get(), pick), ACBlocks.CRYSTALLIZER.get().asItem(), 1, 1);
        expect("materializer -> self", drop(level, pos, ACBlocks.MATERIALIZER.get(), diamondPick), ACBlocks.MATERIALIZER.get().asItem(), 1, 1);

        // 钙化石：随机掉结晶或碎片，各 1-3
        List<ItemStack> calcified = drop(level, pos, ACBlocks.CALCIFIED_STONE.get(), diamondPick);
        boolean calcifiedOk = calcified.size() == 1 && isCalcifiedDrop(calcified.get(0)) && calcified.get(0).getCount() >= 1;
        report("calcified_stone -> calcium crystal/shard", calcifiedOk, describe(calcified));

        AbyssalCraft.LOGGER.info("[BLOCKDROP] [SUMMARY] PASS={} FAIL={}", pass, fail);
        server.halt(false);
    }

    private static boolean isCalcifiedDrop(ItemStack stack) {
        String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return id.equals("calcium_crystal") || id.equals("calcium_crystal_shard");
    }
    private static List<ItemStack> drop(ServerLevel level, BlockPos pos, Block block, ItemStack tool) {
        BlockState state = block.defaultBlockState();
        return Block.getDrops(state, level, pos, null, null, tool);
    }

    private static boolean empty(List<ItemStack> drops) {
        return drops.isEmpty() || drops.stream().allMatch(ItemStack::isEmpty);
    }

    private static void expect(String name, List<ItemStack> drops, net.minecraft.world.item.Item item, int min, int max) {
        boolean ok;
        if (item == null) {
            ok = empty(drops);
        } else {
            ok = drops.size() == 1 && drops.get(0).is(item)
                    && drops.get(0).getCount() >= min && drops.get(0).getCount() <= max;
        }
        report(name, ok, describe(drops));
    }

    private static String describe(List<ItemStack> drops) {
        StringBuilder sb = new StringBuilder("[");
        for (ItemStack stack : drops) {
            sb.append(stack.getItem()).append('x').append(stack.getCount()).append(' ');
        }
        return sb.append(']').toString();
    }

    private static void report(String name, boolean ok, String detail) {
        if (ok) {
            pass++;
        } else {
            fail++;
            AbyssalCraft.LOGGER.warn("[BLOCKDROP] [FAIL] {} -> {}", name, detail);
        }
    }
}
