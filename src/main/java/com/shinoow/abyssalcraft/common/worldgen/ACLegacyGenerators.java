package com.shinoow.abyssalcraft.common.worldgen;

import com.shinoow.abyssalcraft.registry.ACBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * 纯算法型结构（原作直接 {@code setBlockState}，没有模板）。
 * <p>
 * 目前包含深渊荒原的「锁链」；后续树木生成器也会挂在这里。
 */
public final class ACLegacyGenerators {

    private ACLegacyGenerators() {
    }

    /** 越界保护：1.12 的算法默认世界 0..255，1.21 维度虽然也是这个范围，仍然挡一层。 */
    private static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (pos.getY() < level.getMinBuildHeight() || pos.getY() >= level.getMaxBuildHeight()) {
            return;
        }
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
    }

    /**
     * 锁链（原作 {@code Chains}）：一根从地表直插到维度天花板（y=255）的珊瑚圆石链条，
     * 两端各撑一个深渊石方框。
     */
    public static class Chains extends Feature<NoneFeatureConfiguration> {

        public Chains() {
            super(NoneFeatureConfiguration.CODEC);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource rand = context.random();
            BlockPos pos = context.origin();

            // 原作 ChunkGeneratorAbyssalWasteland 里这层开关包着 Chains 的调用
            if (!com.shinoow.abyssalcraft.config.ACConfig.generateAbyssalWastelandPillars()) {
                return false;
            }

            BlockState abyssalStone = ACBlocks.ABYSSAL_STONE.get().defaultBlockState();
            BlockState coraliumCobblestone = ACBlocks.CORALIUM_COBBLESTONE.get().defaultBlockState();

            int h = 5 + rand.nextInt(35);
            int h2 = 255 - h * 6;
            int t = 0;
            // 原作从天花板往下找第一个空位，遇到实体方块就继续往下挪
            while (!level.isEmptyBlock(new BlockPos(pos.getX(), h2 + 1, pos.getZ())) && t < 255) {
                h2++;
                t++;
            }

            h -= t / 6;

            int height = 255 - h2;
            BlockPos pos1 = new BlockPos(pos.getX(), h2, pos.getZ());
            boolean b = !level.isEmptyBlock(pos1) || !level.isEmptyBlock(pos1.below());

            for (int i = -3; i < 4; i++) {
                for (int j = -3; j < 4; j++) {
                    boolean flag = i > -2 && i < 2;

                    for (int k = 0; k < 3; k++) {
                        if ((j == -3 || j == 3) && flag) {
                            if (k == 0) {
                                if (b) {
                                    set(level, pos1.offset(j, 0, i), abyssalStone);
                                    set(level, pos1.offset(i, 0, j), abyssalStone);
                                }
                                set(level, pos1.offset(j, height, i), abyssalStone);
                                set(level, pos1.offset(i, height, j), abyssalStone);
                            }
                        } else if (j == -2 || j == 2) {
                            if (k == 1) {
                                if (flag) {
                                    if (b) {
                                        set(level, pos1.offset(j, k, i), abyssalStone);
                                        set(level, pos1.offset(i, k, j), abyssalStone);
                                    }
                                    set(level, pos1.offset(j, height - k, i), abyssalStone);
                                    set(level, pos1.offset(i, height - k, j), abyssalStone);
                                }
                            } else if (k < 2 && i > -3 && i < 3) {
                                if (b) {
                                    set(level, pos1.offset(j, k, i), abyssalStone);
                                    set(level, pos1.offset(i, k, j), abyssalStone);
                                }
                                set(level, pos1.offset(j, height - k, i), abyssalStone);
                                set(level, pos1.offset(i, height - k, j), abyssalStone);
                            }
                        } else if (j > -2 && j < 2 && flag) {
                            if (b) {
                                set(level, pos1.offset(j, k, i), abyssalStone);
                                set(level, pos1.offset(i, k, j), abyssalStone);
                            }
                            set(level, pos1.offset(j, height - k, i), abyssalStone);
                            set(level, pos1.offset(i, height - k, j), abyssalStone);
                        }
                    }
                }
            }

            for (int i = 0; i < h; i++) {
                set(level, pos1.above(i * 6), coraliumCobblestone);

                set(level, pos1.offset(0, 1 + i * 6, 1), coraliumCobblestone);
                set(level, pos1.offset(0, 1 + i * 6, -1), coraliumCobblestone);
                set(level, pos1.offset(0, 2 + i * 6, 1), coraliumCobblestone);
                set(level, pos1.offset(0, 2 + i * 6, -1), coraliumCobblestone);

                set(level, pos1.above(3 + i * 6), coraliumCobblestone);

                set(level, pos1.offset(1, 4 + i * 6, 0), coraliumCobblestone);
                set(level, pos1.offset(-1, 4 + i * 6, 0), coraliumCobblestone);
                set(level, pos1.offset(1, 5 + i * 6, 0), coraliumCobblestone);
                set(level, pos1.offset(-1, 5 + i * 6, 0), coraliumCobblestone);

                if (i + 1 == h) {
                    set(level, pos1.above(6 + i * 6), coraliumCobblestone);
                }
            }

            return true;
        }
    }

    // ---------------------------------------------------------------- 树木（原作 WorldGenDLT / WorldGenDrT / WorldGenDeadTree）

    /**
     * 三种深渊树木的公共骨架：1.12 里它们都继承 {@code WorldGenTreeAC}，树干由「主干柱 +
     * 四根随机长度的侧柱」组成，枝条按极角向外一圈圈甩出去。
     */
    public abstract static class LegacyTree extends Feature<NoneFeatureConfiguration> {

        protected LegacyTree() {
            super(NoneFeatureConfiguration.CODEC);
        }

        /** 树干四根侧柱：原作 {@code createTrunk}。 */
        protected void createTrunk(WorldGenLevel level, RandomSource rand, int x, int y, int z,
                                   BlockState log) {
            int[] offsets = new int[] {1, 0, 0, 1, -1, 0, 0, -1};
            for (int t = 0; t < 4; t++) {
                int sh = rand.nextInt(3) + y;
                int i = sh;
                while (sh > y - 1) {
                    set(level, new BlockPos(x + offsets[t * 2], sh, z + offsets[t * 2 + 1]), log);
                    sh--;
                }
            }
        }

        /** 枝条甩出：原作从 {@code dir} 起步，每根枝条加 360/branches 度，长度 0.5 格一步。 */
        protected void branches(WorldGenLevel level, RandomSource rand, int x, int y, int z,
                               int height, int leaveHeight, int branches, int branchLength,
                               BlockState log, BlockState leaves, boolean withLeaves) {
            int dir = rand.nextInt((int) (360f / branches));
            for (int b = 0; b < branches; b++) {
                float c = 0;
                float hd = height - rand.nextFloat() * leaveHeight - 2f;
                dir += (int) (360f / branches);
                float xd = (float) Math.cos(dir * Math.PI / 180f);
                float yd = (float) Math.sin(dir * Math.PI / 180f);
                while (c < branchLength) {
                    c++;
                    hd += 0.5f;
                    int bx = x + (int) (c * xd);
                    int by = y + (int) hd;
                    int bz = z + (int) (c * yd);
                    set(level, new BlockPos(bx, by, bz), logAxis(log, xd, yd));
                    if (withLeaves && level.isEmptyBlock(new BlockPos(bx, by + 1, bz))) {
                        set(level, new BlockPos(bx, by + 1, bz), leaves);
                    }
                }
            }
        }

        /** 1.12 的 meta 12 是「六面树皮」；1.21 里用轴向对齐枝条方向来还原观感。 */
        protected BlockState logAxis(BlockState log, float xd, float yd) {
            if (!(log.getBlock() instanceof net.minecraft.world.level.block.RotatedPillarBlock)) {
                return log;
            }
            net.minecraft.core.Direction.Axis axis = Math.abs(xd) >= Math.abs(yd)
                    ? net.minecraft.core.Direction.Axis.X
                    : net.minecraft.core.Direction.Axis.Z;
            return log.setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, axis);
        }

        protected static boolean isSoil(BlockState state) {
            return state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.COARSE_DIRT)
                    || state.is(ACBlocks.DREADLANDS_DIRT.get()) || state.is(ACBlocks.DREADSTONE.get())
                    || state.is(ACBlocks.DARKSTONE.get()) || state.is(ACBlocks.ABYSSAL_STONE.get());
        }

        protected static BlockState axisLog(BlockState log) {
            return log.getValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS)
                    == net.minecraft.core.Direction.Axis.Y ? log
                    : log.setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS,
                    net.minecraft.core.Direction.Axis.Y);
        }
    }

    /** 黑暗之地橡树（原作 {@code WorldGenDLT}）。 */
    public static class DarklandsOakTree extends LegacyTree {

        public DarklandsOakTree() {
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource rand = context.random();
            BlockPos pos = context.origin();
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();

            int height = rand.nextInt(3) + 9;
            int leaveHeight = rand.nextInt(3);
            int branches = rand.nextInt(8) + 4;
            int branchLength = 6;

            if (!isSoil(level.getBlockState(pos.below()))
                    || y >= level.getMaxBuildHeight() - height - 1) {
                return false;
            }

            set(level, pos.below(), Blocks.DIRT.defaultBlockState());

            BlockState log = axisLog(ACBlocks.DARKLANDS_OAK_LOG.get().defaultBlockState());
            BlockState leaves = ACBlocks.DARKLANDS_OAK_LEAVES.get().defaultBlockState();

            for (int i = 0; i < height; i++) {
                set(level, pos.offset(0, i, 0), log);
            }
            set(level, pos.offset(0, height, 0), leaves);
            createTrunk(level, rand, x, y, z, log);
            branches(level, rand, x, y, z, height, leaveHeight, branches, branchLength, log, leaves, true);
            return true;
        }
    }

    /** 恐惧之木（原作 {@code WorldGenDrT}）。 */
    public static class DreadwoodTree extends LegacyTree {

        public DreadwoodTree() {
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource rand = context.random();
            BlockPos pos = context.origin();
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();

            int height = rand.nextInt(3) + 9;
            int leaveHeight = rand.nextInt(3);
            int branches = rand.nextInt(8) + 4;
            int branchLength = 6;

            if (!isSoil(level.getBlockState(pos.below()))
                    || y >= level.getMaxBuildHeight() - height - 1) {
                return false;
            }

            set(level, pos.below(), ACBlocks.DREADLANDS_DIRT.get().defaultBlockState());

            BlockState log = axisLog(ACBlocks.DREADWOOD_LOG.get().defaultBlockState());
            BlockState leaves = ACBlocks.DREADWOOD_LEAVES.get().defaultBlockState();

            for (int i = 0; i < height; i++) {
                set(level, pos.offset(0, i, 0), log);
            }
            set(level, pos.offset(0, height, 0), leaves);
            createTrunk(level, rand, x, y, z, log);
            branches(level, rand, x, y, z, height, leaveHeight, branches, branchLength, log, leaves, true);
            return true;
        }
    }

    /** 死树（原作 {@code WorldGenDeadTree}）：只长在深渊沙上，没有树叶。 */    public static class DeadTree extends LegacyTree {

        public DeadTree() {
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource rand = context.random();
            BlockPos pos = context.origin();
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();

            // 原作：荒原里 y<=54 的珊瑚液湖边缘不长树
            if (level.getLevel().dimension().location().getPath().equals("abyssal_wasteland") && y <= 54) {
                return false;
            }

            int height = rand.nextInt(3) + 7;
            int leaveHeight = rand.nextInt(3);
            int branches = rand.nextInt(4) + 4;
            int branchLength = 4;

            BlockState below = level.getBlockState(pos.below());
            if (!(below.is(ACBlocks.FUSED_ABYSSAL_SAND.get()) || below.is(ACBlocks.ABYSSAL_SAND.get()))
                    || y >= level.getMaxBuildHeight() - height - 1) {
                return false;
            }

            set(level, pos.below(), ACBlocks.ABYSSAL_SAND.get().defaultBlockState());

            BlockState log = axisLog(ACBlocks.DEAD_TREE_LOG.get().defaultBlockState());
            for (int i = 0; i < height; i++) {
                set(level, pos.offset(0, i, 0), log);
            }
            createTrunk(level, rand, x, y, z, log);
            branches(level, rand, x, y, z, height, leaveHeight, branches, branchLength, log, log, false);
            return true;
        }
    }

    /**
     * 圣裔小殿（原作 {@code ACscion1}）：7×9 见方的暗地石砖祭台，四角埋草皮，
     * 中间是一圈发光砖 + 楼梯/台阶叠出来的小穹顶，十分之一的概率顶上再长一棵暗地橡树。
     */
    public static class Scion1 extends Feature<NoneFeatureConfiguration> {

        public Scion1() {
            super(NoneFeatureConfiguration.CODEC);
        }

        private static BlockState brick(RandomSource rand) {
            // 原作 getBrick：20% 裂纹砖
            return rand.nextFloat() < 0.2F
                    ? ACBlocks.CRACKED_DARKSTONE_BRICK.get().defaultBlockState()
                    : ACBlocks.DARKSTONE_BRICK.get().defaultBlockState();
        }

        private static BlockState slab(boolean top) {
            return ACBlocks.DARKSTONE_BRICK_SLAB.get().defaultBlockState()
                    .setValue(net.minecraft.world.level.block.SlabBlock.TYPE,
                            top ? net.minecraft.world.level.block.state.properties.SlabType.TOP
                                    : net.minecraft.world.level.block.state.properties.SlabType.BOTTOM);
        }

        private static BlockState stairs(int meta) {
            // 1.12：0=east 1=west 2=south 3=north，bit2 = 倒置
            String[] facing = {"east", "west", "south", "north"};
            return ACBlocks.DARKSTONE_BRICK_STAIRS.get().defaultBlockState()
                    .setValue(net.minecraft.world.level.block.StairBlock.FACING,
                            net.minecraft.core.Direction.byName(facing[meta & 3]))
                    .setValue(net.minecraft.world.level.block.StairBlock.HALF,
                            (meta & 4) != 0
                                    ? net.minecraft.world.level.block.state.properties.Half.TOP
                                    : net.minecraft.world.level.block.state.properties.Half.BOTTOM);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            WorldGenLevel level = context.level();
            RandomSource rand = context.random();
            BlockPos origin = context.origin();
            BlockPos pos = origin.below();
            if (!ACLegacyStructure.isDarklandsGround(level.getBlockState(pos))) {
                return false;
            }

            boolean inDreadlands = level.getLevel().dimension().location().getPath().equals("dreadlands");
            BlockState grass = inDreadlands
                    ? ACBlocks.DREADLANDS_DIRT.get().defaultBlockState()
                    : Blocks.GRASS_BLOCK.defaultBlockState();
            BlockState glowingBrick = ACBlocks.GLOWING_DARKSTONE_BRICKS.get().defaultBlockState();
            BlockState chiseledBrick = ACBlocks.CHISELED_DARKSTONE_BRICK.get().defaultBlockState();
            boolean shouldGrass = level.getBlockState(pos).is(Blocks.GRASS_BLOCK)
                    || level.getBlockState(pos).is(ACBlocks.DREADLANDS_DIRT.get());

            for (int i = -3; i < 4; i++) {
                for (int j = -4; j < 5; j++) {

                    boolean flag = i > -3 && i < 3;
                    boolean flag1 = i == -3 || i == 3;
                    boolean flag2 = i > -2 && i < 2;

                    if (j == -3 || j == 3 && flag) {
                        for (int k = 0; k < 4; k++) {
                            set(level, pos.offset(j, k + 2, i), Blocks.AIR.defaultBlockState());
                            set(level, pos.offset(i, k + 2, j), Blocks.AIR.defaultBlockState());
                        }
                    }
                    if (j == -2 || j == 2 && !flag2) {
                        for (int k = 0; k < 4; k++) {
                            set(level, pos.offset(j, k + 2, i), Blocks.AIR.defaultBlockState());
                            set(level, pos.offset(i, k + 2, j), Blocks.AIR.defaultBlockState());
                        }
                    }

                    if (j == -4 || j == 4) {
                        if (flag && shouldGrass) {
                            set(level, pos.offset(j, 1, i), grass);
                            set(level, pos.offset(i, 1, j), grass);
                        }
                    }
                    if (j == -3 || j == 3) {
                        if (shouldGrass) {
                            set(level, pos.offset(j, 1, i), flag1 ? grass : brick(rand));
                            set(level, pos.offset(i, 1, j), flag1 ? grass : brick(rand));
                        } else if (!flag1) {
                            set(level, pos.offset(j, 1, i), brick(rand));
                            set(level, pos.offset(i, 1, j), brick(rand));
                        }
                    }
                    if (j > -3 && j < 3) {
                        set(level, pos.offset(j, 1, i), brick(rand));
                        if ((j == -2 || j == 2) && flag2) {
                            for (int k = 0; k < 4; k++) {
                                if (k == 0) {
                                    set(level, pos.offset(j, k + 2, i),
                                            i == 0 ? stairs(j > 0 ? 1 : 0) : glowingBrick);
                                    set(level, pos.offset(i, k + 2, j),
                                            i == 0 ? stairs(j > 0 ? 3 : 2) : glowingBrick);
                                }
                                if (k == 1) {
                                    set(level, pos.offset(j, k + 2, i),
                                            i == 0 ? Blocks.AIR.defaultBlockState() : slab(false));
                                    set(level, pos.offset(i, k + 2, j),
                                            i == 0 ? Blocks.AIR.defaultBlockState() : slab(false));
                                }
                                if (k == 2) {
                                    set(level, pos.offset(j, k + 2, i),
                                            i == 0 ? slab(true) : stairs(j > 0 ? 5 : 4));
                                    set(level, pos.offset(i, k + 2, j),
                                            i == 0 ? slab(true) : stairs(j > 0 ? 7 : 6));
                                }
                                if (k == 3) {
                                    set(level, pos.offset(j, k + 2, i), slab(false));
                                    set(level, pos.offset(i, k + 2, j), slab(false));
                                }
                            }
                        }
                        if (j > -2 && j < 2 && flag2) {
                            for (int k = 0; k < 4; k++) {
                                BlockState state = (j == 0 && i != 0 || j != 0 && i == 0) && k == 1
                                        ? chiseledBrick
                                        : k == 3 ? slab(false) : brick(rand);
                                set(level, pos.offset(j, k + 2, i), state);
                            }
                        }
                    }
                }
            }

            if (rand.nextFloat() < 0.1F) {
                set(level, pos.above(4), Blocks.DIRT.defaultBlockState());
                // 原作在这里补一棵「固定尺寸」的暗地橡树（主干 6、6 根枝条）
                new DarklandsOakTree().place(new FeaturePlaceContext<>(context.topFeature(),
                        context.level(), context.chunkGenerator(), context.random(),
                        pos.above(5), context.config()));
            }

            return true;
        }
    }
}
