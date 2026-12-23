package com.shinoow.abyssalcraft.common.item;

import com.shinoow.abyssalcraft.common.entity.misc.EntityPSDLTracker;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.common.world.ACStrongholdExplored;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 蕴能石追踪器（原作 {@code ItemPowerstoneTracker}）。
 * <p>
 * 右键：在荒原之海里朝**最近的未探索深渊要塞**扔出一枚追踪器（末影之眼那套手感），
 * 生存模式消耗一枚；指着的方块本来就是蕴能石时不开扔（原作 {@code PASS}）；其它维度直接失败。
 * </p>
 */
public class ItemPowerstoneTracker extends Item {

    /** 原作 {@code getNearestStructurePos(world, "AbyStronghold", pos, true)} 对应的结构标签。 */
    private static final TagKey<Structure> ABY_STRONGHOLDS = TagKey.create(
            Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath("abyssalcraft", "aby_strongholds"));

    public ItemPowerstoneTracker(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // 原作：正对着蕴能石时不触发
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0F, false);
        if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK
                && level.getBlockState(blockHit.getBlockPos()).is(ACBlocks.DREADLANDS_INFUSED_POWERSTONE.get())) {
            return InteractionResultHolder.pass(stack);
        }

        if (!level.isClientSide && level.dimension() == ACDimensionIds.ABYSSAL_WASTELAND
                && level instanceof ServerLevel serverLevel) {
            BlockPos target = findNearestUnexploredStronghold(serverLevel, player.blockPosition());
            if (target != null) {
                EntityPSDLTracker tracker = ACEntities.PSDL_TRACKER.get().create(serverLevel);
                if (tracker != null) {
                    tracker.moveTo(player.getX(), player.getY(), player.getZ(), 0.0F, 0.0F);
                    tracker.moveTowards(target);
                    serverLevel.addFreshEntity(tracker);
                }
                serverLevel.playSound(null, player.blockPosition(), SoundEvents.ENDER_EYE_LAUNCH,
                        SoundSource.NEUTRAL, 0.5F, 0.4F / (level.random.nextFloat() * 0.4F + 0.8F));
                serverLevel.levelEvent(1003, player.blockPosition(), 0);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                return InteractionResultHolder.success(stack);
            }
        }
        return InteractionResultHolder.fail(stack);
    }

    /** 原作带 {@code true} 的「找最近的未探索要塞」：跳过已被挖掉蕴能石的要塞。 */
    private static BlockPos findNearestUnexploredStronghold(ServerLevel level, BlockPos from) {
        BlockPos searchFrom = from;
        for (int attempt = 0; attempt < 8; attempt++) {
            BlockPos found = level.findNearestMapStructure(ABY_STRONGHOLDS, searchFrom, 100, false);
            if (found == null) {
                return null;
            }
            if (!ACStrongholdExplored.get(level).isExplored(found)) {
                return found;
            }
            // 已探索 → 从该点再往外一点继续找，绕开它
            searchFrom = found.offset(64, 0, 64);
        }
        return null;
    }

    /** 原作 {@code hasEffect} 恒为真：物品一直带附魔光效。 */
    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
