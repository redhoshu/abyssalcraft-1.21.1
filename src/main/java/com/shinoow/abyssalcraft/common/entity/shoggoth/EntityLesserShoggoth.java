package com.shinoow.abyssalcraft.common.entity.shoggoth;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 小修格斯（原作 {@code lesser_shoggoth}）：0.9×1.3、25 血、6 攻。体型小，不铺 2×2 黏液、不吐酸弹。
 */
public class EntityLesserShoggoth extends EntityShoggoth {

    public EntityLesserShoggoth(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityShoggoth.createAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 50D : 25.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 12D : 6.0D);
    }

    @Override
    public boolean isBig() {
        return false;
    }

    @Override
    protected float bodyWidth() {
        return 0.9F;
    }

    @Override
    protected float bodyHeight() {
        return 1.1F;
    }

    @Override
    protected float headWidth() {
        return 0.8F;
    }

    @Override
    protected float headHeight() {
        return 0.6F;
    }

    @Override
    protected float bodyOffset() {
        return 0.35F;
    }

    @Override
    protected float headOffset() {
        return 0.25F;
    }

    @Override
    protected float headYOffset() {
        return 0.75F;
    }

    @Override
    protected int getArmorAcidDamage() {
        return 4;
    }
}
