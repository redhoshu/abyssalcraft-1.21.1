package com.shinoow.abyssalcraft.common.item;

import com.shinoow.abyssalcraft.common.entity.misc.EntitySinglePortal;
import com.shinoow.abyssalcraft.registry.ACEntities;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * 守门者之杖（原作 {@code common/items/ItemStaff}）。
 * <p>
 * 深渊守门者扎哈尔的权杖：潜行右键在可用维度间循环切换目标（只往后切，与原作一致），
 * 对着地面右键在方块上方放一道一次性传送门（{@code EntitySinglePortal}），
 * 目标维度就是当前所选项；目标恰好是脚下维度时提示「什么也没发生」。
 * 传送门是一次性的，进去的生物被送走、门随即消失。
 */
public class ItemStaffOfTheGatekeeper extends Item {

    public ItemStaffOfTheGatekeeper(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // 原作只有潜行右键才切维度，普通右键空气不做任何事。
        if (!level.isClientSide && player.isShiftKeyDown()) {
            // 原作 ItemStaff：不过滤钥匙等级，直接在**全部**注册维度里往后切一个。
            List<ResourceKey<Level>> dims = ItemGatewayKey.allDimensions();
            if (!dims.isEmpty()) {
                int index = dims.indexOf(ItemGatewayKey.targetOf(stack, level.dimension()));
                if (index < 0) {
                    index = 0;
                }
                ResourceKey<Level> chosen = dims.get(Math.floorMod(index + 1, dims.size()));
                ItemGatewayKey.setTarget(stack, chosen);
                player.displayClientMessage(ItemGatewayKey.dimensionName(chosen), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }
        ItemStack stack = context.getItemInHand();
        ResourceKey<Level> destination = ItemGatewayKey.targetOf(stack, serverLevel.dimension());
        if (destination.equals(serverLevel.dimension())) {
            player.displayClientMessage(
                    Component.translatable("message.portalplacer.error.2"), true);
            return InteractionResult.SUCCESS;
        }
        EntitySinglePortal portal = ACEntities.SINGLE_PORTAL.get().create(serverLevel);
        if (portal == null) {
            return InteractionResult.PASS;
        }
        portal.moveTo(context.getClickedPos().getX() + 0.5D,
                context.getClickedPos().getY() + 1.0D,
                context.getClickedPos().getZ() + 0.5D, player.getYRot(), 0.0F);
        portal.setDestination(destination);
        serverLevel.addFreshEntity(portal);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        // 原作五行都是默认色，维度行无论有没有世界对象都会打印。
        tooltip.add(Component.translatable("tooltip.staff.1"));
        tooltip.add(Component.translatable("tooltip.staff.2"));
        tooltip.add(Component.translatable("tooltip.staff.3"));
        tooltip.add(Component.translatable("tooltip.staff.4"));
        tooltip.add(Component.translatable("tooltip.staff.5"));
        ResourceKey<Level> target = ItemGatewayKey.targetOf(stack,
                context.level() != null ? context.level().dimension() : Level.OVERWORLD);
        tooltip.add(Component.translatable("tooltip.portalplacer.3", ItemGatewayKey.dimensionName(target)));
        if (context.level() != null) {
            // 原作 ItemStaff#addInformation：判据是「目标是当前维度」或「当前维度不支持开传送门」，
            // 与钥匙不同，这里不看钥匙等级（法杖没有 keyType）。
            boolean sameDim = context.level().dimension().equals(target);
            boolean dimBlocked = !com.shinoow.abyssalcraft.api.ritual.RitualRegistry.instance()
                    .canPerformAction(context.level().dimension().location(), 4);
            if (sameDim || dimBlocked) {
                tooltip.add(Component.translatable("tooltip.portalplacer.4")
                        .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
            }
        }
    }
}
