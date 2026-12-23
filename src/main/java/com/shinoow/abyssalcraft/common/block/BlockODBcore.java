package com.shinoow.abyssalcraft.common.block;

import com.shinoow.abyssalcraft.common.entity.misc.EntityODBcPrimed;
import com.shinoow.abyssalcraft.config.ACConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 湮灭弹核心（ODB Core），1:1 对应原作 {@code BlockODBcore}：
 * <ul>
 *   <li>碰撞箱 {@code (0.25, 0, 0.25) - (0.75, 1, 0.75)}，非完整方块；</li>
 *   <li>镐子挖掘等级 3（钻石镐）；</li>
 *   <li>红石通电 / 打火石 / 火焰弹 / 着火的箭 都会引爆，生成引信 40 tick 的 {@link EntityODBcPrimed}；</li>
 *   <li>被爆炸摧毁时掉出已点燃的核心，引信随机缩短。</li>
 * </ul>
 */
public class BlockODBcore extends Block {

    public static final BooleanProperty EXPLODE = BooleanProperty.create("explode");

    private static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 16.0D, 12.0D);

    public BlockODBcore(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(EXPLODE, Boolean.FALSE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EXPLODE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(EXPLODE, Boolean.FALSE);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(state.getBlock()) && level.hasNeighborSignal(pos)) {
            this.explode(level, pos, state.setValue(EXPLODE, Boolean.TRUE), null);
            level.removeBlock(pos, false);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   BlockPos neighborPos, boolean movedByPiston) {
        if (level.hasNeighborSignal(pos)) {
            this.explode(level, pos, state.setValue(EXPLODE, Boolean.TRUE), null);
            level.removeBlock(pos, false);
        }
    }

    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE)) {
            this.explode(level, pos, state.setValue(EXPLODE, Boolean.TRUE), player);
            level.removeBlock(pos, false);
            if (stack.is(Items.FLINT_AND_STEEL)) {
                stack.hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            } else if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof AbstractArrow arrow && arrow.isOnFire() && !level.isClientSide) {
            LivingEntity owner = arrow.getOwner() instanceof LivingEntity living ? living : null;
            this.explode(level, pos, level.getBlockState(pos).setValue(EXPLODE, Boolean.TRUE), owner);
            level.removeBlock(pos, false);
        }
    }

    public void explode(Level level, BlockPos pos, BlockState state, LivingEntity placer) {
        if (level.isClientSide) {
            return;
        }
        if (state.getValue(EXPLODE) && !ACConfig.noOdbExplosions()) {
            EntityODBcPrimed odbc = EntityODBcPrimed.spawn(level,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, placer);
            level.addFreshEntity(odbc);
            level.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        if (level.isClientSide || !(level instanceof ServerLevel server)) {
            return;
        }
        LivingEntity placedBy = explosion.getIndirectSourceEntity() instanceof LivingEntity living ? living : null;
        EntityODBcPrimed odbc = EntityODBcPrimed.spawn(server,
                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, placedBy);
        odbc.fuse = server.random.nextInt(odbc.fuse / 4) + odbc.fuse / 8;
        server.addFreshEntity(odbc);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }
}
