package com.shinoow.abyssalcraft.common.item;

import com.shinoow.abyssalcraft.api.energy.AmplifierType;
import com.shinoow.abyssalcraft.api.energy.DeityType;
import com.shinoow.abyssalcraft.api.energy.IAmplifierCharm;
import com.shinoow.abyssalcraft.api.energy.IEnergyManipulator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 增幅符咒（原作 {@code lib/item/ItemCharm}）。
 * <p>
 * 对准「能量操纵器」（神祇雕像）右键：空符咒负责卸下当前增幅，
 * 带增幅的符咒负责挂上；挂上后消耗一枚，和原作一致。
 */
public class ItemCharm extends Item implements IAmplifierCharm {

    @Nullable
    private final AmplifierType amplifier;
    @Nullable
    private final DeityType deity;

    public ItemCharm(Properties properties, @Nullable AmplifierType amplifier, @Nullable DeityType deity) {
        super(properties);
        this.amplifier = amplifier;
        this.deity = deity;
    }

    @Override
    @Nullable
    public AmplifierType getAmplifier() {
        return amplifier;
    }

    @Override
    @Nullable
    public DeityType getDeity() {
        return deity;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockEntity target = context.getLevel().getBlockEntity(context.getClickedPos());
        if (!(target instanceof IEnergyManipulator manipulator)) {
            return InteractionResult.PASS;
        }
        if (context.getLevel().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = context.getItemInHand();
        boolean changed = false;
        if (!manipulator.isActive() && amplifier != null) {
            manipulator.setActive(amplifier, deity);
            stack.shrink(1);
            changed = true;
        } else if (manipulator.isActive() && amplifier == null) {
            manipulator.setActiveAmplifier(null);
            manipulator.setActiveDeity(null);
            changed = true;
        }
        if (changed) {
            context.getLevel().playSound(null, context.getClickedPos(),
                    SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6F, 1.0F);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("ac.text.amplifier")
                .append(": ")
                .append(amplifier == null
                        ? Component.translatable("ac.amplifier.none")
                        : Component.translatable("ac.amplifier." + amplifier.getUnlocalizedName()))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("ac.text.deity")
                .append(": ")
                .append(deity == null
                        ? Component.translatable("ac.deity.none")
                        : Component.translatable("ac.deity." + deity.getUnlocalizedName()))
                .withStyle(ChatFormatting.GRAY));
    }
}
