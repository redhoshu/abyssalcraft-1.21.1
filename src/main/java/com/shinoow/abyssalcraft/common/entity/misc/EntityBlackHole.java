package com.shinoow.abyssalcraft.common.entity.misc;

import com.shinoow.abyssalcraft.api.entity.IOmotholEntity;
import com.shinoow.abyssalcraft.api.entity.IShoggothEntity;
import com.shinoow.abyssalcraft.common.entity.boss.EntityJzahar;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.common.block.RitualAltarBlock;
import com.shinoow.abyssalcraft.common.block.RitualPedestalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 黑洞（原作 {@code EntityBlackHole}）：扎哈尔的「往别的维度丢人」技能，也是它的死亡退场特效。
 * <p>
 * 逐条对齐原作 {@code onUpdate}：
 * <ul>
 *   <li>寿命 {@code 300} tick；</li>
 *   <li>{@code 48} 格内、非「异界」（{@link IOmotholEntity}/{@link IShoggothEntity}）的活体被随机扰动向心吸；</li>
 *   <li>硬核模式且 ≤6 格：额外 {@code OUT_OF_WORLD 4F}；</li>
 *   <li>≤3 格且由扎哈尔放出：80 tick 抗性提升 255 后随机丢进某个深渊维度；</li>
 *   <li>硬核模式且 ≤3 格：先扣 20 点血，再打 {@code CRAMMING 50F}（穿甲 + 无视抗性 + 创造模式也吃）；</li>
 *   <li>非生物实体同样被吸，≤2 格直接销毁；</li>
 *   <li>每 tick 扫 {@code 13³} 范围，1/10 概率把非空气方块变成掉落方块（液体直接清除），
 *       但跳过祭坛/基座与抗爆 ≥600000 的方块。</li>
 * </ul>
 */
public class EntityBlackHole extends Entity {

    private static final double SIZE = 48.0D;
    private static final double LAUNCH = 7.0D;

    /** 原作 {@code public EntityJzahar shootingEntity;} */
    private EntityJzahar shooter;
    /** 原作 {@code double speed = 0.05D;}，每 tick 加 0.0005。 */
    private double speed = 0.05D;

