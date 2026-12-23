package com.shinoow.abyssalcraft.common.entity.anti;

import com.shinoow.abyssalcraft.api.entity.IAntiEntity;
import com.shinoow.abyssalcraft.config.ACConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/**
 * 反物质湮灭：反物质生物正面撞上「正物质」对应实体时同归于尽并炸出反物质爆炸。
 * <p>
 * 原作写在每个 {@code EntityAnti*} 的 {@code collideWithEntity} 里，两段爆炸：
 * 先是一个固定 5 的小爆，然后如果开了 {@code nuclearAntimatterExplosions}，
 * 再按 {@code antimatterExplosionSize}（默认 80，范围 40~200）来一发核爆。
 * 1.21 的碰撞入口是 {@code Entity#doPush}。
 */
public final class AntiAnnihilation {

    /** 平时湮灭的爆炸规模（原作 {@code world.createExplosion(..., 5F)}）。 */
    public static final float EXPLOSION_SIZE = 5.0F;

    private AntiAnnihilation() {}

    /**
     * @param self          反物质生物
     * @param other         被撞到的实体
     * @param isCounterpart 是否为「正物质对应实体」
     * @return true 表示发生了湮灭
     */
    public static boolean tryAnnihilate(Entity self, Entity other, boolean isCounterpart) {
        if (!isCounterpart || other instanceof IAntiEntity) {
            return false;
        }
        if (!self.level().isClientSide) {
            double y = self.getY() + self.getBbHeight() / 2.0F;
            self.level().explode(self, self.getX(), y, self.getZ(),
                    EXPLOSION_SIZE, Level.ExplosionInteraction.MOB);
            if (ACConfig.nuclearAntimatterExplosions()) {
                float size = Math.max(40, Math.min(200, ACConfig.antimatterExplosionSize()));
                self.level().explode(self, self.getX(), y, self.getZ(),
                        size, Level.ExplosionInteraction.TNT);
            }
            self.discard();
        }
        return true;
    }
}
