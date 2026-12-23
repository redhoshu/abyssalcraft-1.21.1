package com.shinoow.abyssalcraft.common.block;

import com.shinoow.abyssalcraft.common.entity.misc.EntityPortal;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 传送门锚点：插上界门钥匙后在自身正上方开一道通往下一深渊维度的传送门。
 *
 * <p>原作 {@code BlockPortalAnchor} + {@code TileEntityPortalAnchor} 的组合，
 * 这里把「已激活」直接落到方块状态 {@code active} 上，省掉一个方块实体。
 */
public class PortalAnchorBlock extends Block {

    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    /** 无束缚款（原作 {@code BlockUnchainedPortalAnchor}）：不受「两个维度必须互通」限制。 */
    private final boolean unchained;

    public PortalAnchorBlock(Properties properties) {
        this(properties, false);
    }

    public PortalAnchorBlock(Properties properties, boolean unchained) {
        super(properties);
        this.unchained = unchained;
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, Boolean.FALSE));
    }

    /** 是否是「无束缚」款锚点。 */
    public boolean isUnchained() {
        return unchained;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        // 原作 ItemGatewayKey#onItemUse：只有 ItemGatewayKey 能操作锚点；瘟疫钥匙只是纯材料，不参与。
        if (!(stack.getItem() instanceof com.shinoow.abyssalcraft.common.item.ItemGatewayKey keyItem)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        // 且只有 keyType == 3（银钥匙）能开关锚点，其余等级会被扎哈尔拒绝。
        if (keyItem.getKeyType() < 3) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.translatable("message.portalplacer.error.1"), true);
            }
            return ItemInteractionResult.CONSUME;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return ItemInteractionResult.CONSUME;
        }
        // 原作：已激活的锚点再点一下就关门，并把上面的传送门实体清掉。
        if (state.getValue(ACTIVE)) {
            level.setBlockAndUpdate(pos, state.setValue(ACTIVE, Boolean.FALSE));
            removePortals(serverLevel, pos);
            return ItemInteractionResult.CONSUME;
        }
        net.minecraft.resources.ResourceKey<Level> destination =
                com.shinoow.abyssalcraft.common.item.ItemGatewayKey.targetOf(stack, serverLevel.dimension());
        // 原作：areDimensionsCompatible(curr, dest) 才有链条锚点开门；无束缚锚点只要目标不是当前维度即可。
        boolean compatible = !destination.equals(serverLevel.dimension())
                && com.shinoow.abyssalcraft.api.dimension.DimensionDataRegistry.instance()
                        .areDimensionsConnected(serverLevel.dimension().location(), destination.location(),
                                keyItem.getKeyType());
        boolean unchainedOk = this.unchained && !destination.equals(serverLevel.dimension());
        if (!compatible && !unchainedOk) {
            // 原作 message.portalplacer.error.2：目标不可达（含指向自己维度）时什么也不会发生。
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.translatable("message.portalplacer.error.2"), true);
            return ItemInteractionResult.CONSUME;
        }
        level.setBlockAndUpdate(pos, state.setValue(ACTIVE, Boolean.TRUE));
        EntityPortal portal = ACEntities.PORTAL.get().create(serverLevel);
        if (portal != null) {
            portal.setDestination(destination);
            portal.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                    player.getYRot(), 0.0F);
            serverLevel.addFreshEntity(portal);
        }
        // 原作钥匙是可反复使用的安置器，不消耗。
        return ItemInteractionResult.CONSUME;
    }

    /** 清掉锚点上方残留的传送门实体。 */
    private static void removePortals(ServerLevel level, BlockPos pos) {
        net.minecraft.world.phys.AABB area = new net.minecraft.world.phys.AABB(pos).inflate(1.0D).expandTowards(0.0D, 4.0D, 0.0D);
        for (EntityPortal portal : level.getEntitiesOfClass(EntityPortal.class, area)) {
            portal.discard();
        }
    }
}
