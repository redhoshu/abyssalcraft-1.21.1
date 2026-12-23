package com.shinoow.abyssalcraft.common.entity.boss;

import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * 原作 {@code AbyssalCraftEventHooks#livingDrops}（1.12.2 第 533–539 行）：
 * 龙、查加罗斯、扎哈尔、萨克索斯，任意一只被击杀都额外掉一张高级卷轴。
 * <p>
 * 高级卷轴（GREATER）本身没有仪式可做，是「反物质 / 湮灭卷轴」的唯一原料，
 * 因此这条掉落是整条高级卷轴线不被卡死的关键。
 */
public final class ACBossDrops {

    private ACBossDrops() {}

    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof EntityDragonBoss || entity instanceof EntityChagaroth
                || entity instanceof EntityJzahar || entity instanceof EntitySacthoth) {
            event.getDrops().add(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(),
                    new ItemStack(ACItems.GREATER_SCROLL.get())));
        }
    }
}
