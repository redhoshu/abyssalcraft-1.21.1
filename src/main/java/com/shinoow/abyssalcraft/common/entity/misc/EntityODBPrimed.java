package com.shinoow.abyssalcraft.common.entity.misc;

import com.shinoow.abyssalcraft.common.util.DelayedTasks;
import com.shinoow.abyssalcraft.common.world.ACExplosion;
import com.shinoow.abyssalcraft.config.ACConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * 已点燃的湮灭弹，1:1 对应原作 {@code EntityODBPrimed}：
 * <ul>
 *   <li>引信 200 tick，初速上抛 0.2、水平随机 0.02，重力 0.04，落地摩擦 0.7、反弹 0.5（与 TNT 一致）；</li>
 *   <li>每 tick 出 10 个 portal 粒子（{@code particleEntity} 开关控制）；</li>
 *   <li>引信归零 → {@link ACExplosion} 椭球弹坑，尺寸读 {@code odbExplosionSize}；</li>
 *   <li>爆炸分帧结束后 {@link #finishExplosion(int)}：9×9 平面铺黑曜石 + 中心上方召唤萨库托斯。</li>
 * </ul>
 */
public class EntityODBPrimed extends Entity {

    /** 原作 {@code public int fuse;} 初值 200。 */
    public int fuse = 200;

    private UUID placerUuid;

    public EntityODBPrimed(EntityType<? extends EntityODBPrimed> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    /** 原作 {@code EntityODBPrimed(World, x, y, z, placer)}：抛出并给随机水平初速。 */
    public static EntityODBPrimed spawn(Level level, double x, double y, double z, LivingEntity placer) {
        EntityODBPrimed odb = new EntityODBPrimed(
                com.shinoow.abyssalcraft.registry.ACEntities.ODB_PRIMED.get(), level);
        odb.setPos(x, y, z);
        float angle = (float) (odb.random.nextDouble() * Math.PI * 2.0D);
        odb.setDeltaMovement(-Math.sin(angle) * 0.02F, 0.2D, -Math.cos(angle) * 0.02F);
        odb.fuse = 200;
        odb.setOldPosAndRot();
        if (placer != null) {
            odb.placerUuid = placer.getUUID();
        }
        return odb;
    }

    /** 原作 {@code getODBPlacedBy()}。 */
    public LivingEntity getODBPlacedBy() {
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
            server.sendParticles(ParticleTypes.PORTAL,
                    this.getX(), this.getY() + 0.5D, this.getZ(), 10, 0.0D, 0.0D, 0.0D, 1.0D);
        }
    }

    private void explode() {
        if (!(this.level() instanceof ServerLevel server) || ACConfig.noOdbExplosions()) {
            return;
        }
        ACExplosion explosion = new ACExplosion(server, this, this.getX(), this.getY(), this.getZ(),
                ACConfig.odbExplosionSize(), false, true);
        explosion.logHell(true);
        explosion.doExplosionA();
        explosion.doExplosionB(false);
        explosion.logHell(false);
    }

    /**
     * 原作 {@code finishExplosion(int delay, Explosion)}：把中心 9×9 平面铺成黑曜石，然后召唤萨库托斯。
     * 延迟由 {@link ACExplosion#doExplosionB(boolean)} 排入 {@link DelayedTasks}。
     */
    public void finishExplosion(int delay) {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        BlockPos center = BlockPos.containing(this.getX(), this.getY(), this.getZ());
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 9; z++) {
                checkAndReplace(server, center.offset(x, 0, z));
                checkAndReplace(server, center.offset(-x, 0, -z));
                checkAndReplace(server, center.offset(x, 0, -z));
                checkAndReplace(server, center.offset(-x, 0, z));
            }
        }

        com.shinoow.abyssalcraft.common.entity.boss.EntitySacthoth sacthoth =
                new com.shinoow.abyssalcraft.common.entity.boss.EntitySacthoth(
                        com.shinoow.abyssalcraft.registry.ACEntities.SACTHOTH.get(), server);
        sacthoth.moveTo(this.getX(), this.getY() + 1.0D, this.getZ(), this.getYRot(), 0.0F);
        sacthoth.finalizeSpawn(server, server.getCurrentDifficultyAt(sacthoth.blockPosition()),
                net.minecraft.world.entity.MobSpawnType.EVENT, null);
        server.addFreshEntity(sacthoth);
    }

    private void checkAndReplace(ServerLevel server, BlockPos pos) {
        BlockState state = server.getBlockState(pos);
        if (state.getBlock().getExplosionResistance() < 600000.0F) {
            server.setBlock(pos, Blocks.OBSIDIAN.defaultBlockState(), 2);
        }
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
