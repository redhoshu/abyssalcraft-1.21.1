package com.shinoow.abyssalcraft.common.entity.misc;

import com.shinoow.abyssalcraft.api.entity.IOmotholEntity;
import com.shinoow.abyssalcraft.api.entity.IShoggothEntity;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 内爆（原作 {@code EntityImplosion}）：扎哈尔的聚怪 + 终结技。
 * <p>
 * 原作逐 tick 对齐的要点：
 * <ul>
 *   <li>作用半径 {@code 64} 格，持续 {@code 360} tick；</li>
 *   <li>每 tick 把范围内的非「异界」生物朝自身拉拽（力度 {@code -ticksExisted * 0.0005 * scale}）；</li>
 *   <li>距离 ≤2 格：{@code LIGHTNING_BOLT} 伤害 {@code 4F * (hardcore ? 2 : 1)}；</li>
 *   <li>硬核模式且距离 ≤5 格：先清零无敌帧，再打 {@code 100F} 雷击；</li>
 *   <li>结束后播放 {@code 3000} 事件与 {@code jzahar.blast}，把周围实体向外抛（水平 {@code 2.5 * scale}、垂直 {@code 1.5 + rand}）然后消失；</li>
 *   <li>自身无敌（{@code attackEntityFrom} 恒返回 false），不参与推动（{@code IGNORE}）。</li>
 * </ul>
 */
public class EntityImplosion extends Entity {

    /** 原作 {@code float size = 64F;} */
    private static final double SIZE = 64.0D;
    /** 原作 {@code ticksExisted > 360} 结束。 */
    private static final int LIFETIME = 360;

    public EntityImplosion(EntityType<? extends EntityImplosion> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    /** 原作 {@code EntityUtil.isEntityEldritch}：来自奥穆索或修格斯系。 */
    private static boolean isEldritch(Entity e) {
        return e instanceof IOmotholEntity || e instanceof IShoggothEntity;
    }

    @Override
    public void tick() {
        super.tick();
        final boolean hardcore = ACConfig.hardcore();
        final int multiplier = hardcore ? 2 : 1;
        final double px = this.getX();
        final double py = this.getY();
        final double pz = this.getZ();

        var list = this.level().getEntities(this, this.getBoundingBox().inflate(SIZE));

        if (this.tickCount > LIFETIME) {
            this.level().levelEvent(3000, this.blockPosition(), 0);
            this.playSound(ACSounds.JZAHAR_BLAST.get(), 5.0F, 1.0F);
            for (Entity entity : list) {
                double scale = (SIZE - entity.distanceTo(this)) / SIZE;
                Vec3 dir = new Vec3(entity.getX() - px, entity.getY() - py, entity.getZ() - pz).normalize();
                if (entity.isAlive() && !(entity instanceof LivingEntity && isEldritch(entity))) {
                    // 原作这里只对「硬核 + 5 格内」补 100F 雷击，随后统一向外抛
                    if (hardcore && entity.distanceToSqr(this) <= 25.0D) {
                        entity.invulnerableTime = 0;
                        entity.hurt(this.damageSources().lightningBolt(), 100.0F);
                    }
                    entity.push(dir.x * 2.5D * scale, 1.5D + this.random.nextDouble(), dir.z * 2.5D * scale);
                }
            }
            this.discard();
            return;
        }

        if (this.tickCount == 1) {
            this.playSound(ACSounds.JZAHAR_CHARGE.get(), 5.0F, 1.0F);
        }

        for (Entity entity : list) {
            double scale = (SIZE - entity.distanceTo(this)) / SIZE;
            Vec3 dir = new Vec3(entity.getX() - px, entity.getY() - py, entity.getZ() - pz).normalize();
            if (entity.isAlive() && !(entity instanceof LivingEntity && isEldritch(entity))) {
                double pull = -this.tickCount * 0.0005D * scale;
                entity.push(dir.x * pull, dir.y * pull, dir.z * pull);
                if (entity.distanceToSqr(this) <= 4.0D) {
                    entity.hurt(this.damageSources().lightningBolt(), 4.0F * multiplier);
                }
            }
        }
    }

    /** 原作 {@code attackEntityFrom} 恒 false：打不掉。 */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    /** 原作 {@code getPushReaction() == IGNORE}。 */
    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
