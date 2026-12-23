package com.shinoow.abyssalcraft.common.debug;

import java.util.ArrayList;
import java.util.List;

import com.shinoow.abyssalcraft.AbyssalCraft;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 50 批自检：方块工具标签。
 * <p>
 * 1.21 里「必须用正确工具才掉落」的方块（{@code requiresCorrectToolForDrops()}）如果没有进
 * {@code mineable/pickaxe} 这类标签，用镐挖也**什么都不掉**。这个探针把本模组所有需要正确工具的方块
 * 连同「铁镐 / 铁铲 / 铁斧是否算正确工具」一起打到日志，用来生成/核对标签文件。
 */
@EventBusSubscriber(modid = "abyssalcraft")
public final class BlockTagProbe {

    private static int pass;
    private static int fail;

    private BlockTagProbe() {
    }

    private static void expect(String name, boolean ok, String detail) {
        if (ok) {
            pass++;
            System.out.println("[PASS] " + name + (detail.isEmpty() ? "" : " -> " + detail));
        } else {
            fail++;
            System.out.println("[FAIL] " + name + (detail.isEmpty() ? "" : " -> " + detail));
        }
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.blocktagprobe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        System.out.println("[BLOCKTAG] ===== 方块工具标签自检 =====");

        ItemStack woodPickaxe = new ItemStack(Items.WOODEN_PICKAXE);
        ItemStack stonePickaxe = new ItemStack(Items.STONE_PICKAXE);
        ItemStack pickaxe = new ItemStack(Items.IRON_PICKAXE);
        ItemStack diamondPickaxe = new ItemStack(Items.DIAMOND_PICKAXE);
        ItemStack netheritePickaxe = new ItemStack(Items.NETHERITE_PICKAXE);
        ItemStack shovel = new ItemStack(Items.IRON_SHOVEL);
        ItemStack diamondShovel = new ItemStack(Items.DIAMOND_SHOVEL);
        ItemStack axe = new ItemStack(Items.IRON_AXE);
        List<String> requiringTool = new ArrayList<>();
        int noDropTotal = 0;

        for (Block block : BuiltInRegistries.BLOCK) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            if (!id.getNamespace().equals(AbyssalCraft.MOD_ID)) {
                continue;
            }
            BlockState state = block.defaultBlockState();
            if (!state.requiresCorrectToolForDrops()) {
                continue;
            }
            boolean wood = woodPickaxe.isCorrectToolForDrops(state);
            boolean stone = stonePickaxe.isCorrectToolForDrops(state);
            boolean pick = pickaxe.isCorrectToolForDrops(state);
            boolean diamond = diamondPickaxe.isCorrectToolForDrops(state);
            boolean netherite = netheritePickaxe.isCorrectToolForDrops(state);
            boolean dig = shovel.isCorrectToolForDrops(state);
            boolean digDiamond = diamondShovel.isCorrectToolForDrops(state);
            boolean chop = axe.isCorrectToolForDrops(state);
            requiringTool.add(id.getPath());
            if (!wood && !stone && !pick && !diamond && !netherite && !dig && !digDiamond && !chop) {
                noDropTotal++;
            }
            System.out.println("[TAGDUMP] " + id.getPath()
                    + " wood=" + wood + " stone=" + stone + " iron=" + pick
                    + " diamond=" + diamond + " netherite=" + netherite
                    + " shovel=" + dig + " diamond_shovel=" + digDiamond + " axe=" + chop);
        }

        System.out.println("[BLOCKTAG] 需要正确工具的方块=" + requiringTool.size() + "，任何原版工具都不算正确（挖了不掉）=" + noDropTotal);
        expect("every_tool_block_has_a_correct_tool", noDropTotal == 0, "no_drop=" + noDropTotal);

