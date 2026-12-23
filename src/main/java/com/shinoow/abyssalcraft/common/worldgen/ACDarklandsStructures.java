package com.shinoow.abyssalcraft.common.worldgen;

import com.shinoow.abyssalcraft.common.block.BlockShoggothOoze;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * 深渊地表结构（神龛 / 仪式场），1:1 移植自 1.12.2
 * {@code common/structures/overworld/StructureDarklandsBase} 及其子类。
 * <p>
 * 原版是在 {@code AbyssalCraftWorldGenerator} 里逐区块按概率调用
 * {@code WorldGenerator.generate(world, rand, pos)}；1.21.1 改为标准
 * {@link Feature}，由 placed_feature 的 rarity 控制出现频率，
 * 摆放坐标仍是"地表高度 + 结构自身 ±4~6 格"的原始几何。
 */
public final class ACDarklandsStructures {

    /** 结构基类：地表检查 + 共用的黑石砖/雕像摆放工具。 */
    public abstract static class Base extends Feature<NoneFeatureConfiguration> {

        private static final int[][] GROUND_SAMPLES = {{0, 0}, {3, 0}, {-3, 0}, {0, 3}, {0, -3}};

        protected Base() {
            super(NoneFeatureConfiguration.CODEC);
        }

        protected abstract boolean build(WorldGenLevel level, RandomSource rand, BlockPos pos);

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            if (!ACWorldgenGate.allowed(this)) {
                return false;
            }
            WorldGenLevel level = context.level();
            BlockPos origin = context.origin();
            // 原作 checkBlocks：五向地表必须是同类实心方块，否则放弃
            for (int[] sample : GROUND_SAMPLES) {
                BlockPos groundPos = origin.offset(sample[0], -1, sample[1]);
                BlockState ground = level.getBlockState(groundPos);
                if (ground.isAir() || !ground.getFluidState().isEmpty() || !ground.isSolidRender(level, groundPos)) {
                    return false;
                }
            }
            return build(level, context.random(), origin);
        }

