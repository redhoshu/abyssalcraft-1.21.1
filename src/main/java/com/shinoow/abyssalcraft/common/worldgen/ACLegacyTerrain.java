package com.shinoow.abyssalcraft.common.worldgen;

import com.shinoow.abyssalcraft.registry.ACBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * 原作里没有模板、纯算法生成的地形特征。
 * <p>
 * 对应 1.12.2 的 {@code WorldGenAbyssalStalagmite}、{@code WorldGenDreadlandsStalagmite}
 * 与 {@code WorldGenAbyLake}（深渊石湖 / 液态珊瑚湖）。
 */
public final class ACLegacyTerrain {

    private ACLegacyTerrain() {
    }

    private static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (pos.getY() < level.getMinBuildHeight() || pos.getY() >= level.getMaxBuildHeight()) {
            return;
        }
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
    }

    private static boolean isBiome(WorldGenLevel level, BlockPos pos, String path) {
        return level.getBiome(pos).unwrapKey()
                .map(key -> key.location().getNamespace().equals("abyssalcraft")
                        && key.location().getPath().equals(path))
                .orElse(false);
    }

    /** 原作 {@code ACBiomes.darklands}：本仓对应黑暗之地维度的全部群系。 */
    private static boolean isDarklands(WorldGenLevel level, BlockPos pos) {
        return level.getBiome(pos).unwrapKey()
                .map(key -> key.location().getNamespace().equals("abyssalcraft")
                        && (key.location().getPath().startsWith("darklands")
                        || key.location().getPath().equals("dark_realm")))
                .orElse(false);
    }

    /** 往同一区块内落一串方块（原作 {@code placeBlocks}）。 */
    private static void column(WorldGenLevel level, BlockPos pos, BlockState state, int height) {
        for (int i = 0; i < height; i++) {
            set(level, pos.above(i), state);
        }
    }

    /** 原作 {@code WorldGenAbyssalStalagmite}：一主八副共九根尖塔，高地用珊瑚石，其余用深渊石。 */
    public static class AbyssalStalagmite extends Feature<NoneFeatureConfiguration> {

        public AbyssalStalagmite() {
            super(NoneFeatureConfiguration.CODEC);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource rand = context.random();
            BlockPos pos = context.origin();

            while (level.isEmptyBlock(pos)
                    || level.getBlockState(pos).is(net.minecraft.tags.BlockTags.LEAVES)
                    || level.getBlockState(pos).is(net.minecraft.tags.BlockTags.LOGS)) {
                pos = pos.below();
                if (pos.getY() <= level.getMinBuildHeight()) {
                    return false;
                }
            }
            pos = pos.below();

            BlockState state = isBiome(level, pos, "abyssal_plateau")
                    ? ACBlocks.CORALIUM_STONE.get().defaultBlockState()
                    : ACBlocks.ABYSSAL_STONE.get().defaultBlockState();

            column(level, pos, state, 10 + rand.nextInt(7));
            column(level, pos.east(), state, 7 + rand.nextInt(5));
            column(level, pos.west(), state, 5 + rand.nextInt(5));
            column(level, pos.south(), state, 7 + rand.nextInt(5));
            column(level, pos.north(), state, 5 + rand.nextInt(5));
            column(level, pos.south().east(), state, 3 + rand.nextInt(5));
            column(level, pos.north().west(), state, 5 + rand.nextInt(5));
            column(level, pos.south().west(), state, 3 + rand.nextInt(5));
            column(level, pos.north().east(), state, 5 + rand.nextInt(5));
            return true;
        }
    }

    /** 原作 {@code WorldGenDreadlandsStalagmite}：只长在恐惧之地草/恐惧石/极乐石上。 */
    public static class DreadlandsStalagmite extends Feature<NoneFeatureConfiguration> {

        public DreadlandsStalagmite() {
            super(NoneFeatureConfiguration.CODEC);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource rand = context.random();
            BlockPos pos = context.origin();

            while (level.isEmptyBlock(pos)) {
                pos = pos.below();
                if (pos.getY() <= level.getMinBuildHeight()) {
                    return false;
                }
            }

            BlockState ground = level.getBlockState(pos);
            boolean grass = ground.is(ACBlocks.DREADLANDS_GRASS.get());
            boolean dreadstone = ground.is(ACBlocks.DREADSTONE.get());
            boolean elysian = ground.is(ACBlocks.ELYSIAN_STONE.get());
            if (!grass && !dreadstone && !elysian) {
                return false;
            }

            BlockState state = elysian || isDarklands(level, pos)
                    ? ACBlocks.ELYSIAN_STONE.get().defaultBlockState()
                    : ACBlocks.DREADSTONE.get().defaultBlockState();

            column(level, pos, state, 7 + rand.nextInt(5));
            column(level, pos.east(), state, 5 + rand.nextInt(5));
            column(level, pos.west(), state, 5 + rand.nextInt(5));
            column(level, pos.south(), state, 5 + rand.nextInt(5));
            column(level, pos.north(), state, 5 + rand.nextInt(5));
            column(level, pos.south().east(), state, 3 + rand.nextInt(5));
            column(level, pos.north().west(), state, 3 + rand.nextInt(5));
            column(level, pos.south().west(), state, 3 + rand.nextInt(5));
            column(level, pos.north().east(), state, 3 + rand.nextInt(5));
            return true;
        }
    }

    /** 液态珊瑚湖（原作在深渊沼泽里 1/6 生成 {@code WorldGenAbyLake(liquid_coralium)}）。 */
    public static class LiquidCoraliumLake extends Feature<NoneFeatureConfiguration> {

        public LiquidCoraliumLake() {
            super(NoneFeatureConfiguration.CODEC);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            return lake(context, ACBlocks.LIQUID_CORALIUM.get().defaultBlockState());
        }
    }

    /** 深渊石湖（原作在深渊荒原各群系 15% 生成 {@code WorldGenAbyLake(abyssal_stone)}）。 */
    public static class AbyssalStoneLake extends Feature<NoneFeatureConfiguration> {

        public AbyssalStoneLake() {
            super(NoneFeatureConfiguration.CODEC);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            return lake(context, ACBlocks.ABYSSAL_STONE.get().defaultBlockState());
        }
    }

    /**
     * 液态反物质湖（原作 {@code WorldGenAntimatterLake}，珊瑚侵染沼泽每区块 1 次尝试、
     * 10% 概率，高度取 {@code rand(60)} 的“地下口袋”式湖）。
     */
    public static class AntimatterLake extends Feature<NoneFeatureConfiguration> {

        public AntimatterLake() {
            super(NoneFeatureConfiguration.CODEC);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            if (!com.shinoow.abyssalcraft.config.ACConfig.generateAntimatterLake()) {
                return false;
            }
            RandomSource rand = context.random();
            // 原作 BiomeCorSwamp：RandPosY = rand.nextInt(60)，随后湖体从该高度往下找实心面
            BlockPos origin = new BlockPos(context.origin().getX(),
                    context.level().getMinBuildHeight() + rand.nextInt(60), context.origin().getZ());
            return placeLake(context.level(), rand, origin, ACBlocks.LIQUID_ANTIMATTER.get().defaultBlockState());
        }
    }

    /**
     * 原作 {@code WorldGenAbyLake} 的逐行移植：16×16×8 的椭球空腔，下半填液体、上半削成空气，
     * 湖底若露出天空则按高度替换成液化珊瑚矿石。
     */
    private static boolean lake(FeaturePlaceContext<NoneFeatureConfiguration> context, BlockState fill) {
        return placeLake(context.level(), context.random(), context.origin(), fill);
    }

    /**
     * 湖体生成引擎（原作 {@code WorldGenAbyLake} / {@code WorldGenAntimatterLake} 共用同一套算法）。
     *
     * @param origin 未做 {@code (-8, 0, -8)} 偏移的落点，与 1.12 {@code generate} 的入参一致
     */
    public static boolean placeLake(WorldGenLevel level, RandomSource rand, BlockPos origin, BlockState fill) {
        BlockPos position = origin.offset(-8, 0, -8);

        while (position.getY() > 5 && level.isEmptyBlock(position)) {
            position = position.below();
        }
        if (position.getY() <= 4) {
            return false;
        }
        position = position.below(4);
        int baseY = position.getY();

        boolean[] mask = new boolean[2048];
        int blobs = rand.nextInt(4) + 4;
        for (int j = 0; j < blobs; j++) {
            double d0 = rand.nextDouble() * 6.0D + 3.0D;
            double d1 = rand.nextDouble() * 4.0D + 2.0D;
            double d2 = rand.nextDouble() * 6.0D + 3.0D;
            double d3 = rand.nextDouble() * (16.0D - d0 - 2.0D) + 1.0D + d0 / 2.0D;
            double d4 = rand.nextDouble() * (8.0D - d1 - 4.0D) + 2.0D + d1 / 2.0D;
            double d5 = rand.nextDouble() * (16.0D - d2 - 2.0D) + 1.0D + d2 / 2.0D;

            for (int l = 1; l < 15; l++) {
                for (int i1 = 1; i1 < 15; i1++) {
                    for (int j1 = 1; j1 < 7; j1++) {
                        double d6 = (l - d3) / (d0 / 2.0D);
                        double d7 = (j1 - d4) / (d1 / 2.0D);
                        double d8 = (i1 - d5) / (d2 / 2.0D);
                        if (d6 * d6 + d7 * d7 + d8 * d8 < 1.0D) {
                            mask[(l * 16 + i1) * 8 + j1] = true;
                        }
                    }
                }
            }
        }

        for (int k1 = 0; k1 < 16; k1++) {
            for (int l2 = 0; l2 < 16; l2++) {
                for (int k = 0; k < 8; k++) {
                    boolean edge = !mask[(k1 * 16 + l2) * 8 + k]
                            && (k1 < 15 && mask[((k1 + 1) * 16 + l2) * 8 + k]
                            || k1 > 0 && mask[((k1 - 1) * 16 + l2) * 8 + k]
                            || l2 < 15 && mask[(k1 * 16 + l2 + 1) * 8 + k]
                            || l2 > 0 && mask[(k1 * 16 + l2 - 1) * 8 + k]
                            || k < 7 && mask[(k1 * 16 + l2) * 8 + k + 1]
                            || k > 0 && mask[(k1 * 16 + l2) * 8 + k - 1]);
                    if (!edge) {
                        continue;
                    }
                    BlockState state = level.getBlockState(position.offset(k1, k, l2));
                    if (k >= 4 && !state.getFluidState().isEmpty()) {
                        return false;
                    }
                    if (k < 4 && !state.isSolid() && state != fill) {
                        return false;
                    }
                }
            }
        }

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 8; y++) {
                    if (mask[(x * 16 + z) * 8 + y]) {
                        set(level, position.offset(x, y, z), y >= 4 ? Blocks.AIR.defaultBlockState() : fill);
                    }
                }
            }
        }

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 4; y < 8; y++) {
                    if (!mask[(x * 16 + z) * 8 + y]) {
                        continue;
                    }
                    BlockPos below = position.offset(x, y - 1, z);
                    if (!level.getBlockState(below).is(ACBlocks.ABYSSAL_STONE.get())) {
                        continue;
                    }
                    if (level.getBrightness(net.minecraft.world.level.LightLayer.SKY, position.offset(x, y, z)) <= 0) {
                        continue;
                    }
                    set(level, below, baseY <= 32
                            ? ACBlocks.LIQUIFIED_CORALIUM_ORE.get().defaultBlockState()
                            : ACBlocks.ABYSSAL_STONE.get().defaultBlockState());
                }
            }
        }
        return true;
    }

    /** 供 placed_feature 校验用：拿当前维度地表高度（与 1.12 的 {@code world.getHeight} 等价）。 */
    public static BlockPos surface(WorldGenLevel level, BlockPos pos) {
        return level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, pos);
    }
}
