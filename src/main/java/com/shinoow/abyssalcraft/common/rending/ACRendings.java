package com.shinoow.abyssalcraft.common.rending;

import com.shinoow.abyssalcraft.api.entity.ICoraliumEntity;
import com.shinoow.abyssalcraft.api.entity.IDreadEntity;
import com.shinoow.abyssalcraft.api.entity.IOmotholEntity;
import com.shinoow.abyssalcraft.api.rending.Rending;
import com.shinoow.abyssalcraft.api.rending.RendingRegistry;
import com.shinoow.abyssalcraft.common.entity.boss.EntityChagaroth;
import com.shinoow.abyssalcraft.common.entity.boss.EntityDragonBoss;
import com.shinoow.abyssalcraft.common.entity.boss.EntityJzahar;
import com.shinoow.abyssalcraft.common.entity.boss.EntitySacthoth;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * 撕裂能量登记（原作 {@code AbyssalCrafting#addRendings} 的四条）。
 * <p>
 * 原作把「可吸取目标」写成 {@code EntityUtil} 里的瘟疫载体/阴影判定，这里沿用本仓的
 * 实体标记接口（{@code ICoraliumEntity} / {@code IDreadEntity} / {@code IOmotholEntity}）
 * 加维度过滤，语义一一对应，Boss 一律不可吸取。
 */
public final class ACRendings {

    private ACRendings() {}

    public static void init() {
        RendingRegistry registry = RendingRegistry.instance();

        registry.registerRending(new Rending("Abyssal", 100,
                new ItemStack(ACItems.ABYSSAL_WASTELAND_ESSENCE.get()),
                ACRendings::isNonBossCoralium, "jei.abyssalcraft.rending.essence_aw",
                ACDimensionIds.ABYSSAL_WASTELAND));

        registry.registerRending(new Rending("Dread", 100,
                new ItemStack(ACItems.DREADLANDS_ESSENCE.get()),
                ACRendings::isNonBossDread, "jei.abyssalcraft.rending.essence_dl",
                ACDimensionIds.DREADLANDS));

        registry.registerRending(new Rending("Omothol", 100,
                new ItemStack(ACItems.OMOTHOL_ESSENCE.get()),
                ACRendings::isNonBossOmothol, "jei.abyssalcraft.rending.essence_omt",
                ACDimensionIds.OMOTHOL));

        registry.registerRending(new Rending("Shadow", 200,
                new ItemStack(ACItems.SHADOW_GEM.get()),
                ACRendings::isShadow, "jei.abyssalcraft.rending.shadowgem", null));
    }

    private static boolean isNonBossCoralium(LivingEntity entity) {
        return entity instanceof ICoraliumEntity && isNonBoss(entity);
    }

    private static boolean isNonBossDread(LivingEntity entity) {
        return entity instanceof IDreadEntity && isNonBoss(entity);
    }

    private static boolean isNonBossOmothol(LivingEntity entity) {
        return entity instanceof IOmotholEntity && !isShadow(entity) && isNonBoss(entity);
    }

    private static boolean isShadow(LivingEntity entity) {
        return entity.getType() == ACEntities.SHADOW_CREATURE.get()
                || entity.getType() == ACEntities.SHADOW_MONSTER.get()
                || entity.getType() == ACEntities.SHADOW_BEAST.get();
    }

    private static boolean isNonBoss(LivingEntity entity) {
        return !(entity instanceof EntityChagaroth
                || entity instanceof EntityDragonBoss
                || entity instanceof EntityJzahar
                || entity instanceof EntitySacthoth);
    }
}
