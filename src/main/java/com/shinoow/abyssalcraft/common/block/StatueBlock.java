package com.shinoow.abyssalcraft.common.block;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.api.energy.AmplifierType;
import com.shinoow.abyssalcraft.api.energy.DeityType;
import com.shinoow.abyssalcraft.common.blockentity.StatueBlockEntity;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 神祇雕像（原作 {@code BlockStatue}，7 个变体共用一套逻辑）。
 * <p>
 * 1.21 的资源包不再支持 OBJ 模型，所以方块本身不画几何，
 * 由 {@code StatueRenderer} 读取 {@code objmodels/<方块id>.json} 的原始四边形绘制。
 * 模型 id 直接取方块的注册名（{@code cthulhu_statue} 等），无需每个变体单独写类。
 * <p>
 * {@code amplifier} 状态与原作一致（0..3，1/2/3 分别对应连续/能量/范围），
 * 由方块实体在符咒插拔后回写。
 */
public class StatueBlock extends BaseEntityBlock {

    public static final MapCodec<StatueBlock> CODEC = simpleCodec(StatueBlock::new);

    /** 原作 {@code BlockStatue.AMPLIFIER}：0 = 未激活，1 = 连续，2 = 能量，3 = 范围。 */
    public static final IntegerProperty AMPLIFIER = IntegerProperty.create("amplifier", 0, 3);

    private static final VoxelShape SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 16.0D, 13.0D);

    public StatueBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                .setValue(AMPLIFIER, 0));
    }

    /** 方块 id 即模型 id，例如 {@code abyssalcraft:cthulhu_statue}。 */
    public static ResourceLocation modelIdOf(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block);
    }

    /** 从注册名反推该雕像对应的神祇，例如 {@code yogsothoth_statue} → {@code YOGSOTHOTH}。 */
    @Nullable
    public static DeityType deityOf(Block block) {
        String path = BuiltInRegistries.BLOCK.getKey(block).getPath();
        String stem = path.endsWith("_statue") ? path.substring(0, path.length() - "_statue".length()) : path;
        for (DeityType type : DeityType.values()) {
            if (type.getUnlocalizedName().equals(stem)) {
                return type;
            }
        }
        return null;
    }

    /** 原作 {@code BlockStatue.getAmplifierNumber}：方块状态值由增幅类型决定。 */
    public static int amplifierNumber(@Nullable AmplifierType type) {
        if (type == null) {
            return 0;
        }
        return switch (type) {
            case DURATION -> 1;
            case POWER -> 2;
            case RANGE -> 3;
        };
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, AMPLIFIER);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(HorizontalDirectionalBlock.FACING,
                context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StatueBlockEntity(pos, state);
    }

    /** 雕像要 tick：它是整条 PE 链路唯一的「源头」（原作 TileEntityStatue#update）。 */
    @Nullable
    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
            Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (lvl, pos, st, be) -> {
            if (be instanceof StatueBlockEntity statue) {
                StatueBlockEntity.serverTick(lvl, pos, st, statue);
            }
        };
    }

    @Nullable
    public static StatueBlockEntity statueAt(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof StatueBlockEntity statue ? statue : null;
    }

    public static boolean isStatue(BlockState state) {
        return state.getBlock() instanceof StatueBlock;
    }
}
