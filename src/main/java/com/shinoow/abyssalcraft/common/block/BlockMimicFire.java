package com.shinoow.abyssalcraft.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.GameRules;

/**
 * 拟态火焰（原作 {@code BlockMimicFire extends BlockFire}）。
 *
 * <p>它和普通火的区别只有三条，但每条都改变手感：
 * <ul>
 *   <li>{@code tickRate=1}（普通火 30+rand(10)）：火苗几乎每 tick 都在推进，
 *       1.21 里 {@code getFireTickDelay} 是私有静态，所以这里整段重写了 {@code tick}；</li>
 *   <li>下雨立刻灭（普通火是按 {@code 0.2 + age*0.03} 的概率灭）；</li>
 *   <li>扩散整段被 {@code rand.nextFloat() < 0.2} 包住——原作就是这么写的，
 *       所以它烧得又急又不容易无限蔓延。</li>
 * </ul>
 */
public class BlockMimicFire extends FireBlock {

    public BlockMimicFire(Properties properties) {
        super(properties);
    }

    /** 自检入口：{@code tick} 是 protected，探针在另一个包里，这里开一个壳。 */
    public void probeTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        this.tick(state, level, pos, random);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // 原作 tickRate(World) = 1
        level.scheduleTick(pos, this, 1 + random.nextInt(10));
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOFIRETICK)) {
            return;
        }
        // 原作：canPlaceBlockAt 失败就地消失
        if (!state.canSurvive(level, pos)) {
            level.removeBlock(pos, false);
            return;
        }
        // 原作：isRaining() && canDie(world,pos) → 立刻灭
        if (level.isRaining() && this.isNearRain(level, pos)) {
            level.removeBlock(pos, false);
            return;
        }

        int age = state.getValue(AGE);
        if (age < 4) {
            age = Math.min(15, age + random.nextInt(3) / 2);
            level.setBlock(pos, state.setValue(AGE, age), 4);
        }

        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        boolean fireSource = below.isFireSource(level, belowPos, Direction.UP);

        if (!fireSource) {
            if (!this.neighborCanCatchFire(level, pos)) {
                if (!below.isFaceSturdy(level, belowPos, Direction.UP) || age > 3) {
                    level.removeBlock(pos, false);
                }
                return;
            }
            if (!this.canCatchFire(level, belowPos, Direction.UP) && age >= 4 && random.nextInt(4) == 0) {
                level.removeBlock(pos, false);
                return;
            }
        }

        boolean humid = level.getBiome(pos).is(BiomeTags.INCREASED_FIRE_BURNOUT);
        int offset = humid ? -50 : 0;

        // 原作：整段扩散被 20% 概率卡住
        if (random.nextFloat() < 0.2F) {
            this.checkBurnOut(level, pos.east(), 300 + offset, random, age, Direction.WEST);
            this.checkBurnOut(level, pos.west(), 300 + offset, random, age, Direction.EAST);
            this.checkBurnOut(level, pos.below(), 250 + offset, random, age, Direction.UP);
            this.checkBurnOut(level, pos.above(), 250 + offset, random, age, Direction.DOWN);
            this.checkBurnOut(level, pos.north(), 300 + offset, random, age, Direction.SOUTH);
            this.checkBurnOut(level, pos.south(), 300 + offset, random, age, Direction.NORTH);

            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    for (int dy = -1; dy <= 4; ++dy) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        int chance = 100;
                        if (dy > 1) {
                            chance += (dy - 1) * 100;
                        }
                        cursor.setWithOffset(pos, dx, dy, dz);
                        int encouragement = this.igniteOdds(level, cursor);
                        if (encouragement <= 0) {
                            continue;
                        }
                        int odds = (encouragement + 40 + level.getDifficulty().getId() * 7) / (age + 30);
                        if (humid) {
                            odds /= 2;
                        }
                        if (odds > 0 && random.nextInt(chance) <= odds
                                && (!level.isRaining() || !this.isNearRain(level, cursor))) {
                            int newAge = Math.min(15, age + random.nextInt(5) / 4);
                            level.setBlock(cursor, this.getStateForPlacement(level, cursor).setValue(AGE, newAge), 3);
                        }
                    }
                }
            }
        }
    }

    /** 原作 {@code tryCatchFire}。 */
    private void checkBurnOut(Level level, BlockPos pos, int chance, RandomSource random, int age, Direction face) {
        BlockState state = level.getBlockState(pos);
        int flammability = state.getFlammability(level, pos, face);
        if (random.nextInt(chance) < flammability) {
            state.onCaughtFire(level, pos, face, null);
            if (random.nextInt(age + 10) < 5 && !level.isRainingAt(pos)) {
                int newAge = Math.min(age + random.nextInt(5) / 4, 15);
                level.setBlock(pos, this.getStateForPlacement(level, pos).setValue(AGE, newAge), 3);
            } else {
                level.removeBlock(pos, false);
            }
        }
    }

    /** 原作 {@code canNeighborCatchFire}。 */
    private boolean neighborCanCatchFire(LevelReader level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (this.canCatchFire(level, pos.relative(direction), direction.getOpposite())) {
                return true;
            }
        }
        return false;
    }

    /** 原作 {@code getNeighborEncouragement}。 */
    private int igniteOdds(LevelReader level, BlockPos pos) {
        if (!level.isEmptyBlock(pos)) {
            return 0;
        }
        int best = 0;
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            best = Math.max(level.getBlockState(neighbor)
                    .getFireSpreadSpeed(level, neighbor, direction.getOpposite()), best);
        }
        return best;
    }
}
