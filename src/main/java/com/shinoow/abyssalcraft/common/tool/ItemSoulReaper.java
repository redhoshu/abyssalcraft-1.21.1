package com.shinoow.abyssalcraft.common.tool;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/**
 * 灵魂收割者（原作 {@code common/items/ItemSoulReaper}）。
 * <p>
 * 击杀累加「灵魂」到 1000 上限；手持时按灵魂档位给力量/速度/抗性/火抗/饱和/生命提升，
 * 档位表与原作一致（60 / 125 / 250 / 500 / 1000 五档）。
 */
public class ItemSoulReaper extends SwordItem {

    public static final int MAX_SOULS = 1000;

    public ItemSoulReaper(Tier tier, Properties properties) {
        super(tier, properties);
    }

    public int getSouls(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.getInt("souls");
    }

    public void setSouls(ItemStack stack, int souls) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putInt("souls", Math.max(0, Math.min(MAX_SOULS, souls)));
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (target.isDeadOrDying() && getSouls(stack) < MAX_SOULS) {
            setSouls(stack, getSouls(stack) + 1);
        }
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
        return true;
    }

    /** 原作 {@code onUpdate}：选中且持有时每 tick 续 1 秒效果，断开即自然过期。 */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level.isClientSide || !selected || !(entity instanceof LivingEntity holder)) {
            return;
        }
        int souls = getSouls(stack);
        if (souls >= 60 && souls < 125) {
            add(holder, MobEffects.DAMAGE_BOOST, 0);
        } else if (souls >= 125 && souls < 250) {
            add(holder, MobEffects.DAMAGE_BOOST, 1);
            add(holder, MobEffects.MOVEMENT_SPEED, 0);
        } else if (souls >= 250 && souls < 500) {
            add(holder, MobEffects.DAMAGE_BOOST, 1);
            add(holder, MobEffects.MOVEMENT_SPEED, 0);
            add(holder, MobEffects.DAMAGE_RESISTANCE, 0);
        } else if (souls >= 500 && souls < 1000) {
            add(holder, MobEffects.DAMAGE_BOOST, 2);
            add(holder, MobEffects.MOVEMENT_SPEED, 1);
            add(holder, MobEffects.DAMAGE_RESISTANCE, 0);
            add(holder, MobEffects.FIRE_RESISTANCE, 0);
        } else if (souls >= 1000) {
            add(holder, MobEffects.DAMAGE_BOOST, 2);
            add(holder, MobEffects.MOVEMENT_SPEED, 2);
            add(holder, MobEffects.DAMAGE_RESISTANCE, 0);
            add(holder, MobEffects.FIRE_RESISTANCE, 0);
            add(holder, MobEffects.SATURATION, 0);
            // 原作只在没有生命提升时补一次，避免每 tick 重置持续时间。
            if (!holder.hasEffect(MobEffects.HEALTH_BOOST)) {
                holder.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, 1200, 2, false, false));
            }
        }
    }

    private static void add(LivingEntity holder, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,
                            int amplifier) {
        holder.addEffect(new MobEffectInstance(effect, 20, amplifier, false, false));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.soulreaper")
                .append(Component.literal(": " + getSouls(stack) + "/" + MAX_SOULS))
                .withStyle(ChatFormatting.DARK_PURPLE));
    }
}
