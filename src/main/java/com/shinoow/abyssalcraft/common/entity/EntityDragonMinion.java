package com.shinoow.abyssalcraft.common.entity;

import com.shinoow.abyssalcraft.api.entity.ICoraliumEntity;

import com.shinoow.abyssalcraft.common.damage.ACDamageTypes;
import com.shinoow.abyssalcraft.common.entity.base.EntityACMonster;
import com.shinoow.abyssalcraft.config.ACConfig;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 小龙（原作 {@code dragon_minion}）：8×3、30 血（硬核 60），飞行，末地龙的迷你版。
 * <p>
 * 移植差异（平台限制，非设计改动）：原作小龙继承多部件实体，{@code attackEntityFrom} 恒返回 {@code false}，
 * 只能通过 {@code attackEntityFromPart} 打头/身子受伤；1.21.1 没有多部件实体框架，
 * 因此这里改为「单体碰撞箱可受击」，否则小龙在本移植里永远不会死。
 * 原作「打身体伤害减半再 +1」的规则随多部件一起不可用。
 */
public class EntityDragonMinion extends EntityACMonster implements ICoraliumEntity, com.shinoow.abyssalcraft.api.entity.IEliteEntity {

    /** 翅膀扇动相位（原作 prevAnimTime / animTime）。 */
    public float animTime;
    public float prevAnimTime;

    public EntityDragonMinion(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, false);
        this.navigation = new FlyingPathNavigation(this, level);
        // 原作 EntityDragonMinion 没有 initEntityAI：它只会绕龙飞、撞到就挂珊瑚瘟疫，不会主动追打
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.4D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.prevAnimTime = this.animTime;
        this.animTime += this.getDeltaMovement().horizontalDistanceSqr() > 0.01D ? 0.12F : 0.06F;
        if (!this.level().isClientSide) {
            this.collideWithEntities();
        }
    }

    /**
     * 原作 {@code collideWithEntities}：<b>只有硬核模式</b>才把身体撞到的生物朝外推开；
     * 同时对标原作 {@code attackEntitiesInList}：给非珊瑚免疫生物挂 200 tick 珊瑚瘟疫，
     * 硬核模式下对玩家额外 1 点穿甲绝对伤害。
     */
    private void collideWithEntities() {
        var body = this.getBoundingBox();
        for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, body,
                e -> e != this && e.isAlive())) {
            if (ACConfig.hardcore()) {
                double d2 = entity.getX() - this.getX();
                double d3 = entity.getZ() - this.getZ();
                double d4 = Math.max(d2 * d2 + d3 * d3, 0.01D);
                entity.push(d2 / d4 * 4.0D, 0.2D, d3 / d4 * 4.0D);
                entity.hurtMarked = true;
            }
            if (!(entity instanceof ICoraliumEntity)) {
                com.shinoow.abyssalcraft.common.entity.ACPlague.coralium(entity, 200);
            }
            if (ACConfig.hardcore() && entity instanceof Player) {
                // 原作未清无敌帧，受默认 20 tick 无敌帧保护
                entity.hurt(ACDamageTypes.hardcoreMobAttack(this.level(), this), 1.0F);
            }
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes()
                .add(Attributes.MAX_HEALTH, ACConfig.hardcore() ? 60.0D : 30.0D)
                // 原作只写血量：攻击落回 EntityMob 默认 2 点、移速 0.7、跟随 16
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.7D)
                // FlyingMoveControl 每 tick 都会读 FLYING_SPEED，缺了会直接抛 IllegalArgumentException
                .add(Attributes.FLYING_SPEED, 0.6D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, net.minecraft.world.damagesource.DamageSource source) {
        return false;
    }

    /** 原作 {@code canBeCollidedWith() == false}。 */
    @Override
    public boolean isPushable() {
        return false;
    }

    // ---------------------------------------------------------------- 音效（原作：末影龙的两个音）

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return net.minecraft.sounds.SoundEvents.ENDER_DRAGON_AMBIENT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return net.minecraft.sounds.SoundEvents.ENDER_DRAGON_HURT;
    }

    /**
     * 原作 {@code EntityDragonMinion#getLootTable} 返回 {@code ACLoot.ENTITY_SPECTRAL_DRAGON}
     * —— 龙崽用的是「幽灵龙」那张表，不是 {@code dragon_minion}。
     */
    @Override
    protected net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> getDefaultLootTable() {
        return net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.LOOT_TABLE,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                        com.shinoow.abyssalcraft.AbyssalCraft.MOD_ID, "entities/spectral_dragon"));
    }
}
