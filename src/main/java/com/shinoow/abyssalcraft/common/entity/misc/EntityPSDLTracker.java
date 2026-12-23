package com.shinoow.abyssalcraft.common.entity.misc;

import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 蕴能石追踪器（原作 {@code EntityPSDLTracker}，逐条复刻末影之眼那套飞行）：
 * <ul>
 *   <li>尺寸 0.25×0.25，无碰撞、无重力；</li>
 *   <li>{@link #moveTowards} 取目标点：水平距离 &gt; 12 格时只取 12 格外、抬高 8 格的方向，否则直指目标；</li>
 *   <li>每 tick 朝目标加速度收敛（{@code f + (f1-f)*0.0025}，靠近 1 格内再乘 0.8），竖直速度按 ±1 收敛；</li>
 *   <li>80 tick 后消散：4/5 概率掉回一枚追踪器，1/5 概率放「物品碎裂」事件（2003）；</li>
 *   <li>飞行尾迹：水里冒气泡、否则冒小烟，受 {@code particleEntity} 控制。</li>
 * </ul>
 */
public class EntityPSDLTracker extends Entity implements net.minecraft.world.entity.projectile.ItemSupplier {

    private static final int DESPAWN_TICKS = 80;

    private double targetX;
    private double targetY;
    private double targetZ;
    private int despawnTimer;
    private boolean shatterOrDrop;

    public EntityPSDLTracker(EntityType<? extends EntityPSDLTracker> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    /** 原作 {@code moveTowards}。 */
    public void moveTowards(BlockPos pos) {
        double dx = pos.getX() - this.getX();
        double dz = pos.getZ() - this.getZ();
        float horizontal = Mth.sqrt((float) (dx * dx + dz * dz));
        if (horizontal > 12.0F) {
            this.targetX = this.getX() + dx / horizontal * 12.0D;
            this.targetZ = this.getZ() + dz / horizontal * 12.0D;
            this.targetY = this.getY() + 8.0D;
        } else {
            this.targetX = pos.getX();
            this.targetY = pos.getY();
            this.targetZ = pos.getZ();
        }
        this.despawnTimer = 0;
        this.shatterOrDrop = this.random.nextInt(5) > 0;
    }

    @Override
    public void tick() {
        // 原作直接在 onUpdate 里手写位移，不走 Entity#move（无碰撞、不受重力）
        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();
        Vec3 motion = this.getDeltaMovement();
        double mx = motion.x;
        double my = motion.y;
        double mz = motion.z;
        this.setPos(this.getX() + mx, this.getY() + my, this.getZ() + mz);

        float horizontal = Mth.sqrt((float) (mx * mx + mz * mz));
        this.setYRot((float) (Mth.atan2(mx, mz) * 180.0D / Math.PI));
        float pitch = (float) (Mth.atan2(my, horizontal) * 180.0D / Math.PI);
        while (pitch - this.xRotO < -180.0F) {
            this.xRotO -= 360.0F;
        }
        while (pitch - this.xRotO >= 180.0F) {
            this.xRotO += 360.0F;
        }
        float yaw = this.getYRot();
        while (yaw - this.yRotO < -180.0F) {
            this.yRotO -= 360.0F;
        }
        while (yaw - this.yRotO >= 180.0F) {
            this.yRotO += 360.0F;
        }
        this.setXRot(this.xRotO + (pitch - this.xRotO) * 0.2F);
        this.setYRot(this.yRotO + (yaw - this.yRotO) * 0.2F);

        if (!this.level().isClientSide) {
            double dx = this.targetX - this.getX();
            double dz = this.targetZ - this.getZ();
            float dist = (float) Math.sqrt(dx * dx + dz * dz);
            float angle = (float) Mth.atan2(dz, dx);
            double speed = horizontal + (dist - horizontal) * 0.0025D;
            if (dist < 1.0F) {
                speed *= 0.8D;
                my *= 0.8D;
            }
            mx = Math.cos(angle) * speed;
            mz = Math.sin(angle) * speed;
            if (this.getY() < this.targetY) {
                my += (1.0D - my) * 0.014999999664723873D;
            } else {
                my += (-1.0D - my) * 0.014999999664723873D;
            }
            this.setDeltaMovement(mx, my, mz);
        }

        float trail = 0.25F;
        if (this.isInWater()) {
            if (ACConfig.particleEntity()) {
                for (int i = 0; i < 4; ++i) {
                    this.level().addParticle(ParticleTypes.BUBBLE,
                            this.getX() - mx * trail, this.getY() - my * trail, this.getZ() - mz * trail,
                            mx, my, mz);
                }
            }
        } else if (ACConfig.particleEntity()) {
            this.level().addParticle(ParticleTypes.SMOKE,
                    this.getX() - mx * trail + this.random.nextDouble() * 0.6D - 0.3D,
                    this.getY() - my * trail - 0.5D,
                    this.getZ() - mz * trail + this.random.nextDouble() * 0.6D - 0.3D,
                    mx, my, mz);
        }

        if (!this.level().isClientSide) {
            ++this.despawnTimer;
            if (this.despawnTimer > DESPAWN_TICKS) {
                this.discard();
                if (this.shatterOrDrop) {
                    this.level().addFreshEntity(new ItemEntity(this.level(),
                            this.getX(), this.getY(), this.getZ(),
                            new ItemStack(ACItems.POWERSTONE_TRACKER.get())));
                } else {
                    this.level().levelEvent(2003, this.blockPosition(), 0);
                }
                this.playSound(SoundEvents.ENDER_EYE_DEATH, 1.0F, 1.0F);
            }
        }
    }

    /** 客户端渲染成一个会飞的追踪器物品（原作 {@code RenderSnowball(powerstone_tracker)}）。 */
    @Override
    public ItemStack getItem() {
        return new ItemStack(ACItems.POWERSTONE_TRACKER.get());
    }

    /** 原作 {@code isInRangeToRenderDist}：按包围盒平均边长 ×4 ×64 判定。 */
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double d0 = this.getBoundingBox().getSize() * 4.0D;
        if (Double.isNaN(d0)) {
            d0 = 4.0D;
        }
        d0 *= 64.0D;
        return distance < d0 * d0;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.targetX = tag.getDouble("TargetX");
        this.targetY = tag.getDouble("TargetY");
        this.targetZ = tag.getDouble("TargetZ");
        this.despawnTimer = tag.getInt("DespawnTimer");
        this.shatterOrDrop = tag.getBoolean("ShatterOrDrop");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putDouble("TargetX", this.targetX);
        tag.putDouble("TargetY", this.targetY);
        tag.putDouble("TargetZ", this.targetZ);
        tag.putInt("DespawnTimer", this.despawnTimer);
        tag.putBoolean("ShatterOrDrop", this.shatterOrDrop);
    }
}
