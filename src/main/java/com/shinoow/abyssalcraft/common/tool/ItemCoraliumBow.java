package com.shinoow.abyssalcraft.common.tool;

import com.shinoow.abyssalcraft.common.entity.projectile.EntityCoraliumArrow;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

/**
 * 珊瑚长弓（原作 {@code common/items/ItemCoraliumBow}）。
 * <p>
 * 与原版弓的差别只在弹药：射出去的是 {@link EntityCoraliumArrow}（命中挂珊瑚瘟疫），
 * 蓄力曲线、附魔（无限）与耐久消耗沿用原版弓。
 */
public class ItemCoraliumBow extends BowItem {

    public ItemCoraliumBow(Properties properties) {
        super(properties);
    }

    /** 原作 {@code ItemCoraliumBow#addInformation}：两行，说明箭矢会附加珊瑚瘟疫。 */
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines,
            TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.corbow.1").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.corbow.2").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) {
            return;
        }
        boolean creative = player.getAbilities().instabuild;
        ItemStack ammo = player.getProjectile(stack);
        boolean infinite = creative
                || stack.getEnchantmentLevel(level.registryAccess().holderOrThrow(Enchantments.INFINITY)) > 0;

        int charge = this.getUseDuration(stack, entity) - timeLeft;
        if (charge < 0) {
            return;
        }
        if (ammo.isEmpty() && !infinite) {
            return;
        }

        float power = getPowerForTime(charge);
        if (power < 0.1F) {
            return;
        }

        if (!level.isClientSide) {
            EntityCoraliumArrow arrow = new EntityCoraliumArrow(level, player);
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, power * 3.0F, 1.0F);
            level.addFreshEntity(arrow);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT,
                    SoundSource.PLAYERS, 1.0F, 1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
        }

        if (!creative && !infinite) {
            if (!ammo.isEmpty() && ammo.is(Items.ARROW)) {
                ammo.shrink(1);
            }
        }
    }
}
