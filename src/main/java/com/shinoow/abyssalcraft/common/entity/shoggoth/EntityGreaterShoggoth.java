package com.shinoow.abyssalcraft.common.entity.shoggoth;

import com.shinoow.abyssalcraft.common.entity.projectile.EntityAcidProjectile;
import com.shinoow.abyssalcraft.registry.ACEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 大修格斯（原作 {@code greater_shoggoth}）：1.8×2.6、100 血、10 攻。
 * 体型最大：铺 2×2 黏液、会吐酸弹；食量满时同样增殖一只普通修格斯，
 * 并且有 1/3 概率顺手把新生修格斯架在酸弹上一起甩向目标（原作同款彩蛋）。
 */
public class EntityGreaterShoggoth extends EntityShoggoth {

    public EntityGreaterShoggoth(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityShoggoth.createAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 200D : 100.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 20D : 10.0D);
    }

    @Override
    protected float bodyWidth() {
        return 1.8F;
    }

    @Override
    protected float bodyHeight() {
        return 2.2F;
    }

    @Override
    protected float headWidth() {
        return 1.6F;
    }

    @Override
    protected float headHeight() {
        return 1.2F;
    }

    @Override
    protected float bodyOffset() {
        return 0.7F;
    }

    @Override
    protected float headOffset() {
        return 0.5F;
    }

    @Override
    protected float headYOffset() {
        return 1.5F;
    }

    @Override
    protected int getArmorAcidDamage() {
        return 12;
    }

    @Override
    protected void performFoodAction() {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        EntityShoggoth child = ACEntities.SHOGGOTH.get().create(server);
        if (child != null) {
            child.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
            child.setShoggothType(this.getShoggothType());
            server.addFreshEntity(child);
            this.playSound(SoundEvents.CHICKEN_EGG, 1.0F,
                    (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive() && this.getRandom().nextInt(3) == 0) {
                EntityAcidProjectile acid = new EntityAcidProjectile(this.level(), this);
                double dx = target.getX() - this.getX();
                double dy = target.getY() + target.getEyeHeight() - 1.1D - acid.getY();
                double dz = target.getZ() - this.getZ();
                float arc = Mth.sqrt((float) (dx * dx + dz * dz)) * 0.2F;
                acid.shoot(dx, dy + arc, dz, 0.8F, 8.0F);
                child.startRiding(acid);
                this.playSound(SoundEvents.ARROW_SHOOT, 1.0F,
                        1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
                server.addFreshEntity(acid);
            }
        }
    }
}