        // 分级断言：等级取自原作 BlockHandler / BlockACStone 枚举
        expect("darkstone_wooden_pickaxe", woodPickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE.get().defaultBlockState()), "原作 level 0");
        expect("abyssal_stone_iron_only", pickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.ABYSSAL_STONE.get().defaultBlockState())
                && !woodPickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.ABYSSAL_STONE.get().defaultBlockState()), "原作 level 2 / 铁镐");
        expect("coralium_ore_iron", pickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.CORALIUM_ORE.get().defaultBlockState()), "原作 BlockACOre(2)");
        expect("abyssal_coralium_ore_diamond", diamondPickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.ABYSSAL_CORALIUM_ORE.get().defaultBlockState())
                && !pickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.ABYSSAL_CORALIUM_ORE.get().defaultBlockState()), "原作 BlockACOre(3) / 钻石镐");
        expect("dreadstone_diamond", diamondPickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.DREADSTONE.get().defaultBlockState())
                && !pickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.DREADSTONE.get().defaultBlockState()), "原作 level 4 / 钻石镐");
        expect("crystallizer_pickaxe", pickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.CRYSTALLIZER.get().defaultBlockState()), "机器 pickaxe 0");
        expect("psdl_diamond", diamondPickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.DREADLANDS_INFUSED_POWERSTONE.get().defaultBlockState())
                && !woodPickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.DREADLANDS_INFUSED_POWERSTONE.get().defaultBlockState()), "原作 BlockPSDL level 5");
        expect("abyssal_sand_shovel_only", shovel.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.ABYSSAL_SAND.get().defaultBlockState())
                && !pickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.ABYSSAL_SAND.get().defaultBlockState()), "原作 BlockAbyssalSand / Material.SAND");
        expect("altar_diamond", diamondPickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.ALTAR.get().defaultBlockState())
                && !woodPickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.ALTAR.get().defaultBlockState()), "原作 BlockAltar pickaxe 3");
        expect("ritual_altar_wood", woodPickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.RITUAL_ALTAR_DARKSTONE.get().defaultBlockState()), "原作 BlockRitualAltar pickaxe 0");
        expect("dreadium_block_diamond", diamondPickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.DREADIUM_BLOCK.get().defaultBlockState())
                && !pickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.DREADIUM_BLOCK.get().defaultBlockState()), "原作 IngotBlock DREADIUM level 6");
        expect("tombstone_ethaxium_wood", woodPickaxe.isCorrectToolForDrops(
                com.shinoow.abyssalcraft.registry.ACBlocks.TOMBSTONE_ETHAXIUM.get().defaultBlockState()), "原作 BlockTombstone 无等级");

        // 第 53 批：木类方块要进 mineable/axe（斧头加速）、树叶进 mineable/hoe
        BlockState planks = com.shinoow.abyssalcraft.registry.ACBlocks.DARKLANDS_OAK_PLANKS.get().defaultBlockState();
        BlockState dreadPlanks = com.shinoow.abyssalcraft.registry.ACBlocks.DREADWOOD_PLANKS.get().defaultBlockState();
        BlockState leaves = com.shinoow.abyssalcraft.registry.ACBlocks.DREADWOOD_LEAVES.get().defaultBlockState();
        BlockState log = com.shinoow.abyssalcraft.registry.ACBlocks.DREADWOOD_LOG.get().defaultBlockState();
        expect("planks_in_mineable_axe", planks.is(BlockTags.MINEABLE_WITH_AXE) && dreadPlanks.is(BlockTags.MINEABLE_WITH_AXE),
                "darklands/dreadwood planks");
        expect("log_in_mineable_axe", log.is(BlockTags.MINEABLE_WITH_AXE), "dreadwood_log");
        expect("leaves_in_mineable_hoe", leaves.is(BlockTags.MINEABLE_WITH_HOE), "dreadwood_leaves");
        expect("axe_faster_than_hand", axe.getDestroySpeed(planks) > 1.0F && axe.getDestroySpeed(planks) > new ItemStack(Items.AIR).getDestroySpeed(planks),
                "iron_axe=" + axe.getDestroySpeed(planks));
        expect("axe_speed_matches_vanilla_oak", Math.abs(axe.getDestroySpeed(planks)
                - axe.getDestroySpeed(net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState())) < 0.01F,
                "与原版橡木木板一致");
        expect("wood_hardness_matches_original", Math.abs(planks.getDestroySpeed(server.overworld(), net.minecraft.core.BlockPos.ZERO) - 2.0F) < 0.01F
                && Math.abs(log.getDestroySpeed(server.overworld(), net.minecraft.core.BlockPos.ZERO) - 2.0F) < 0.01F
                && Math.abs(leaves.getDestroySpeed(server.overworld(), net.minecraft.core.BlockPos.ZERO) - 0.2F) < 0.01F,
                "planks=" + planks.getDestroySpeed(server.overworld(), net.minecraft.core.BlockPos.ZERO)
                        + " log=" + log.getDestroySpeed(server.overworld(), net.minecraft.core.BlockPos.ZERO)
                        + " leaves=" + leaves.getDestroySpeed(server.overworld(), net.minecraft.core.BlockPos.ZERO));

        System.out.println("[SUMMARY] PASS=" + pass + " FAIL=" + fail);
        System.out.println("[BLOCKTAG] ===== 结束 =====");
        server.halt(false);
    }
}
