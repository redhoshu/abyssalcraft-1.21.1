package com.shinoow.abyssalcraft.common.armor;

import com.shinoow.abyssalcraft.api.entity.IAntiEntity;
import com.shinoow.abyssalcraft.api.entity.ICoraliumEntity;
import com.shinoow.abyssalcraft.api.entity.IDreadEntity;
import com.shinoow.abyssalcraft.common.damage.ACDamageTypes;
import com.shinoow.abyssalcraft.common.enchantment.ACEnchantmentHooks;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * 护甲的「被打时」效果，1:1 对应原作 {@code AbyssalCraftEventHooks#armorStuff} 与 {@code #damageStuff}
 * 以及 {@code ArmorUtil#hasHelmetWithResistance}。
 * <p>
 * 1.12.2 里这些判定挂在 {@code LivingHurtEvent}（伤害结算前），1.21.1 对应
 * {@code LivingIncomingDamageEvent}，时机一致：
 * <ul>
 *   <li>头盔瘟疫抗性：由 {@link #resistsCoralium} / {@link #resistsDread} 提供，供瘟疫效果跳伤前调用
 *       （原作该判定只在 {@code PotionEffectUtil} 里，不拦普通伤害）</li>
 *   <li>全套惧质武士：受到的恐惧伤害减半</li>
 *   <li>全套魂素：酸液伤害归零</li>
 *   <li>珊瑚板甲胸甲：50% 概率把 1 点伤害弹回攻击者</li>
 *   <li>种族免疫：恐惧生物免恐惧伤害、珊瑚生物免珊瑚伤害、反物质生物免反物质伤害、暗影生物免暗影伤害</li>
 * </ul>
 */
public final class ACArmorHooks {

    private ACArmorHooks() {}

    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide) {
            return;
        }
        DamageSource source = event.getSource();

        // ① 全套惧质武士：恐惧伤害减半
        if (ACDamageTypes.isDread(source)
                && wearsSet(target, ACItems.DREADIUM_SAMURAI_HELMET.get(), ACItems.DREADIUM_SAMURAI_CHESTPLATE.get(),
                ACItems.DREADIUM_SAMURAI_LEGGINGS.get(), ACItems.DREADIUM_SAMURAI_BOOTS.get())) {
            event.setAmount(event.getAmount() * 0.5F);
        }

        // ③ 全套魂素：酸液免疫
        if (ACDamageTypes.isAcid(source)
                && wearsSet(target, ACItems.ETHAXIUM_HELMET.get(), ACItems.ETHAXIUM_CHESTPLATE.get(),
                ACItems.ETHAXIUM_LEGGINGS.get(), ACItems.ETHAXIUM_BOOTS.get())) {
            event.setAmount(0.0F);
            return;
        }

        // ④ 珊瑚板甲胸甲：50% 概率反伤 1 点
        ItemStack chest = target.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.is(ACItems.PLATED_CORALIUM_CHESTPLATE.get())
                && source.getEntity() instanceof LivingEntity attacker && attacker != target
                && target.getRandom().nextBoolean()) {
            DamageSource reflect = target instanceof Player player
                    ? target.damageSources().playerAttack(player)
                    : target.damageSources().mobAttack(target);
            attacker.hurt(reflect, 1.0F);
        }

        // ⑤ 种族免疫（原作 damageStuff）
        if (ACDamageTypes.isDread(source) && target instanceof IDreadEntity) {
            event.setAmount(0.0F);
        } else if (ACDamageTypes.isCoralium(source) && target instanceof ICoraliumEntity) {
            event.setAmount(0.0F);
        } else if (ACDamageTypes.isAntimatter(source) && target instanceof IAntiEntity) {
            event.setAmount(0.0F);
        } else if (ACDamageTypes.isShadow(source)
                && target.getType().is(ACEnchantmentHooks.SHADOW_MOBS)) {
            event.setAmount(0.0F);
        }
    }

    /** 原作 {@code ArmorUtil.hasHelmetWithResistance(entity, coralium)}：这三种头盔免疫珊瑚瘟疫跳伤。 */
    public static boolean resistsCoralium(LivingEntity entity) {
        return helmetIn(entity, ACItems.PLATED_CORALIUM_HELMET.get(), ACItems.DEPTHS_HELMET.get(),
                ACItems.ETHAXIUM_HELMET.get());
    }

    /** 原作 {@code ArmorUtil.hasHelmetWithResistance(entity, dread)}：这两种头盔免疫恐惧瘟疫跳伤。 */
    public static boolean resistsDread(LivingEntity entity) {
        return helmetIn(entity, ACItems.DREADIUM_SAMURAI_HELMET.get(), ACItems.ETHAXIUM_HELMET.get());
    }

    private static boolean helmetIn(LivingEntity entity, Item... helms) {
        ItemStack helmet = entity.getItemBySlot(EquipmentSlot.HEAD);
        for (Item helm : helms) {
            if (helmet.is(helm)) {
                return true;
            }
        }
        return false;
    }

    private static boolean wearsSet(LivingEntity entity, Item helmet, Item chest, Item leggings, Item boots) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).is(helmet)
                && entity.getItemBySlot(EquipmentSlot.CHEST).is(chest)
                && entity.getItemBySlot(EquipmentSlot.LEGS).is(leggings)
                && entity.getItemBySlot(EquipmentSlot.FEET).is(boots);
    }
}