    public EntityBlackHole(EntityType<? extends EntityBlackHole> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void setShooter(EntityJzahar shooter) {
        this.shooter = shooter;
    }

    /** 仅供 {@code HardcoreProbe} 自检：是否已绑定扎哈尔。 */
    public boolean hasShooter() {
        return this.shooter != null;
    }

    private static boolean isEldritch(Entity e) {
        return e instanceof IOmotholEntity || e instanceof IShoggothEntity;
    }

    @Override
    public void tick() {
        super.tick();
        final boolean hardcore = ACConfig.hardcore();

        if (this.tickCount > 300) {
            this.discard();
        }

        for (Entity entity : this.level().getEntities(this, this.getBoundingBox().inflate(SIZE))) {
            if (entity instanceof LivingEntity living && isEldritch(living)) {
                continue;
            }
            if (!entity.isAlive()) {
                continue;
            }
            if (entity instanceof LivingEntity living) {
                if (living.getY() < this.getY()) {
                    living.push(0.0D, 0.025D, 0.0D);
                }
                double d2 = this.getX() + (this.random.nextDouble() * 8.0D - 4.0D) - living.getX();
                double d3 = this.getY() + (this.random.nextDouble() * 8.0D - 4.0D) - living.getY();
                double d4 = this.getZ() + (this.random.nextDouble() * 8.0D - 4.0D) - living.getZ();
                double d5 = Math.max(d2 * d2 + d3 * d3 + d4 * d4, 1.0E-4D);
                living.push(d2 / d5 * LAUNCH * this.speed, d3 / d5 * LAUNCH * this.speed,
                        d4 / d5 * LAUNCH * this.speed);
                // 硬核：6 格内额外打 4 点「掉出世界」伤害
                if (hardcore && living.distanceToSqr(this) <= 36.0D && this.shooter != null) {
                    living.hurt(this.damageSources().fellOutOfWorld(), 4.0F);
                }
                // 3 格内：随机维度传送 + （硬核）扣血殴打
                if (living.distanceToSqr(this) <= 9.0D && this.shooter != null && !this.level().isClientSide) {
                    this.banish(living);
                    if (hardcore) {
                        living.setHealth(living.getHealth() - 20.0F);
                        living.invulnerableTime = 0;
                        living.hurt(com.shinoow.abyssalcraft.common.damage.ACDamageTypes.hardcoreCramming(this.level()),
                                50.0F);
                        if (!living.isAlive()) {
                            this.level().broadcastEntityEvent(living, (byte) 20);
                            living.discard();
                        }
                    }
                }
            } else if (!(entity instanceof EntityBlackHole) && !(entity instanceof EntityImplosion)) {
                // 非生物实体：一样的吸力，2 格内直接销毁
                double d2 = this.getX() + (this.random.nextDouble() * 4.0D - 2.0D) - entity.getX();
                double d3 = this.getY() + (this.random.nextDouble() * 4.0D - 2.0D) - entity.getY();
                double d4 = this.getZ() + (this.random.nextDouble() * 4.0D - 2.0D) - entity.getZ();
                double d5 = Math.max(d2 * d2 + d3 * d3 + d4 * d4, 1.0E-4D);
                entity.push(d2 / d5 * LAUNCH, d3 / d5 * LAUNCH, d4 / d5 * LAUNCH);
                if (entity.distanceToSqr(this) <= 4.0D) {
                    entity.discard();
                }
            }
        }

        this.speed += 0.0005D;

        if (!this.level().isClientSide) {
            this.stripBlocks();
        }
    }

    /** 原作 3 格内：把生物随机丢进某个深渊维度，先给 80 tick 抗性 255 防止落地即死。 */
    private void banish(LivingEntity living) {
        ServerLevel current = (ServerLevel) this.level();
        ResourceKey<Level> key = this.randomDimension();
        ServerLevel target = current.getServer() == null ? null : current.getServer().getLevel(key);
        if (target == null) {
            return;
        }
        int x = this.random.nextInt(100);
        int z = this.random.nextInt(100);
        living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 255));
        if (living instanceof ServerPlayer player) {
            player.teleportTo(target, x + 0.5D, 80.0D, z + 0.5D, player.getYRot(), player.getXRot());
        } else {
            net.minecraft.world.entity.Entity moved = living.changeDimension(
                    new net.minecraft.world.level.portal.DimensionTransition(target,
                            new net.minecraft.world.phys.Vec3(x + 0.5D, 80.0D, z + 0.5D),
                            net.minecraft.world.phys.Vec3.ZERO, living.getYRot(), living.getXRot(),
                            net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING));
            if (moved != null) {
                moved.moveTo(x + 0.5D, 80.0D, z + 0.5D, moved.getYRot(), moved.getXRot());
            }
        }
    }

    /** 原作 {@code InitHandler.getRandomDimension}：四个深渊维度里随机一个（不留在当前维度）。 */
    private ResourceKey<Level> randomDimension() {
        ResourceKey<Level>[] all = new ResourceKey[] {
                ACDimensionIds.ABYSSAL_WASTELAND, ACDimensionIds.DREADLANDS,
                ACDimensionIds.OMOTHOL, ACDimensionIds.DARK_REALM };
        ResourceKey<Level> picked = all[this.random.nextInt(all.length)];
        if (picked.equals(this.level().dimension())) {
            picked = all[(this.random.nextInt(all.length - 1) + 1) % all.length];
        }
        return picked;
    }

    /** 原作：13³ 范围内 1/10 概率剥离方块，祭坛/基座与高抗爆方块除外。 */
    private void stripBlocks() {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        BlockPos center = this.blockPosition();
        if (!server.isAreaLoaded(center, 32)) {
            return;
        }
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                for (int dy = -6; dy <= 6; dy++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    BlockState state = server.getBlockState(pos);
                    if (state.isAir() || this.random.nextInt(10) != 0) {
                        continue;
                    }
                    if (state.getBlock() instanceof RitualAltarBlock || state.getBlock() instanceof RitualPedestalBlock) {
                        continue;
                    }
                    if (state.getBlock().getExplosionResistance() >= 600000.0F) {
                        continue;
                    }
                    if (state.liquid()) {
                        server.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                    } else {
                        FallingBlockEntity.fall(server, pos, state);
                    }
                }
            }
        }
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

    /** 原作 {@code attackEntityFrom} 恒返回 false：该实体不可被攻击摧毁。 */
    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false;
    }

    /** 原作 {@code getPushReaction() == IGNORE}。 */
    @Override
    public boolean isPushable() {
        return false;
    }
}
