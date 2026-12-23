package com.shinoow.abyssalcraft.common.block;

import com.shinoow.abyssalcraft.common.util.BossDialog;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.common.worldgen.ACLegacyMultiPartStructure;
import com.shinoow.abyssalcraft.registry.ACItems;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 封印锁（原作 {@code BlockSealingLock}）。
 * <p>
 * 恐惧之地里的巢穴入口顶部就压着这块锁：拿封印钥匙右键它，锁本身消失，整套查加罗斯巢穴
 * （六块拼片）从这个坐标往下铺开，钥匙消耗一把。其它维度使用只会收到一条报错提示。
 * 原作判定：{@code stack.getItem() == ACItems.sealing_key} + 维度必须是恐惧之地。
 */
public class BlockSealingLock extends Block {

    /** 原作包围盒 {@code (0.20, 0, 0.20) → (0.8, 0.95, 0.8)}。 */
    private static final VoxelShape SHAPE = Block.box(3.2D, 0.0D, 3.2D, 12.8D, 15.2D, 12.8D);

    public BlockSealingLock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isOcclusionShapeFullBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return false;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 0.8F;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!stack.is(ACItems.SEALING_KEY.get())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!ACDimensionIds.DREADLANDS.equals(level.dimension())) {
            player.displayClientMessage(Component.translatable("message.dreadaltar.error.3"), true);
            return ItemInteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel server)) {
            return ItemInteractionResult.SUCCESS;
        }

        level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.PLAYERS, 0.5F, 1.0F);
        // 原作：以查伽洛斯的口吻广播「啊，我似乎有一位来客……」
        BossDialog.chagaroth(server, Component.translatable("message.dreadaltartop.spawn"));

        // 原作顺序：先挖掉锁，再从锁的坐标生成巢穴
        level.destroyBlock(pos, false);
        new ACLegacyMultiPartStructure.ChagarothLair().placeAt(server, pos, server.getRandom());

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return InteractionResult.PASS;
    }
}
