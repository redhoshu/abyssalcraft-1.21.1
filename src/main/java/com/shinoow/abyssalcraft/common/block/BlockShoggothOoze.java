package com.shinoow.abyssalcraft.common.block;

import com.shinoow.abyssalcraft.api.entity.IShoggothEntity;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 修格斯黏液（原作 {@code BlockShoggothOoze}）：1–8 层，每层 2 像素高。
 * <p>
 * 逐条对齐 1.12.2 的 {@code BlockShoggothOoze}：
 * <ul>
 *   <li>形状按层高 {@code layers × 2px}，但**碰撞箱比外观薄一层**（{@code (layers-1) × 2px}），
 *       所以 1 层软泥踩上去没有碰撞（原作 {@code getCollisionBoundingBox}）；</li>
 *   <li>层数 &lt; 5 时可直接穿行（原作 {@code isPassable}）；</li>
 *   <li>非修格斯生物踩上去水平速度 ×0.4，护腿每 60 tick、靴子每 40 tick 掉耐久，埃萨修姆护腿/靴免疫；</li>
 *   <li>随机刻：{@code nextInt(10)==0} 且上方亮度 ≥13（要在见光处）才衰减：8 层直接变成该维度的地表方块，
 *       2–7 层减一层，1 层消失（原作 {@code updateTick} + {@code getState}）；</li>
 *   <li>支撑规则（原作 {@code canPlaceBlockAt}）：下方不能是修格斯生物质或独石，树叶可支撑、
 *       8 层软泥可支撑、其余必须是实心不透明方块；不足 8 层时失去支撑就直接消失；</li>
 *   <li>放置到已有的软泥上会叠加一层（原作 {@code ItemShoggothOoze#canPlaceBlockOnSide}）。</li>
 * </ul>
 */
public class BlockShoggothOoze extends Block {

    public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;
    /** 原作 {@code OOZE_AABB}：索引即层数，0 层是零高度。 */
    private static final VoxelShape[] SHAPES = new VoxelShape[9];
    /** 碰撞箱：比外观薄一层。 */
    private static final VoxelShape[] COLLISIONS = new VoxelShape[9];

    static {
        for (int i = 0; i < 9; ++i) {
            SHAPES[i] = Block.box(0.0D, 0.0D, 0.0D, 16.0D, i * 2.0D, 16.0D);
            COLLISIONS[i] = Block.box(0.0D, 0.0D, 0.0D, 16.0D, i == 0 ? 0.0D : (i - 1) * 2.0D, 16.0D);
        }
    }

    public BlockShoggothOoze() {
        super(Properties.of()
                .mapColor(MapColor.COLOR_GREEN)
                .strength(1.0F)
                .sound(SoundType.SLIME_BLOCK)
                .noOcclusion()
                .randomTicks()
                .isViewBlocking((state, level, pos) -> state.getValue(LAYERS) >= 8)
                .isSuffocating((state, level, pos) -> false));
        this.registerDefaultState(this.stateDefinition.any().setValue(LAYERS, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LAYERS);
    }

    // ------------------------------------------------------------------ 形状

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(LAYERS)];
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                           CollisionContext context) {
        return COLLISIONS[state.getValue(LAYERS)];
    }

    /** 原作 {@code isPassable}：低于 5 层可以穿过去。 */
    @Override
    protected boolean isPathfindable(BlockState state, net.minecraft.world.level.pathfinder.PathComputationType type) {
        return state.getValue(LAYERS) < 5 && type == net.minecraft.world.level.pathfinder.PathComputationType.LAND;
    }

    @Override
    public net.minecraft.world.level.pathfinder.PathType getBlockPathType(BlockState state, BlockGetter level,
            BlockPos pos, net.minecraft.world.entity.Mob mob) {
        return state.getValue(LAYERS) < 5
                ? net.minecraft.world.level.pathfinder.PathType.OPEN
                : net.minecraft.world.level.pathfinder.PathType.BLOCKED;
    }

    // ------------------------------------------------------------------ 放置 / 支撑

    /** 原作 {@code isReplaceable}：只有 1 层会被别的方块直接顶掉。 */
    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        int layers = state.getValue(LAYERS);
        if (layers == 1) {
            return true;
        }
        return layers < 8 && context.getItemInHand().is(this.asItem());
    }

    /** 原作 {@code ItemShoggothOoze#canPlaceBlockOnSide}：往已有软泥上放就叠一层。 */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState existing = context.getLevel().getBlockState(context.getClickedPos());
        if (existing.is(this) && existing.getValue(LAYERS) < 8) {
            return existing.setValue(LAYERS, existing.getValue(LAYERS) + 1);
        }
        return this.defaultBlockState();
    }

    /** 原作 {@code canPlaceBlockAt}：树叶、8 层软泥、实心不透明方块能支撑；生物质与独石不能。 */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        if (below.is(ACBlocks.SHOGGOTH_BIOMASS.get()) || below.is(ACBlocks.MONOLITHSTONE.get())) {
            return false;
        }
        if (below.is(BlockTags.LEAVES)) {
            return true;
        }
        if (below.is(this) && below.getValue(LAYERS) == 8) {
            return true;
        }
        return below.isSolidRender(level, belowPos) && below.blocksMotion();
    }

    /** 原作 {@code neighborChanged}：不到 8 层且失去支撑 → 直接消失。 */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   BlockPos neighborPos, boolean movedByPiston) {
        if (state.getValue(LAYERS) < 8 && !this.canSurvive(state, level, pos)) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            return;
        }
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
    }

    // ------------------------------------------------------------------ 踩踏

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof IShoggothEntity) {
            return;
        }
        // 原作只把水平速度乘 0.4，不套 1.21 的 makeStuckInBlock
        net.minecraft.world.phys.Vec3 motion = entity.getDeltaMovement();
        entity.setDeltaMovement(motion.x * 0.4D, motion.y, motion.z * 0.4D);
        if (level.isClientSide || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (living.tickCount % 60 == 0) {
            damageArmor(living, EquipmentSlot.LEGS, ACItems.ETHAXIUM_LEGGINGS.get());
        }
        if (living.tickCount % 40 == 0) {
            damageArmor(living, EquipmentSlot.FEET, ACItems.ETHAXIUM_BOOTS.get());
        }
    }

    private static void damageArmor(LivingEntity living, EquipmentSlot slot, net.minecraft.world.item.Item immune) {
        ItemStack stack = living.getItemBySlot(slot);
        if (!stack.isEmpty() && stack.getItem() != immune) {
            stack.hurtAndBreak(1, living, slot);
        }
    }

    // ------------------------------------------------------------------ 干涸

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // 原作 {@code oozeExpire}：关掉之后软泥不会自己干
        if (!com.shinoow.abyssalcraft.config.ACConfig.flag(
                com.shinoow.abyssalcraft.config.ACConfig.OOZE_EXPIRATION)) {
            return;
        }
        // 原作：nextInt(10)==0 且上方光照 ≥13 才衰减
        if (random.nextInt(10) != 0 || level.getMaxLocalRawBrightness(pos.above()) < 13) {
            return;
        }
        int layers = state.getValue(LAYERS);
        if (layers == 8) {
            level.setBlockAndUpdate(pos, this.groundFor(level));
        } else if (layers > 1) {
            level.setBlockAndUpdate(pos, state.setValue(LAYERS, layers - 1));
        } else {
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.SLIME_BLOCK_BREAK, SoundSource.BLOCKS, 0.4F, 1.0F);
        }
    }

    /** 原作 {@code getState(World)}：8 层软泥干涸后变成该维度的地表方块。 */
    private BlockState groundFor(ServerLevel level) {
        if (level.dimension().equals(ACDimensionIds.ABYSSAL_WASTELAND)) {
            return ACBlocks.ABYSSAL_SAND.get().defaultBlockState();
        }
        if (level.dimension().equals(ACDimensionIds.DREADLANDS)) {
            return ACBlocks.DREADLANDS_DIRT.get().defaultBlockState();
        }
        if (level.dimension().equals(ACDimensionIds.OMOTHOL)) {
            return ACBlocks.OMOTHOL_STONE.get().defaultBlockState();
        }
        if (level.dimension().equals(ACDimensionIds.DARK_REALM)) {
            return ACBlocks.DARKSTONE.get().defaultBlockState();
        }
        if (level.dimension() == Level.NETHER) {
            return Blocks.NETHERRACK.defaultBlockState();
        }
        if (level.dimension() == Level.END) {
            return Blocks.END_STONE.defaultBlockState();
        }
        return Blocks.DIRT.defaultBlockState();
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacent, Direction side) {
        if (side == Direction.UP) {
            return false;
        }
        return adjacent.is(this) && adjacent.getValue(LAYERS) >= state.getValue(LAYERS);
    }
}
