package com.shinoow.abyssalcraft.common.entity.anti;

import com.shinoow.abyssalcraft.api.entity.IAntiEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 反玩家（原作 {@code EntityAntiPlayer}）：玩家形态的反物质怪物。
 * <p>
 * 30 血 / 4 攻 / 移速 0.35；优先猎杀玩家，其次蝙蝠与女巫，再者除同类之外的一切生物。
 * 模型用原版玩家模型（宽版），贴图 {@code anti/steve.png}。
 */
public class EntityAntiPlayer extends Monster implements IAntiEntity {

    public EntityAntiPlayer(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        com.shinoow.abyssalcraft.common.entity.ACHardcoreStats.apply(this);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 60D : 30D)
                // 原作非硬核分支只改血量，攻击落回 EntityMob 默认 2 点；硬核的 4 点由 ACHardcoreStats 补
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.7D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.35D, true));
        this.goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 0.35D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.35D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
                target -> target instanceof Bat || target instanceof Witch));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 100, true, false,
                target -> !(target instanceof EntityAntiPlayer)));
    }

    @Override
    protected void doPush(Entity entity) {
        if (AntiAnnihilation.tryAnnihilate(this, entity, entity instanceof Player)) {
            return;
        }
        super.doPush(entity);
    }


    /** 原作 onInitialSpawn：硬核模式必拾取，否则看 antiPlayersPickupLoot（默认开）。 */
    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(
            net.minecraft.world.level.ServerLevelAccessor level,
            net.minecraft.world.DifficultyInstance difficulty,
            net.minecraft.world.entity.MobSpawnType spawnType,
            @javax.annotation.Nullable net.minecraft.world.entity.SpawnGroupData data) {
        net.minecraft.world.entity.SpawnGroupData result = super.finalizeSpawn(level, difficulty, spawnType, data);
        this.setCanPickUpLoot(com.shinoow.abyssalcraft.config.ACConfig.hardcore()
                || com.shinoow.abyssalcraft.config.ACConfig.antiPlayersPickupLoot());
        return result;
    }

    // ---------------------------------------------------------------- 音效

    /** 原作 {@code getHurtSound}：反玩家挨打是它自己的那种闷响（模组自定义音效）。 */
    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return com.shinoow.abyssalcraft.registry.ACSounds.ANTIPLAYER_HURT.get();
    }

    /** 原作 {@code playStepSound}：僵尸脚步，音量 0.15。 */
    @Override
    protected void playStepSound(net.minecraft.core.BlockPos pos,
                                 net.minecraft.world.level.block.state.BlockState state) {
        this.playSound(net.minecraft.sounds.SoundEvents.ZOMBIE_STEP, 0.15F, 1.0F);
    }
}
