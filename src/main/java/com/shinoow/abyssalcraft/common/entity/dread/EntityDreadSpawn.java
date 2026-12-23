package com.shinoow.abyssalcraft.common.entity.dread;

import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

/**
 * 恐惧孽生（原作 {@code dread_spawn}）：0.6×0.6、40 血、6 攻、移速 0.3。
 * <p>
 * 会爬墙（{@link EntityDreadClimber}）、可水下呼吸、刷怪时 32 格内同类不得超过 4 只；
 * 5 只相邻（半径 2）且 32 格内大恐惧孽生少于 10 只时融合成一只大恐惧孽生。
 */
public class EntityDreadSpawn extends EntityDreadClimber {

    public EntityDreadSpawn(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.standardGoals(0.35D);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 40D : 20D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 12D : 6D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType type) {
        if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION) {
            return super.checkSpawnRules(level, type);
        }
        int same = level.getEntitiesOfClass(EntityDreadSpawn.class, this.getBoundingBox().inflate(32.0D)).size();
        return same < 4 && super.checkSpawnRules(level, type);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide && this.tickCount % 20 == 0) {
            var nearby = this.level().getEntitiesOfClass(EntityDreadSpawn.class, this.getBoundingBox().inflate(2.0D));
            var greaters = this.level().getEntitiesOfClass(EntityGreaterDreadSpawn.class, this.getBoundingBox().inflate(32.0D));
            if (nearby.size() >= 5 && greaters.size() < 10) {
                for (int i = 0; i < 5; i++) {
                    nearby.get(i).discard();
                }
                EntityGreaterDreadSpawn merged = ACEntities.GREATER_DREAD_SPAWN.get().create(this.level());
                if (merged != null) {
                    merged.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                    this.level().addFreshEntity(merged);
                }
                this.discard();
            }
        }
    }

    @Override
    protected void onHitEffect(net.minecraft.world.entity.LivingEntity target) {
        super.onHitEffect(target);
        // 原作 EntityDreadSpawn#attackEntityAsMob 尾巴：硬核模式命中玩家再补 1.5 × damageAmpl 穿甲绝对伤害
        if (com.shinoow.abyssalcraft.config.ACConfig.hardcore()
                && target instanceof net.minecraft.world.entity.player.Player) {
            target.invulnerableTime = 0;
            target.hurt(com.shinoow.abyssalcraft.common.damage.ACDamageTypes.hardcoreMobAttack(
                    this.level(), this), (float) (1.5D * Math.max(
                    com.shinoow.abyssalcraft.config.ACConfig.damageAmplifier(), 1.0D)));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ACSounds.DREADSPAWN_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return ACSounds.DREADSPAWN_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ACSounds.DREADSPAWN_DEATH.get();
    }
}
