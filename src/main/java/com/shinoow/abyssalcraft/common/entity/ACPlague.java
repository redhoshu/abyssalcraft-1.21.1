package com.shinoow.abyssalcraft.common.entity;

import com.shinoow.abyssalcraft.api.entity.ICoraliumEntity;
import com.shinoow.abyssalcraft.api.entity.IDreadEntity;
import com.shinoow.abyssalcraft.api.entity.IOmotholEntity;
import com.shinoow.abyssalcraft.api.entity.IShoggothEntity;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEffects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * 瘟疫施加工具，对齐原作 {@code EntityUtil.isEntityDread / isEntityCoralium} 的免疫判定：
 * <ol>
 *   <li>生物接口（{@link IDreadEntity} / {@link ICoraliumEntity}）；</li>
 *   <li>Eldritch 一类（{@link IOmotholEntity} 或 {@link IShoggothEntity}，原作 {@code isEntityEldritch}）；</li>
 *   <li>配置里的免疫表 / 携带表（原作四条 {@code ...PlagueImmunityList} / {@code ...PlagueCarrierList}，命中即为免疫）。</li>
 * </ol>
 */
public final class ACPlague {

    private ACPlague() {}

    /** 恐惧瘟疫，100 tick（原作所有恐惧生物命中都挂 100 tick）。 */
    public static void dread(LivingEntity target, int duration) {
        if (target instanceof IDreadEntity || isEldritch(target)
                || listed(target, ACConfig.DREAD_PLAGUE_IMMUNITY_LIST)
                || listed(target, ACConfig.DREAD_PLAGUE_CARRIER_LIST)) {
            return;
        }
        target.addEffect(new MobEffectInstance(ACEffects.DREAD_PLAGUE, duration));
    }

    /** 珊瑚瘟疫：珊瑚生物自身免疫。 */
    public static void coralium(LivingEntity target, int duration) {
        if (target instanceof ICoraliumEntity || isEldritch(target)
                || listed(target, ACConfig.CORALIUM_PLAGUE_IMMUNITY_LIST)
                || listed(target, ACConfig.CORALIUM_PLAGUE_CARRIER_LIST)) {
            return;
        }
        target.addEffect(new MobEffectInstance(ACEffects.CORALIUM_PLAGUE, duration));
    }

    /** 原作 {@code EntityUtil.isEntityEldritch}：{@code IOmotholEntity || IShoggothEntity}。 */
    private static boolean isEldritch(LivingEntity target) {
        return target instanceof IOmotholEntity || target instanceof IShoggothEntity;
    }

    /** 目标实体 id 是否在配置的免疫 / 携带表里（原作把携带者也视作免疫）。 */
    private static boolean listed(LivingEntity target,
                                  net.neoforged.neoforge.common.ModConfigSpec.ConfigValue<java.util.List<? extends String>> value) {
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).toString();
        return ACConfig.strings(value).contains(id);
    }
}
