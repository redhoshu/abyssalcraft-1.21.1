package com.shinoow.abyssalcraft.common.block;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.api.ritual.NecronomiconRitual;
import com.shinoow.abyssalcraft.api.ritual.RitualRegistry;
import com.shinoow.abyssalcraft.common.blockentity.RitualAltarBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.RitualPedestalBlockEntity;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.item.NecronomiconItem;
import com.shinoow.abyssalcraft.common.knowledge.PlayerKnowledge;
import com.shinoow.abyssalcraft.common.ritual.RitualUtil;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 仪式祭坛（原作 {@code BlockRitualAltar}）。
 * <p>
 * 手持死灵之书右键：检查八个基座 + 供品 + 知识 + PE 后开始仪式；
 * 其他情况右键：把手中物品摆上祭坛，或把祭坛上的东西取回。
 */
public class RitualAltarBlock extends BaseEntityBlock {

    public static final MapCodec<RitualAltarBlock> CODEC = simpleCodec(RitualAltarBlock::new);
    private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 13.0D, 14.0D);

    /** 累计发出了多少次「缺祭品」提示；仅供自检探针断言。 */
    public static int missingSacrificeHints;

    /** 带铁砧修补代价的书（原作用 NBT 里的 {@code RepairCost} 判断「篡改」）。 */
    private static boolean isTamperedBook(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Integer cost = stack.get(net.minecraft.core.component.DataComponents.REPAIR_COST);
        return cost != null && cost > 0;
    }

    public RitualAltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RitualAltarBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ACBlockEntities.RITUAL_ALTAR.get(), RitualAltarBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (hand != InteractionHand.MAIN_HAND) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(level.getBlockEntity(pos) instanceof RitualAltarBlockEntity altar)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (stack.getItem() instanceof NecronomiconItem && !player.isShiftKeyDown()) {
            tryStartRitual(level, pos, player, altar, stack);
            return ItemInteractionResult.SUCCESS;
        }
        swapStoredItem(altar, player, hand, stack);
        return ItemInteractionResult.SUCCESS;
    }

    private void tryStartRitual(Level level, BlockPos pos, Player player, RitualAltarBlockEntity altar, ItemStack book) {
        if (altar.isPerformingRitual()) {
            player.displayClientMessage(Component.translatable("message.abyssalcraft.ritual.busy"), true);
            return;
        }
        List<RitualPedestalBlockEntity> pedestals = RitualUtil.findPedestals(level, pos);
        if (pedestals == null) {
            player.displayClientMessage(Component.translatable("message.abyssalcraft.ritual.no_pedestals"), true);
            return;
        }
        List<ItemStack> stacks = pedestals.stream().map(RitualPedestalBlockEntity::getStored).toList();
        int bookType = book.getItem() instanceof NecronomiconItem necronomicon
                ? necronomicon.getBookType()
                : NecronomiconRitual.BOOK_NECRONOMICON;
        // 原作 TileEntityRitualAltar#performRitual 的第一道门槛：当前维度必须允许这本书做仪式动作。
        // 主世界 0 / 荒原 1 / 恐惧之地 2 / 奥穆索 3 / 黑暗领域 0 / 下界 0 / 末地 0；未注册维度一律拒绝。
        if (!RitualRegistry.instance().canPerformAction(level.dimension().location(), bookType)) {
            int required = RitualRegistry.instance().getRequiredBookType(level.dimension().location());
            if (required == RitualRegistry.NO_BOOKTYPE) {
                player.displayClientMessage(
                        Component.translatable("message.abyssalcraft.ritual.wrong_dimension"), true);
            } else {
                player.displayClientMessage(
                        Component.translatable("message.abyssalcraft.ritual.book_too_weak", required), true);
            }
            return;
        }
        ItemStack sacrifice = altar.getStored();
        NecronomiconRitual ritual = RitualRegistry.instance()
                .find(level.dimension().location(), bookType, stacks, sacrifice);
        if (ritual == null) {
            // 原作 TileEntityRitualAltar：供品齐全但祭坛上没摆（或摆错）祭品时，单独提示缺祭品。
            if (RitualRegistry.instance().findMissingSacrifice(level.dimension().location(), bookType, stacks) != null) {
                com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[RITUAL] 供品齐全但缺祭品（missingsacrifice） 玩家={}", player.getName().getString());
                missingSacrificeHints++;
                player.displayClientMessage(Component.translatable("message.ritual.missingsacrifice"), true);
            } else {
                player.displayClientMessage(Component.translatable("message.abyssalcraft.ritual.no_match"), true);
            }
            return;
        }
        if (ritual.getResearchItem() != null && !PlayerKnowledge.of(player).canUnlock(ritual.getResearchItem(), player)) {
            player.displayClientMessage(Component.translatable("message.abyssalcraft.ritual.locked"), true);
            return;
        }
        // 原作 canCompleteRitual：像汇聚附魔这种仪式要求祭坛上放的是可附魔物品或空白书。
        if (ritual.getPrecondition() != null && !ritual.getPrecondition().test(sacrifice, stacks)) {
            // 原作 NecronomiconMassEnchantRitual：关掉 enchantMergedBooks 后，铁砧修过的书会被判为篡改。
            if (ritual.getId().getPath().equals("massEnchantment")
                    && !com.shinoow.abyssalcraft.config.ACConfig.ENCHANT_MERGED_BOOKS.get()
                    && stacks.stream().anyMatch(RitualAltarBlock::isTamperedBook)) {
                player.displayClientMessage(Component.translatable("message.ritual.massenchanttamper"), true);
            } else {
                player.displayClientMessage(Component.translatable("message.abyssalcraft.ritual.bad_offering"), true);
            }
            return;
        }
        // 原作 canCompleteRitual：净化/治疫/清理/侵染四条环境仪式还要求祭坛附近是特定群系。
        if (ritual.getWorldCondition() != null && level instanceof net.minecraft.server.level.ServerLevel serverLevel
                && !ritual.getWorldCondition().test(serverLevel, pos)) {
            player.displayClientMessage(Component.translatable("message.abyssalcraft.ritual.bad_location"), true);
            return;
        }
        // 原作 canCompleteRitual 里带玩家的那些（例如房屋仪式要求玩家珊瑚ium 化）。
        if (ritual.getPlayerCondition() != null && player instanceof ServerPlayer serverPlayer
                && !ritual.getPlayerCondition().test(serverPlayer)) {
            player.displayClientMessage(Component.translatable("message.abyssalcraft.ritual.player_condition"), true);
            return;
        }
        if (ItemPE.get(book) < ritual.getRequiredEnergy()) {
            player.displayClientMessage(Component.translatable("message.abyssalcraft.ritual.no_energy",
                    String.format("%.0f", ritual.getRequiredEnergy())), true);
            return;
        }
        // 活体祭品（本移植新增，仅「自由的卷轴」用）：祭坛周围 8 格内必须凑齐 4 只鸡 + 4 只猪。
        if (!ritual.getSacrificeMobs().isEmpty()) {
            var missing = RitualUtil.missingSacrificeMobs(level, pos, ritual.getSacrificeMobs());
            if (!missing.isEmpty()) {
                player.displayClientMessage(Component.translatable(
                        "message.abyssalcraft.ritual.missing_sacrifice_mobs",
                        String.join("、", missing)), true);
                return;
            }
        }
        ItemPE.drain(book, ritual.getRequiredEnergy());
        if (!ritual.getSacrificeMobs().isEmpty()) {
            // 开坛即献祭：生物当场消失，免得仪式那 100 tick 里鸡自己跑出范围导致仪式空转。
            RitualUtil.consumeSacrificeMobs(level, pos, ritual.getSacrificeMobs());
        }
        pedestals.forEach(pedestal -> pedestal.setStored(ItemStack.EMPTY));
        altar.setStored(ItemStack.EMPTY);
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        altar.startRitual(ritual, serverPlayer, sacrifice, stacks);
        player.displayClientMessage(Component.translatable("message.abyssalcraft.ritual.started",
                Component.translatable(ritual.getUnlocalizedName())), true);
    }

    private void swapStoredItem(RitualAltarBlockEntity altar, Player player, InteractionHand hand, ItemStack held) {
        ItemStack stored = altar.getStored();
        if (stored.isEmpty() && !held.isEmpty()) {
            altar.setStored(held.copyWithCount(1));
            held.shrink(1);
        } else if (!stored.isEmpty()) {
            altar.setStored(ItemStack.EMPTY);
            if (held.isEmpty()) {
                player.setItemInHand(hand, stored);
            } else if (!player.getInventory().add(stored)) {
                player.drop(stored, false);
            }
        }
    }

    /**
     * 祭坛粒子（原作 {@code BlockRitualAltar#randomDisplayTick}）：
     * 台面四角各冒一缕黑烟；正在举行仪式时四角换成蓝色火焰，否则是普通火焰。
     */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource random) {
        if (!com.shinoow.abyssalcraft.config.ACConfig.particleBlock()) {
            return;
        }
        double[][] corners = {
                {pos.getX() + 0.75D, pos.getY() + 1.05D, pos.getZ() + 0.75D},
                {pos.getX() + 0.25D, pos.getY() + 1.05D, pos.getZ() + 0.75D},
                {pos.getX() + 0.25D, pos.getY() + 1.05D, pos.getZ() + 0.25D},
                {pos.getX() + 0.75D, pos.getY() + 1.05D, pos.getZ() + 0.25D}};
        boolean performing = level.getBlockEntity(pos) instanceof RitualAltarBlockEntity altar
                && altar.isPerformingRitual();
        for (double[] corner : corners) {
            level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE,
                    corner[0], corner[1], corner[2], 0.0D, 0.0D, 0.0D);
            level.addParticle(performing
                            ? com.shinoow.abyssalcraft.registry.ACParticles.BLUE_FLAME.get()
                            : net.minecraft.core.particles.ParticleTypes.FLAME,
                    corner[0], corner[1], corner[2], 0.0D, 0.0D, 0.0D);
        }
    }
}

