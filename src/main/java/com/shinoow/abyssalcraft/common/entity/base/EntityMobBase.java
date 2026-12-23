package com.shinoow.abyssalcraft.common.entity.base;

import com.shinoow.abyssalcraft.api.entity.IEliteEntity;
import com.shinoow.abyssalcraft.common.damage.ACDamageTypes;
import com.shinoow.abyssalcraft.config.ACConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 生物基类（原作 {@code EntityMobBase}）。
 * <p>
 * 原作在硬核模式下对玩家额外打一段「无视护甲、无视抗性」的绝对伤害：
 * 基数普通 1.5 / 精英 3.0 / Boss 4.5，再乘配置的 {@code damageAmpl}。
 * 1.21.1 用自定义伤害类型 {@code abyssalcraft:hardcore_mob_attack}
 * （已加入 {@code minecraft:bypasses_armor} 与 {@code minecraft:bypasses_resistance} 标签）还原这两条标记，
 * 死亡消息仍沿用原版 {@code mob_attack}，与原作显示一致。
 */
public class EntityMobBase extends Monster {

    protected EntityMobBase(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        com.shinoow.abyssalcraft.common.entity.ACHardcoreStats.apply(this);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (ACConfig.hardcore() && target instanceof Player) {
            target.hurt(hardcoreDamageSource(), this.amplifiedDamage());
        }
        return super.doHurtTarget(target);
    }

    private DamageSource hardcoreDamageSource() {
        var holder = this.level().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE)
                .getOrThrow(ACDamageTypes.HARDCORE_MOB_ATTACK);
        return new DamageSource(holder, this, this);
    }

    /** 原作 {@code getAmplifiedDamage()}：普通 1.5 / 精英 3.0 / Boss 4.5，再乘配置倍数。 */
    private float amplifiedDamage() {
        float base = 1.5F;
        if (this instanceof IEliteEntity) {
            base = 3.0F;
        }
        // 1.21 没有 isNonBoss()，沿用本仓既有判据：血量上限 ≥150 视为 Boss 级。
        if (this.getMaxHealth() >= 150.0F) {
            base = 4.5F;
        }
        return (float) (base * Math.max(ACConfig.damageAmplifier(), 1.0D));
    }
}
