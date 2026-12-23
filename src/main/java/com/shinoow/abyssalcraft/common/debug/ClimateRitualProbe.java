package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.ritual.NecronomiconRitual;
import com.shinoow.abyssalcraft.api.ritual.RitualRegistry;
import com.shinoow.abyssalcraft.common.ritual.RitualClimate;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 四条环境仪式（净化 / 治疫 / 清理 / 侵染）1:1 自检（{@code -Pclimateprobe=true}）。
 *
 * <p>原作这四条是同一套写法：范围 = 配置 × 8 格、逐根柱子筛群系、逐格改方块/清实体/改群系。
 * 本科之前本仓只有固定 24×4 的假效果，没有范围配置、没有群系改写。这条探针逐条跑一遍。
 *
 * <p>测试方块一律放在「当前群系确实是目标群系」的柱子上（探针先刷群系、再回读挑柱子），
 * 否则测的就不是仪式，而是探针刷群系刷得准不准。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class ClimateRitualProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.climateprobe");

    private static int pass;
    private static int fail;
    private static int startedTick = -1;

    private static final BlockPos CORRUPTION_CENTER = new BlockPos(5300, 100, 5000);
    private static final BlockPos CLEANSING_CENTER = new BlockPos(5000, 100, 5000);
    private static final BlockPos PURGING_CENTER = new BlockPos(5060, 100, 5000);
    private static final BlockPos CURING_CENTER = new BlockPos(5120, 100, 5000);
    private static final BlockPos INFESTING_CENTER = new BlockPos(5180, 100, 5000);
    private static final BlockPos CONDITION_CENTER = new BlockPos(5240, 100, 5000);

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        startedTick = event.getServer().getTickCount();
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        if (event.getServer().getTickCount() - startedTick < 40) {
            return;
        }
        startedTick = -1;
        ServerLevel level = event.getServer().overworld();
        try {
            checkRegistry();
            checkCorruption(level);
            checkCleansing(level);
            checkPurging(level);
            checkCuring(level);
            checkInfesting(level);
            checkWorldConditions(level);
        } catch (Throwable t) {
            AbyssalCraft.LOGGER.error("[CLIMATE] 探针异常", t);
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[CLIMATE] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
        event.getServer().halt(false);
    }

    // ------------------------------------------------------------ 注册表 / 配置

    private static void checkRegistry() {
        RitualRegistry registry = RitualRegistry.instance();
        NecronomiconRitual cleansing = ritual(registry, "cleansing");
        NecronomiconRitual curing = ritual(registry, "curing");
        NecronomiconRitual purging = ritual(registry, "purging");
        NecronomiconRitual infesting = ritual(registry, "infesting");

        check("registered", cleansing != null && curing != null && purging != null && infesting != null,
                "四条环境仪式都在注册表里");
        if (cleansing == null || curing == null || purging == null || infesting == null) {
            return;
        }
        check("levels", cleansing.getBookType() == 1 && curing.getBookType() == 4
                        && purging.getBookType() == 2 && infesting.getBookType() == 3,
                "书等级 1/4/2/3（原作 NecronomiconRitual 子类）");
        check("pe", cleansing.getRequiredEnergy() == 10000F && curing.getRequiredEnergy() == 20000F
                        && purging.getRequiredEnergy() == 10000F && infesting.getRequiredEnergy() == 10000F,
                "PE 10000/20000/10000/10000");
        check("world_conditions", cleansing.getWorldCondition() != null && curing.getWorldCondition() != null
                        && purging.getWorldCondition() != null && infesting.getWorldCondition() != null,
                "四条都挂了群系前置条件（原作 canCompleteRitual）");

        check("range_defaults", ACConfig.cleansingRitualRange() == 32 && ACConfig.purgingRitualRange() == 32
                        && ACConfig.curingRitualRange() == 32 && ACConfig.infestingRitualRange() == 32,
                "范围配置默认 32 区块（= 256 格）");
        ACConfig.CLEANSING_RITUAL_RANGE.set(1);
        ACConfig.PURGING_RITUAL_RANGE.set(1);
        ACConfig.CURING_RITUAL_RANGE.set(1);
        ACConfig.INFESTING_RITUAL_RANGE.set(1);
        check("range_wired", ACConfig.cleansingRitualRange() == 1 && ACConfig.purgingRitualRange() == 1
                        && ACConfig.curingRitualRange() == 1 && ACConfig.infestingRitualRange() == 1,
                "范围配置已被仪式读到（探针改成 1，等于 ±8 格）");
    }

    // ------------------------------------------------------------ 净化

    private static void checkCorruption(ServerLevel level) {
        NecronomiconRitual ritual = ritual(RitualRegistry.instance(), "corruption");
        if (ritual == null) {
            return;
        }
        // 范围配置默认 32 区块 → 513×513 列，会超出同步上限被丢进异步队列，探针同 tick 读不到；这里也压到 1 区块
        ACConfig.CORRUPTION_RITUAL_RANGE.set(1);
        BlockPos center = CORRUPTION_CENTER;
        // 先单测映射函数本身（排除「范围/群系筛选没跑」与「映射写错」两种原因）
        var mappedStone = com.shinoow.abyssalcraft.common.ritual.RitualEffects.corruptionTarget(Blocks.STONE.defaultBlockState(), false);
        check("corruption_target_stone", mappedStone != null && mappedStone.is(ACBlocks.DARKSTONE.get()),
                "映射函数：石头 → " + mappedStone);
        var centerBiome = level.getNoiseBiome(center.getX() >> 2, center.getY() >> 2, center.getZ() >> 2);
        check("corruption_filter_probe", RitualClimate.is(centerBiome, "minecraft:plains"),
                "中心群系容器 = " + centerBiome.unwrapKey().map(k -> k.location().toString()).orElse("?"));
        List<BlockPos> columns = prepareColumns(level, center, 8, RitualClimate.vanityBiome(level, "minecraft:plains"));
        check("corruption_fixture", columns.size() >= 14,
                "群系刷写可用（±8 内 " + columns.size() + " 根柱子读到 plains）");
        if (columns.size() < 14) {
            return;
        }
        BlockPos stone = columns.get(0);
        BlockPos cobble = columns.get(1);
        BlockPos brick = columns.get(2);
        BlockPos chiseled = columns.get(3);
        BlockPos cracked = columns.get(4);
        BlockPos leaves = columns.get(5);
        BlockPos log = columns.get(6);
        BlockPos slab = columns.get(7);
        BlockPos planks = columns.get(8);
        BlockPos stairs = columns.get(9);
        BlockPos fence = columns.get(10);
        BlockPos altar = columns.get(11);
        BlockPos grass = columns.get(12);

        level.setBlock(stone, Blocks.STONE.defaultBlockState(), 2);
        level.setBlock(cobble, Blocks.COBBLESTONE.defaultBlockState(), 2);
        level.setBlock(brick, Blocks.STONE_BRICKS.defaultBlockState(), 2);
        level.setBlock(chiseled, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 2);
        level.setBlock(cracked, Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), 2);
        level.setBlock(leaves, Blocks.OAK_LEAVES.defaultBlockState(), 2);
        level.setBlock(log, Blocks.OAK_LOG.defaultBlockState()
                .setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS,
                        net.minecraft.core.Direction.Axis.X), 2);
        level.setBlock(slab, Blocks.STONE_BRICK_SLAB.defaultBlockState()
                .setValue(net.minecraft.world.level.block.SlabBlock.TYPE,
                        net.minecraft.world.level.block.state.properties.SlabType.TOP), 2);
        level.setBlock(planks, Blocks.OAK_PLANKS.defaultBlockState(), 2);
        level.setBlock(stairs, Blocks.OAK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, net.minecraft.core.Direction.EAST)
                .setValue(StairBlock.HALF, Half.TOP), 2);
        level.setBlock(fence, Blocks.OAK_FENCE.defaultBlockState(), 2);
        level.setBlock(altar, ACBlocks.RITUAL_ALTAR.get().defaultBlockState(), 2);
        level.setBlock(grass, Blocks.GRASS_BLOCK.defaultBlockState(), 2);

        ritual.getAction().complete(level, center, null, net.minecraft.world.item.ItemStack.EMPTY);

        check("corruption_stone", level.getBlockState(stone).is(ACBlocks.DARKSTONE.get()),
                "石头 → 暗石（实际 " + level.getBlockState(stone) + "）");
        check("corruption_cobblestone", level.getBlockState(cobble).is(ACBlocks.DARKSTONE_COBBLESTONE.get()),
                "圆石 → 暗石圆石");
        check("corruption_brick", level.getBlockState(brick).is(ACBlocks.DARKSTONE_BRICK.get()),
                "石砖 → 暗石砖");
        check("corruption_chiseled", level.getBlockState(chiseled).is(ACBlocks.CHISELED_DARKSTONE_BRICK.get()),
                "雕纹石砖 → 雕纹暗石砖");
        check("corruption_cracked", level.getBlockState(cracked).is(ACBlocks.CRACKED_DARKSTONE_BRICK.get()),
                "裂纹石砖 → 裂纹暗石砖");
        check("corruption_leaves", level.getBlockState(leaves).is(ACBlocks.DARKLANDS_OAK_LEAVES.get()),
                "橡木树叶 → 黑地橡树叶");
        BlockState logState = level.getBlockState(log);
        check("corruption_log", logState.is(ACBlocks.DARKLANDS_OAK_LOG.get())
                        && logState.getValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS)
                        == net.minecraft.core.Direction.Axis.X,
                "橡木原木 → 黑地橡木（轴向保留）");
        BlockState slabState = level.getBlockState(slab);
        check("corruption_slab", slabState.is(ACBlocks.DARKSTONE_BRICK_SLAB.get())
                        && slabState.getValue(net.minecraft.world.level.block.SlabBlock.TYPE)
                        == net.minecraft.world.level.block.state.properties.SlabType.TOP,
                "石砖台阶 → 暗石砖台阶（TOP 保留）");
        check("corruption_planks", level.getBlockState(planks).is(ACBlocks.DARKLANDS_OAK_PLANKS.get()),
                "橡木木板 → 黑地橡木木板");
        BlockState stairState = level.getBlockState(stairs);
        check("corruption_stairs", stairState.is(ACBlocks.DARKLANDS_OAK_STAIRS.get())
                        && stairState.getValue(StairBlock.FACING) == net.minecraft.core.Direction.EAST
                        && stairState.getValue(StairBlock.HALF) == Half.TOP,
                "橡木楼梯 → 黑地橡木楼梯（朝向/半砖保留）");
        check("corruption_fence", level.getBlockState(fence).is(ACBlocks.DARKLANDS_OAK_FENCE.get()),
                "橡木栅栏 → 黑地橡木栅栏");
        check("corruption_altar", level.getBlockState(altar).is(ACBlocks.RITUAL_ALTAR_DARKSTONE.get()),
                "仪式石台 → 暗石石台");
        check("corruption_grass_untouched", level.getBlockState(grass).is(Blocks.GRASS_BLOCK),
                "草方块不在原作的替换表里，必须原样保留");
        var biome = level.getNoiseBiome(stone.getX() >> 2, stone.getY() >> 2, stone.getZ() >> 2);
        check("corruption_biome", RitualClimate.is(biome, "darklands", "darklands_plains"),
                "群系 plains → 暗黑之地（实际 "
                        + biome.unwrapKey().map(k -> k.location().toString()).orElse("?") + "）");
    }

    // ------------------------------------------------------------ 净化

    private static void checkCleansing(ServerLevel level) {
        NecronomiconRitual ritual = ritual(RitualRegistry.instance(), "cleansing");
        if (ritual == null) {
            return;
        }
        BlockPos center = CLEANSING_CENTER;
        List<BlockPos> columns = prepareColumns(level, center, 8, RitualClimate.biome(level, "darklands_plains"));
        check("cleansing_fixture", columns.size() >= 40,
                "群系刷写可用（±8 内 " + columns.size() + " 根柱子读到 darklands_plains）");
        if (columns.size() < 8) {
            return;
        }
        BlockPos darkstone = columns.get(0);
        BlockPos brick = columns.get(1);
        BlockPos stairs = columns.get(2);
        BlockPos ore = columns.get(3);
        BlockPos outside = center.offset(20, 0, 20);

        level.setBlock(darkstone, ACBlocks.DARKSTONE.get().defaultBlockState(), 2);
        level.setBlock(brick, ACBlocks.DARKSTONE_BRICK.get().defaultBlockState(), 2);
        level.setBlock(stairs, ACBlocks.DARKSTONE_BRICK_STAIRS.get().defaultBlockState()
                .setValue(StairBlock.FACING, net.minecraft.core.Direction.EAST)
                .setValue(StairBlock.HALF, Half.TOP), 2);
        level.setBlock(ore, ACBlocks.ABYSSALNITE_ORE.get().defaultBlockState(), 2);
        level.setBlock(outside, ACBlocks.DARKSTONE.get().defaultBlockState(), 2);

        ritual.getAction().complete(level, center, null, net.minecraft.world.item.ItemStack.EMPTY);

        check("cleansing_darkstone", level.getBlockState(darkstone).is(Blocks.STONE),
                "暗石 → 石头（实际 " + level.getBlockState(darkstone) + "）");
        check("cleansing_brick", level.getBlockState(brick).is(Blocks.STONE_BRICKS),
                "暗石砖 → 石砖（实际 " + level.getBlockState(brick) + "）");
        BlockState stairState = level.getBlockState(stairs);
        check("cleansing_stairs", stairState.is(Blocks.STONE_BRICK_STAIRS)
                        && stairState.getValue(StairBlock.FACING) == net.minecraft.core.Direction.EAST
                        && stairState.getValue(StairBlock.HALF) == Half.TOP,
                "暗石砖楼梯 → 石砖楼梯，朝向与半砖属性保留");
        check("cleansing_ore", level.getBlockState(ore).is(Blocks.IRON_ORE),
                "深渊镍矿 → 铁矿（原作映射）");
        check("cleansing_radius", level.getBlockState(outside).is(ACBlocks.DARKSTONE.get()),
                "±8 格之外的暗石不动（范围 = 配置 × 8）");
        check("cleansing_biome", RitualClimate.is(level.getNoiseBiome(darkstone.getX() >> 2, darkstone.getY() >> 2, darkstone.getZ() >> 2), "minecraft:plains"),
                "群系 darklands_plains → plains（level "
                        + level.getNoiseBiome(darkstone.getX() >> 2, darkstone.getY() >> 2, darkstone.getZ() >> 2).unwrapKey().map(k -> k.location().toString()).orElse("?")
                        + " / 容器 " + rawBiome(level, darkstone) + "）");
    }

    // ------------------------------------------------------------ 清理

    private static void checkPurging(ServerLevel level) {
        NecronomiconRitual ritual = ritual(RitualRegistry.instance(), "purging");
        if (ritual == null) {
            return;
        }
        BlockPos center = PURGING_CENTER;
        List<BlockPos> columns = prepareColumns(level, center, 8, RitualClimate.biome(level, "dreadlands"));
        if (columns.size() < 8) {
            check("purging_fixture", false, "测试柱子不够（" + columns.size() + "）");
            return;
        }
        BlockPos stone = columns.get(0);
        BlockPos torch = columns.get(1);
        BlockPos bedrock = columns.get(2);
        BlockPos chest = columns.get(3);

        level.setBlock(stone, Blocks.STONE.defaultBlockState(), 2);
        level.setBlock(torch, Blocks.TORCH.defaultBlockState(), 2);
        level.setBlock(bedrock, Blocks.BEDROCK.defaultBlockState(), 2);
        level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 2);

        Pig pig = EntityType.PIG.create(level);
        if (pig != null) {
            BlockPos home = columns.get(4);
            pig.moveTo(home.getX() + 0.5D, home.getY(), home.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(pig);
        }

        ritual.getAction().complete(level, center, null, net.minecraft.world.item.ItemStack.EMPTY);

        check("purging_calcified", level.getBlockState(stone).is(ACBlocks.CALCIFIED_STONE.get()),
                "恐惧之地柱子里的石头 → 钙化石（实际 " + level.getBlockState(stone) + "）");
        check("purging_passable", level.getBlockState(torch).isAir(),
                "非满方块（火把）→ 空气（实际 " + level.getBlockState(torch) + "）");
        check("purging_bedrock", level.getBlockState(bedrock).is(Blocks.BEDROCK),
                "不可破坏方块（基岩）保留");
        check("purging_block_entity", level.getBlockState(chest).is(Blocks.CHEST),
                "带方块实体的方块（箱子）保留");
        check("purging_entities", pig == null || pig.isRemoved(),
                "柱子范围内的非玩家活体被清掉");
        check("purging_biome", RitualClimate.is(level.getNoiseBiome(stone.getX() >> 2, stone.getY() >> 2, stone.getZ() >> 2), "purged"),
                "群系 → purged");
    }

    // ------------------------------------------------------------ 治疫

    private static void checkCuring(ServerLevel level) {
        NecronomiconRitual ritual = ritual(RitualRegistry.instance(), "curing");
        if (ritual == null) {
            return;
        }
        BlockPos center = CURING_CENTER;
        List<BlockPos> columns = prepareColumns(level, center, 8, RitualClimate.biome(level, "dreadlands"));
        if (columns.size() < 8) {
            check("curing_fixture", false, "测试柱子不够（" + columns.size() + "）");
            return;
        }
        BlockPos target = columns.get(0);
        level.setBlock(target, Blocks.STONE.defaultBlockState(), 2);

        try {
            ACConfig.DREAD_PLAGUE_CARRIER_LIST.set(List.of("minecraft:pig"));
        } catch (Throwable ignored) {
            // 配置项只读时跳过携带者断言
        }
        Pig carrier = EntityType.PIG.create(level);
        if (carrier != null) {
            BlockPos home = columns.get(1);
            carrier.moveTo(home.getX() + 0.5D, home.getY(), home.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(carrier);
        }

        ritual.getAction().complete(level, center, null, net.minecraft.world.item.ItemStack.EMPTY);

        check("curing_biome", !RitualClimate.is(level.getNoiseBiome(target.getX() >> 2, target.getY() >> 2, target.getZ() >> 2), "dreadlands"),
                "恐惧之地群系被换成邻近的普通群系（实际 "
                        + level.getNoiseBiome(target.getX() >> 2, target.getY() >> 2, target.getZ() >> 2).unwrapKey().map(k -> k.location().toString()).orElse("?") + "）");
        check("curing_carrier", carrier == null || carrier.isRemoved(),
                "配置里的瘟疫携带者被清掉（原作 onKillCommand）");
    }

    // ------------------------------------------------------------ 侵染

    private static void checkInfesting(ServerLevel level) {
        NecronomiconRitual ritual = ritual(RitualRegistry.instance(), "infesting");
        if (ritual == null) {
            return;
        }
        BlockPos center = INFESTING_CENTER;
        List<BlockPos> columns = prepareColumns(level, center, 8,
                RitualClimate.vanityBiome(level, "minecraft:swamp"));
        if (columns.size() < 8) {
            check("infesting_fixture", false, "测试柱子不够（" + columns.size() + "）");
            return;
        }
        BlockPos inSwamp = columns.get(0);

        ritual.getAction().complete(level, center, null, net.minecraft.world.item.ItemStack.EMPTY);

        check("infesting_biome", RitualClimate.is(level.getNoiseBiome(inSwamp.getX() >> 2, inSwamp.getY() >> 2, inSwamp.getZ() >> 2), "cor_swamp"),
                "沼泽群系 → 腐化沼泽（实际 "
                        + level.getNoiseBiome(inSwamp.getX() >> 2, inSwamp.getY() >> 2, inSwamp.getZ() >> 2).unwrapKey().map(k -> k.location().toString()).orElse("?") + "）");
    }

    // ------------------------------------------------------------ 群系前置条件

    private static void checkWorldConditions(ServerLevel level) {
        NecronomiconRitual cleansing = ritual(RitualRegistry.instance(), "cleansing");
        NecronomiconRitual infesting = ritual(RitualRegistry.instance(), "infesting");
        if (cleansing == null || infesting == null) {
            return;
        }
        BlockPos plainsSpot = CONDITION_CENTER;
        prepareColumns(level, plainsSpot, 24, RitualClimate.vanityBiome(level, "minecraft:plains"));
        check("condition_false", !cleansing.getWorldCondition().test(level, plainsSpot)
                        && !infesting.getWorldCondition().test(level, plainsSpot),
                "周围没有暗黑之地/沼泽时，仪式拒绝启动");

        BlockPos darkSpot = plainsSpot.offset(0, 0, 60);
        prepareColumns(level, darkSpot, 24, RitualClimate.biome(level, "darklands_forest"));
        check("condition_true", cleansing.getWorldCondition().test(level, darkSpot),
                "周围有暗黑之地群系时，净化仪式可以启动");
    }

    // ------------------------------------------------------------ 工具

    private static NecronomiconRitual ritual(RitualRegistry registry, String path) {
        return registry.getById(ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, path));
    }

    /**
     * 把 {@code ±radius} 范围刷成指定群系再回读，返回「确实读得到该群系」的柱子（并顺手清成空气）。
     */
    private static List<BlockPos> prepareColumns(ServerLevel level, BlockPos center, int radius,
                                                 Holder<Biome> biome) {
        forceLoad(level, center, radius + 4);
        paintCircle(level, center, radius + 4, biome);
        List<BlockPos> matched = new ArrayList<>();
        for (int dx = -radius; dx <= radius; ++dx) {
            for (int dz = -radius; dz <= radius; ++dz) {
                BlockPos column = center.offset(dx, 0, dz);
                if (level.getNoiseBiome(column.getX() >> 2, column.getY() >> 2, column.getZ() >> 2)
                        .unwrapKey().equals(biome.unwrapKey())) {
                    matched.add(column);
                    level.setBlock(column, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        return matched;
    }

    private static void paintCircle(ServerLevel level, BlockPos center, int radius, Holder<Biome> biome) {
        for (int dx = -radius; dx <= radius; ++dx) {
            for (int dz = -radius; dz <= radius; ++dz) {
                RitualClimate.setBiome(level, center.offset(dx, 0, dz), biome);
            }
        }
    }

    private static void forceLoad(ServerLevel level, BlockPos center, int radius) {
        int minX = (center.getX() - radius) >> 4;
        int maxX = (center.getX() + radius) >> 4;
        int minZ = (center.getZ() - radius) >> 4;
        int maxZ = (center.getZ() + radius) >> 4;
        for (int cx = minX; cx <= maxX; ++cx) {
            for (int cz = minZ; cz <= maxZ; ++cz) {
                level.getChunk(cx, cz, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, true);
            }
        }
    }

    private static String rawBiome(ServerLevel level, BlockPos pos) {
        var chunk = level.getChunkAt(pos);
        var section = chunk.getSection(chunk.getSectionIndex(pos.getY()));
        return section.getBiomes().get((pos.getX() >> 2) & 3, (pos.getY() >> 2) & 3, (pos.getZ() >> 2) & 3)
                .unwrapKey().map(k -> k.location().toString()).orElse("?");
    }

    private static void check(String name, boolean condition, String note) {
        if (condition) {
            ++pass;
            AbyssalCraft.LOGGER.info("[CLIMATE][PASS] {} - {}", name, note);
        } else {
            ++fail;
            AbyssalCraft.LOGGER.error("[CLIMATE][FAIL] {} - {}", name, note);
        }
    }
}
