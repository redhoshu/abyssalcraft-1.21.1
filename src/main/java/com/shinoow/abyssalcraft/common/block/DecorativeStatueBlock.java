package com.shinoow.abyssalcraft.common.block;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.common.blockentity.DecorativeStatueBlockEntity;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 装饰雕像（原作 {@code common/blocks/BlockDecorativeStatue}）。
 * <p>
 * 与崇拜雕像 {@link StatueBlock} 长得一模一样（同一套 OBJ 模型），但：
 * <ul>
 *   <li>没有任何方块实体逻辑：不参与能量之地结构、不产出 PE、不能插符咒；</li>
 *   <li>没有 {@code amplifier} 状态，只有朝向；</li>
 *   <li>提示里明说"纯装饰，不会有任何作用"（原作 {@code tooltip.decorativestatue}）。</li>
 * </ul>
 * 因为要画 OBJ 几何，仍然挂一个空的方块实体，交给 {@code DecorativeStatueRenderer} 渲染。
 */
public class DecorativeStatueBlock extends BaseEntityBlock {

    public static final MapCodec<DecorativeStatueBlock> CODEC = simpleCodec(DecorativeStatueBlock::new);

    /** 原作 {@code getBoundingBox}：0.25–0.75 的方柱，整格高。 */
    private static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 16.0D, 12.0D);

    public DecorativeStatueBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
    }

    /** 装饰雕像复用对应崇拜雕像的 OBJ 数据（{@code decorative_cthulhu_statue} → {@code cthulhu_statue}）。 */
    public static net.minecraft.resources.ResourceLocation modelIdOf(Block block) {
        net.minecraft.resources.ResourceLocation id =
                net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block);
        String path = id.getPath();
        if (path.startsWith("decorative_")) {
            path = path.substring("decorative_".length());
        }
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(id.getNamespace(), path);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING);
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

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DecorativeStatueBlockEntity(pos, state);
    }
}
