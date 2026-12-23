package com.shinoow.abyssalcraft.common.entity.misc;

import com.shinoow.abyssalcraft.common.world.ACExplosion;
import com.shinoow.abyssalcraft.config.ACConfig;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * 已点燃的压缩湮灭弹（ODB 核心），1:1 对应原作 {@code EntityODBcPrimed}：
 * <ul>
 *   <li>引信 40 tick（比 ODB 短得多，是"定点小弹坑"用法）；</li>
 *   <li>爆炸固定强度 16，不是配置里的 {@code odbExplosionSize}；</li>
 *   <li>粒子是原作的 {@code CorBlood}（血红尘埃），这里用同色的 {@link DustParticleOptions}；</li>
 *   <li>不做 9×9 黑曜石 + 萨库托斯收尾（那是 ODB 专属）。</li>
 * </ul>
 */
public class EntityODBcPrimed extends Entity {

    /** 原作 {@code public int fuse;} 初值 40。 */
    public int fuse = 40;

    private UUID placerUuid;

    public EntityODBcPrimed(EntityType<? extends EntityODBcPrimed> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    public static EntityODBcPrimed spawn(Level level, double x, double y, double z, LivingEntity placer) {
        EntityODBcPrimed odbc = new EntityODBcPrimed(
                com.shinoow.abyssalcraft.registry.ACEntities.ODBC_PRIMED.get(), level);
        odbc.setPos(x, y, z);
        float angle = (float) (odbc.random.nextDouble() * Math.PI * 2.0D);
        odbc.setDeltaMovement(-Math.sin(angle) * 0.02F, 0.2D, -Math.cos(angle) * 0.02F);
        odbc.fuse = 40;
        odbc.setOldPosAndRot();
        if (placer != null) {
            odbc.placerUuid = placer.getUUID();
        }
        return odbc;
    }

    public LivingEntity getODBCPlacedBy() {
        if (this.placerUuid == null || !(this.level() instanceof ServerLevel server)) {
            return null;
        }
        Entity e = server.getEntity(this.placerUuid);
        return e instanceof LivingEntity living ? living : null;
    }

    public void setPlacedBy(LivingEntity placer) {
        this.placerUuid = placer == null ? null : placer.getUUID();
    }

    @Override
    public void tick() {
        super.tick();

        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(motion.add(0, -0.04D, 0));
        this.move(MoverType.SELF, this.getDeltaMovement());
        motion = this.getDeltaMovement().scale(0.98D);

        if (this.onGround()) {
            motion = new Vec3(motion.x * 0.7D, motion.y * -0.5D, motion.z * 0.7D);
        }
        this.setDeltaMovement(motion);

        if (this.fuse-- <= 0) {
            this.discard();
            this.explode();
            return;
        }

        if (ACConfig.particleEntity() && this.level() instanceof ServerLevel server) {
            // 原作 AbyssalCraft.proxy.spawnParticle("CorBlood", ...)，速度 ×100 后归一
            server.sendParticles(new DustParticleOptions(new org.joml.Vector3f(0.545F, 0.0F, 0.0F), 1.0F),
                    this.getX() + (this.random.nextDouble() - 0.5D) * this.getBbWidth(),
                    this.getY() + this.random.nextDouble() * this.getBbHeight() - 0.25D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * this.getBbWidth(),
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private void explode() {
        if (!(this.level() instanceof ServerLevel server) || ACConfig.noOdbExplosions()) {
            return;
        }
        ACExplosion explosion = new ACExplosion(server, this, this.getX(), this.getY(), this.getZ(),
                16.0F, false, true);
        explosion.doExplosionA();
        explosion.doExplosionB(true);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        // 无需同步数据
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.fuse = tag.getShort("Fuse");
        if (tag.contains("PlacedBy")) {
            this.placerUuid = tag.getUUID("PlacedBy");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putShort("Fuse", (short) this.fuse);
        if (this.placerUuid != null) {
            tag.putUUID("PlacedBy", this.placerUuid);
        }
    }


}
