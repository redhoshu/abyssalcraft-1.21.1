package com.shinoow.abyssalcraft.common.entity.boss;

import com.shinoow.abyssalcraft.api.entity.IDreadEntity;
import com.shinoow.abyssalcraft.common.entity.base.EntityACMonster;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 查加罗斯之拳（原作 {@code chagaroth_fist}）：40 血、7.5 攻、移速 0.23，
 * 本体不可移动时替它出手的召唤物。
 */
public class EntityChagarothFist extends EntityACMonster implements IDreadEntity {

    public EntityChagarothFist(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.standardGoals(1.0D);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 80D : 40.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 15D : 7.5D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D);
    }
}