        protected static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
            level.setBlock(pos, state, 2);
        }

        protected static void air(WorldGenLevel level, BlockPos pos) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        }

        protected static BlockState brick(RandomSource rand) {
            return (rand.nextFloat() < 0.2F ? ACBlocks.CRACKED_DARKSTONE_BRICK : ACBlocks.DARKSTONE_BRICK)
                    .get().defaultBlockState();
        }

        /** 原作 getStateFromMeta：0=东, 1=西, 2=南, 3=北。 */
        protected static BlockState stairs(DeferredBlock<StairBlock> block, int meta) {
            return block.get().defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.from2DDataValue(meta & 3));
        }

        protected static BlockState ooze() {
            return ACBlocks.SHOGGOTH_OOZE.get().defaultBlockState().setValue(BlockShoggothOoze.LAYERS, 8);
        }

        /** 原作 placeStatue：30% 独石柱 + 神像，否则一半概率独石柱 + 衰败神像。 */
        protected void placeStatue(WorldGenLevel level, RandomSource rand, BlockPos pos) {
            BlockState pillar = ACBlocks.MONOLITH_PILLAR.get().defaultBlockState();
            if (rand.nextFloat() < 0.3F) {
                set(level, pos, pillar);
                set(level, pos.above(), statue(rand));
            } else if (rand.nextBoolean()) {
                set(level, pos, pillar);
                set(level, pos.above(), ACBlocks.IDOL_OF_FADING.get().defaultBlockState());
            }
        }

        private static BlockState statue(RandomSource rand) {
            int index = rand.nextInt(ACBlocks.STATUES.size());
            BlockState state = ACBlocks.STATUES.get(index).get().defaultBlockState();
            return state.setValue(HorizontalDirectionalBlock.FACING, Direction.from2DDataValue(rand.nextInt(3)));
        }
    }

    /** 环形神龛：中央修格斯黏液池 + 黑石砖圆环。 */
    public static final class CircularShrine extends Base {
        @Override
        protected boolean build(WorldGenLevel level, RandomSource rand, BlockPos pos) {
            BlockState brick = ACBlocks.DARKSTONE_BRICK.get().defaultBlockState();
            BlockState chiseled = ACBlocks.CHISELED_DARKSTONE_BRICK.get().defaultBlockState();
            BlockState brickSlab = ACBlocks.DARKSTONE_BRICK_SLAB.get().defaultBlockState();
            BlockState cobble = ACBlocks.DARKSTONE_COBBLESTONE.get().defaultBlockState();
            BlockState cobbleSlab = ACBlocks.DARKSTONE_COBBLESTONE_SLAB.get().defaultBlockState();
            BlockState ooze = ooze();
            BlockState air = Blocks.AIR.defaultBlockState();

            for (int i = -4; i < 5; i++) {
                for (int j = -6; j < 7; j++) {
                    boolean flag = i > -2 && i < 2;
                    boolean flag1 = i > -4 && i < 4;

                    if (j == -6 || j == 6) {
                        if (flag) {
                            air(level, pos.offset(i, 1, j));
                            air(level, pos.offset(j, 1, i));
                        }
                    }
                    if (j == -5 || j == 5) {
                        if (flag1) {
                            air(level, pos.offset(i, 1, j));
                            air(level, pos.offset(j, 1, i));
                        }
                    }
                    if (j > -5 && j < -2 || j > 2 && j < 5) {
                        air(level, pos.offset(i, 1, j));
                        air(level, pos.offset(j, 1, i));
                    }

                    if (j == -6 || j == 6) {
                        if (flag) {
                            set(level, pos.offset(j, 0, i), brick);
                            set(level, pos.offset(i, 0, j), brick);
                        }
                    }
                    if (j == -5 || j == 5) {
                        if (flag1) {
                            set(level, pos.offset(j, 0, i), flag ? cobbleSlab : brick);
                            set(level, pos.offset(i, 0, j), flag ? cobbleSlab : brick);
                        }
                    }

                    if (j == -4 || j == 4) {
                        if (flag) {
                            set(level, pos.offset(j, -1, i), cobble);
                            set(level, pos.offset(i, -1, j), cobble);
                        }
                        set(level, pos.offset(j, 0, i), i == -4 || i == 4 ? brick : flag ? air : cobbleSlab);
                        set(level, pos.offset(i, 0, j), i == -4 || i == 4 ? brick : flag ? air : cobbleSlab);
                    }
                    if (j == -3 || j == 3) {
                        if (flag1) {
                            set(level, pos.offset(j, -1, i), flag ? brick : cobble);
                            set(level, pos.offset(i, -1, j), flag ? brick : cobble);

                            set(level, pos.offset(j, 0, i), flag ? brickSlab : air);
                            set(level, pos.offset(i, 0, j), flag ? brickSlab : air);

                            if (i == 0) {
                                for (int k = 0; k < 2; k++) {
                                    set(level, pos.offset(i, k, j), k == 1 ? chiseled : brick);
                                    set(level, pos.offset(j, k, i), k == 1 ? chiseled : brick);
                                }
                            }
                        }
                    }
                    if (j == -2 || j == 2) {
                        if (i > -3 && i < 3) {
                            set(level, pos.offset(j, -1, i), flag ? ooze : brick);
                            set(level, pos.offset(i, -1, j), flag ? ooze : brick);

                            set(level, pos.offset(j, 0, i), flag ? air : brick);
                            set(level, pos.offset(i, 0, j), flag ? air : brick);
                            for (int k = 0; k < 2; k++) {
                                set(level, pos.offset(i, k, j), flag ? air : k == 1 ? chiseled : brick);
                                set(level, pos.offset(j, k, i), flag ? air : k == 1 ? chiseled : brick);
                            }
                        }
                    }
                    if (j > -2 && j < 2 && flag) {
                        for (int k = -1; k < 2; k++) {
                            set(level, pos.offset(i, k, j), k == -1 ? ooze : air);
                        }
                    }
                }
            }

            placeStatue(level, rand, pos);
            return true;
        }
    }

    /** 环形神龛（立柱变体）：中央独石，四向黑石砖柱，顶部砖台阶。 */
    public static final class CircularShrineColumns extends Base {
        @Override
        protected boolean build(WorldGenLevel level, RandomSource rand, BlockPos pos) {
            BlockState chiseled = ACBlocks.CHISELED_DARKSTONE_BRICK.get().defaultBlockState();
            BlockState brickSlab = ACBlocks.DARKSTONE_BRICK_SLAB.get().defaultBlockState();

            for (int i = -3; i < 4; i++) {
                for (int j = -5; j < 6; j++) {
                    boolean flag = i > -3 && i < 3;
                    boolean flag1 = i > -4 && i < 4;

                    for (int k = 0; k < 4; k++) {
                        if (j == -5 || j == 5) {
                            if (flag) {
                                air(level, pos.offset(i, k + 2, j));
                                air(level, pos.offset(j, k + 2, i));
                            }
                        }
                        if (j == -4 || j == 4) {
                            if (flag1) {
                                air(level, pos.offset(i, k + 2, j));
                                air(level, pos.offset(j, k + 2, i));
                            }
                        }
                        if (j > -3 && j < 3 && flag) {
                            air(level, pos.offset(i, k + 2, j));
                            air(level, pos.offset(j, k + 2, i));
                        }
                    }

                    if (j == -5 || j == 5) {
                        if (flag) {
                            set(level, pos.offset(i, 1, j), brickSlab);
                            set(level, pos.offset(j, 1, i), brickSlab);
                        }
                    }
                    if (j == -4 || j == 4) {
                        set(level, pos.offset(i, 1, j), flag ? brick(rand) : brickSlab);
                        set(level, pos.offset(j, 1, i), flag ? brick(rand) : brickSlab);
                        if (flag) {
                            set(level, pos.offset(i, 5, j), brickSlab);
                            set(level, pos.offset(j, 5, i), brickSlab);
                        }
                        if (i == 0) {
                            for (int k = 0; k < 3; k++) {
                                set(level, pos.offset(i, k + 2, j), k == 1 ? chiseled : brick(rand));
                                set(level, pos.offset(j, k + 2, i), k == 1 ? chiseled : brick(rand));
                            }
                        }
                    }
                    if (j == -3 || j == 3) {
                        if (flag1) {
                            for (int k = 1; k < 6; k++) {
                                set(level, pos.offset(i, k, j), k == 1 ? brick(rand) : (i < -1 || i > 1) && k == 5 ? brickSlab : Blocks.AIR.defaultBlockState());
                                set(level, pos.offset(j, k, i), k == 1 ? brick(rand) : (i < -1 || i > 1) && k == 5 ? brickSlab : Blocks.AIR.defaultBlockState());
                            }
                        }
                        if (i == -3 || i == 3) {
                            for (int k = 0; k < 3; k++) {
                                set(level, pos.offset(i, k + 2, j), k == 1 ? chiseled : brick(rand));
                                set(level, pos.offset(j, k + 2, i), k == 1 ? chiseled : brick(rand));
                            }
                        }
                    }
                    if (j == -2 || j == 2) {
                        set(level, pos.offset(i, 1, j), i > -2 && i < 2 ? ACBlocks.MONOLITHSTONE.get().defaultBlockState() : brick(rand));
                        set(level, pos.offset(j, 1, i), i > -2 && i < 2 ? ACBlocks.MONOLITHSTONE.get().defaultBlockState() : brick(rand));
                    }
                    if (j > -2 && j < 2 && i > -2 && i < 2) {
                        set(level, pos.offset(i, 1, j), ooze());
                    }
                }
            }

            placeStatue(level, rand, pos.above(2));
            return true;
        }
    }

    /** 高架神龛：黑石圆石拱门 + 独石基座。 */
    public static final class ElevatedShrine extends Base {
        @Override
        protected boolean build(WorldGenLevel level, RandomSource rand, BlockPos pos) {
            BlockState brickSlab = ACBlocks.DARKSTONE_BRICK_SLAB.get().defaultBlockState();
            BlockState cobble = ACBlocks.DARKSTONE_COBBLESTONE.get().defaultBlockState();
            BlockState cobbleWall = ACBlocks.DARKSTONE_COBBLESTONE_WALL.get().defaultBlockState();

            for (int i = -2; i < 3; i++) {
                for (int j = -4; j < 5; j++) {
                    boolean flag = i > -2 && i < 2;

                    if (j > -3 && j < 3 && flag) {
                        for (int k = 1; k < 7; k++) {
                            if (k != 2) {
                                air(level, pos.offset(i, k, j));
                                air(level, pos.offset(j, k, i));
                            }
                        }
                    }

                    if ((j == -4 || j == 4) && flag) {
                        set(level, pos.offset(j, 1, i), stairs(ACBlocks.DARKSTONE_COBBLESTONE_STAIRS, j > 0 ? 1 : 0));
                        set(level, pos.offset(i, 1, j), stairs(ACBlocks.DARKSTONE_COBBLESTONE_STAIRS, j > 0 ? 3 : 2));
                    }
                    if ((j == -3 || j == 3) && flag) {
                        set(level, pos.offset(j, 1, i), cobble);
                        set(level, pos.offset(i, 1, j), cobble);
                        set(level, pos.offset(j, 2, i), stairs(ACBlocks.DARKSTONE_COBBLESTONE_STAIRS, j > 0 ? 1 : 0));
                        set(level, pos.offset(i, 2, j), stairs(ACBlocks.DARKSTONE_COBBLESTONE_STAIRS, j > 0 ? 3 : 2));
                    }
                    if (j == -2 || j == 2) {
                        for (int k = 1; k < 7; k++) {
                            if (i == -2 || i == 2) {
                                set(level, pos.offset(j, k, i), cobbleWall);
                                set(level, pos.offset(i, k, j), cobbleWall);
                            }
                            if (k == 2 && flag) {
                                set(level, pos.offset(i, k, j), ACBlocks.MONOLITHSTONE.get().defaultBlockState());
                                set(level, pos.offset(j, k, i), ACBlocks.MONOLITHSTONE.get().defaultBlockState());
                            }
                            if (k == 6) {
                                set(level, pos.offset(i, k, j), brickSlab);
                                set(level, pos.offset(j, k, i), brickSlab);
                            }
                        }
                    }
                    if (j > -2 && j < 2 && flag) {
                        set(level, pos.offset(i, 2, j), ooze());
                    }
                }
            }

            placeStatue(level, rand, pos.above(3));
            return true;
        }
    }

    /** 大型高架神龛：九格高的双塔门廊，顶部砖台阶封顶。 */
    public static final class ElevatedShrineLarge extends Base {
        @Override
        protected boolean build(WorldGenLevel level, RandomSource rand, BlockPos pos) {
            BlockState brickSlab = ACBlocks.DARKSTONE_BRICK_SLAB.get().defaultBlockState();
            BlockState cobble = ACBlocks.DARKSTONE_COBBLESTONE.get().defaultBlockState();
            BlockState cobbleWall = ACBlocks.DARKSTONE_COBBLESTONE_WALL.get().defaultBlockState();

            for (int i = -3; i < 4; i++) {
                for (int j = -5; j < 6; j++) {
                    boolean flag = i > -2 && i < 2;
                    boolean flag1 = i > -3 && i < 3;

                    if (j == -4 || j == 4 && flag) {
                        for (int k = 1; k < 4; k++) {
                            air(level, pos.offset(i, k + 2, j));
                            air(level, pos.offset(j, k + 2, i));
                        }
                    }
                    if (j > -4 && j < 4 && flag1) {
                        for (int k = 1; k < 10; k++) {
                            if (k > 6) {
                                if (flag) {
                                    air(level, pos.offset(i, k, j));
                                    air(level, pos.offset(j, k, i));
                                }
                            } else if (k != 2) {
                                air(level, pos.offset(i, k, j));
                                air(level, pos.offset(j, k, i));
                            }
                        }
                    }

                    if ((j == -5 || j == 5) && flag) {
                        set(level, pos.offset(j, 1, i), stairs(ACBlocks.DARKSTONE_COBBLESTONE_STAIRS, j > 0 ? 1 : 0));
                        set(level, pos.offset(i, 1, j), stairs(ACBlocks.DARKSTONE_COBBLESTONE_STAIRS, j > 0 ? 3 : 2));
                    }
                    if ((j == -4 || j == 4) && flag) {
                        set(level, pos.offset(j, 1, i), cobble);
                        set(level, pos.offset(i, 1, j), cobble);
                        set(level, pos.offset(j, 2, i), stairs(ACBlocks.DARKSTONE_COBBLESTONE_STAIRS, j > 0 ? 1 : 0));
                        set(level, pos.offset(i, 2, j), stairs(ACBlocks.DARKSTONE_COBBLESTONE_STAIRS, j > 0 ? 3 : 2));

                        set(level, pos.offset(j, 6, i), brickSlab);
                        set(level, pos.offset(i, 6, j), brickSlab);
                    }
                    if (j == -3 || j == 3) {
                        if (flag1) {
                            set(level, pos.offset(j, 2, i), cobble);
                            set(level, pos.offset(i, 2, j), cobble);
                            if (flag) {
                                set(level, pos.offset(j, 9, i), brickSlab);
                                set(level, pos.offset(i, 9, j), brickSlab);
                            }
                            if (i == 0) {
                                for (int k = 1; k < 3; k++) {
                                    set(level, pos.offset(j, k + 6, i), cobbleWall);
                                    set(level, pos.offset(i, k + 6, j), cobbleWall);
                                }
                            }
                        } else {
                            for (int k = 1; k < 6; k++) {
                                set(level, pos.offset(j, k, i), cobbleWall);
                                set(level, pos.offset(i, k, j), cobbleWall);
                            }
                        }
                        set(level, pos.offset(j, 6, i), i == 0 ? cobble : brickSlab);
                        set(level, pos.offset(i, 6, j), i == 0 ? cobble : brickSlab);
                    }
                    if ((j == -2 || j == 2) && flag1) {
                        set(level, pos.offset(i, 2, j), flag ? ACBlocks.MONOLITHSTONE.get().defaultBlockState() : cobble);
                        set(level, pos.offset(j, 2, i), flag ? ACBlocks.MONOLITHSTONE.get().defaultBlockState() : cobble);

                        for (int k = 0; k < 4; k++) {
                            if (k < 3) {
                                if (!flag) {
                                    set(level, pos.offset(i, k + 6, j), k == 0 ? cobble : cobbleWall);
                                    set(level, pos.offset(j, k + 6, i), k == 0 ? cobble : cobbleWall);
                                }
                            } else if (i != 0) {
                                set(level, pos.offset(j, k + 6, i), brickSlab);
                                set(level, pos.offset(i, k + 6, j), brickSlab);
                            }
                        }
                    }

                    if (j > -2 && j < 2 && flag) {
                        set(level, pos.offset(i, 2, j), ooze());
                    }
                }
            }

            placeStatue(level, rand, pos.above(3));
            return true;
        }
    }

    /** 仪式场：中央黑石圆石台 + 四向黑石砖，四角发光黑石砖。 */
    public static final class RitualGrounds extends Base {
        @Override
        protected boolean build(WorldGenLevel level, RandomSource rand, BlockPos pos) {
            BlockState glowing = ACBlocks.GLOWING_DARKSTONE_BRICKS.get().defaultBlockState();
            BlockState brickSlab = ACBlocks.DARKSTONE_BRICK_SLAB.get().defaultBlockState();
            BlockState cobble = ACBlocks.DARKSTONE_COBBLESTONE.get().defaultBlockState();

            for (int i = -4; i < 5; i++) {
                for (int j = -6; j < 7; j++) {
                    boolean flag = i > -2 && i < 2;
                    boolean flag1 = i > -4 && i < 4;

                    for (int k = 0; k < 2; k++) {
                        if (j == -6 || j == 6) {
                            if (flag) {
                                air(level, pos.offset(i, k + 2, j));
                                air(level, pos.offset(j, k + 2, i));
                            }
                        }
                        if (j == -5 || j == 5) {
                            if (flag1) {
                                air(level, pos.offset(i, k + 2, j));
                                air(level, pos.offset(j, k + 2, i));
                            }
                        }
                        if (j > -5 && j < 5) {
                            air(level, pos.offset(i, k + 2, j));
                            air(level, pos.offset(j, k + 2, i));
                        }
                    }

                    if (j == -6 || j == 6) {
                        if (flag) {
                            set(level, pos.offset(j, 1, i), brickSlab);
                            set(level, pos.offset(i, 1, j), brickSlab);
                        }
                    }
                    if (j == -5 || j == 5) {
                        if (flag1) {
                            set(level, pos.offset(j, 1, i), flag ? brick(rand) : brickSlab);
                            set(level, pos.offset(i, 1, j), flag ? brick(rand) : brickSlab);
                        }
                    }
                    if (j == -4 || j == 4) {
                        set(level, pos.offset(j, 1, i), i == -4 || i == 4 ? brickSlab : flag ? cobble : brick(rand));
                        set(level, pos.offset(i, 1, j), i == -4 || i == 4 ? brickSlab : flag ? cobble : brick(rand));
                    }
                    if (j > -4 && j < 4) {
                        if (flag1) {
                            set(level, pos.offset(j, 1, i), cobble);
                            set(level, pos.offset(i, 1, j), cobble);
                        }
                    }
                }
            }

            set(level, pos.above(2), cobble);
            set(level, pos.offset(3, 2, 0), cobble);
            set(level, pos.offset(-3, 2, 0), cobble);
            set(level, pos.offset(0, 2, 3), cobble);
            set(level, pos.offset(0, 2, -3), cobble);
            set(level, pos.offset(2, 2, 2), cobble);
            set(level, pos.offset(2, 2, -2), cobble);
            set(level, pos.offset(-2, 2, 2), cobble);
            set(level, pos.offset(-2, 2, -2), cobble);

            for (int i = 0; i < 2; i++) {
                set(level, pos.offset(4, 2 + i, 2), i == 0 ? brick(rand) : glowing);
                set(level, pos.offset(4, 2 + i, -2), i == 0 ? brick(rand) : glowing);
                set(level, pos.offset(-4, 2 + i, 2), i == 0 ? brick(rand) : glowing);
                set(level, pos.offset(-4, 2 + i, -2), i == 0 ? brick(rand) : glowing);

                set(level, pos.offset(2, 2 + i, 4), i == 0 ? brick(rand) : glowing);
                set(level, pos.offset(-2, 2 + i, 4), i == 0 ? brick(rand) : glowing);
                set(level, pos.offset(2, 2 + i, -4), i == 0 ? brick(rand) : glowing);
                set(level, pos.offset(-2, 2 + i, -4), i == 0 ? brick(rand) : glowing);
            }

            return true;
        }
    }

    /** 仪式场（立柱变体）：一圈黑石砖柱 + 四角三层雕纹柱。 */
    public static final class RitualGroundsColumns extends Base {
        @Override
        protected boolean build(WorldGenLevel level, RandomSource rand, BlockPos pos) {
            BlockState chiseled = ACBlocks.CHISELED_DARKSTONE_BRICK.get().defaultBlockState();
            BlockState brickSlab = ACBlocks.DARKSTONE_BRICK_SLAB.get().defaultBlockState();
            BlockState cobble = ACBlocks.DARKSTONE_COBBLESTONE.get().defaultBlockState();

            for (int i = -3; i < 4; i++) {
                for (int j = -5; j < 6; j++) {
                    boolean flag = i > -2 && i < 2;
                    boolean flag1 = i > -4 && i < 4;

                    for (int k = 0; k < 4; k++) {
                        if (j == -5 || j == 5) {
                            if (flag) {
                                air(level, pos.offset(i, k + 1, j));
                                air(level, pos.offset(j, k + 1, i));
                            }
                        }
                        if (j > -5 && j < 5) {
                            air(level, pos.offset(i, k + 1, j));
                            air(level, pos.offset(j, k + 1, i));
                        }
                    }

                    if (j == -5 || j == 5) {
                        if (flag) {
                            set(level, pos.offset(j, 0, i), brick(rand));
                            set(level, pos.offset(i, 0, j), brick(rand));

                            set(level, pos.offset(j, 4, i), brickSlab);
                            set(level, pos.offset(i, 4, j), brickSlab);
                        }
                    }
                    if (j == -4 || j == 4) {
                        if (flag1) {
                            set(level, pos.offset(j, 0, i), brick(rand));
                            set(level, pos.offset(i, 0, j), brick(rand));
                            if (i != 0) {
                                set(level, pos.offset(j, 4, i), brickSlab);
                                set(level, pos.offset(i, 4, j), brickSlab);
                            }
                        }
                    }
                    if (j > -4 && j < 4) {
                        if (flag1) {
                            set(level, pos.offset(j, 0, i), brick(rand));
                            set(level, pos.offset(i, 0, j), brick(rand));
                            if ((j == -3 || j == 3) && (i == -3 || i == 3)) {
                                set(level, pos.offset(j, 4, i), brickSlab);
                                set(level, pos.offset(i, 4, j), brickSlab);
                            }
                        }
                    }
                }
            }

            set(level, pos.above(), cobble);
            set(level, pos.offset(3, 1, 0), cobble);
            set(level, pos.offset(-3, 1, 0), cobble);
            set(level, pos.offset(0, 1, 3), cobble);
            set(level, pos.offset(0, 1, -3), cobble);
            set(level, pos.offset(2, 1, 2), cobble);
            set(level, pos.offset(2, 1, -2), cobble);
            set(level, pos.offset(-2, 1, 2), cobble);
            set(level, pos.offset(-2, 1, -2), cobble);

            for (int i = 0; i < 3; i++) {
                set(level, pos.offset(4, 1 + i, 2), i == 1 ? chiseled : brick(rand));
                set(level, pos.offset(4, 1 + i, -2), i == 1 ? chiseled : brick(rand));
                set(level, pos.offset(-4, 1 + i, 2), i == 1 ? chiseled : brick(rand));
                set(level, pos.offset(-4, 1 + i, -2), i == 1 ? chiseled : brick(rand));

                set(level, pos.offset(2, 1 + i, 4), i == 1 ? chiseled : brick(rand));
                set(level, pos.offset(-2, 1 + i, 4), i == 1 ? chiseled : brick(rand));
                set(level, pos.offset(2, 1 + i, -4), i == 1 ? chiseled : brick(rand));
                set(level, pos.offset(-2, 1 + i, -4), i == 1 ? chiseled : brick(rand));
            }

            return true;
        }
    }

    private ACDarklandsStructures() {
    }
}
