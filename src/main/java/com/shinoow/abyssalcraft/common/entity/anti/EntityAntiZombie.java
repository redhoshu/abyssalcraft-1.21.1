package com.shinoow.abyssalcraft.common.entity.anti;

import com.shinoow.abyssalcraft.api.entity.IAntiEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 反僵尸（原作 {@code EntityAntiZombie}）：原版僵尸的反物质镜像。
 * <p>
 * 0.6 × 1.8、移速 0.23、跟随 30、3 点攻击、会破门；
 * 主动猎杀僵尸/玩家/村民，撞上非反物质僵尸即湮灭。
 * 与原版僵尸的差异（故意分开）：不在日光下自燃、不把村民变成僵尸村民。
 */
public class EntityAntiZombie extends Zombie implements IAntiEntity {

    public EntityAntiZombie(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
        com.shinoow.abyssalcraft.common.entity.ACHardcoreStats.apply(this);
        this.setCanBreakDoors(true);
        // 原作 experienceValue = (int)(experienceValue * 2.5F)：僵尸 5 点经验 → 12
        this.xpReward = 12;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.23000000417232513D)
                .add(Attributes.FOLLOW_RANGE, 30.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 6D : 3.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // 原作 tasks.addTask(5, EntityAIMoveTowardsRestriction(this, 1.0D))
        this.goalSelector.addGoal(5, new net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal(this, 1.0D));
        // 原作 tasks.addTask(6, EntityAIMoveThroughVillage(this, 1.0D, false))
        this.goalSelector.addGoal(6, new net.minecraft.world.entity.ai.goal.MoveThroughVillageGoal(this, 1.0D, false, 4, this::canBreakDoors));
        // 原作只有「僵尸 / 玩家 / 村民」三个目标，vanilla 僵尸多出来的铁傀儡与海龟要清掉
        this.targetSelector.removeAllGoals(goal -> true);
        // 原作 EntityAIHurtByTarget(this, true)：挨打时喊同类一起上
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Zombie.class, true,
                target -> !(target instanceof IAntiEntity)));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Villager.class, false));
    }

    /** 反物质生物不受日光灼烧（原版僵尸会）。 */
    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    /** 不进行僵尸村民转化——原作反僵尸只杀不转。 */
    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity entity) {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
        if (AntiAnnihilation.tryAnnihilate(this, entity, entity instanceof Zombie && !(entity instanceof IAntiEntity))) {
            return;
        }
        super.doPush(entity);
    }


    /** 原作 onInitialSpawn：硬核模式必拾取，否则按难度 55% 概率拾取。 */
    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(
            net.minecraft.world.level.ServerLevelAccessor level,
            net.minecraft.world.DifficultyInstance difficulty,
            net.minecraft.world.entity.MobSpawnType spawnType,
            @javax.annotation.Nullable net.minecraft.world.entity.SpawnGroupData data) {
        net.minecraft.world.entity.SpawnGroupData result = super.finalizeSpawn(level, difficulty, spawnType, data);
        float f = difficulty.getSpecialMultiplier();
        this.setCanPickUpLoot(com.shinoow.abyssalcraft.config.ACConfig.hardcore()
                || this.getRandom().nextFloat() < 0.55F * f);
        // 原作 onInitialSpawn 尾部两条彩蛋：戴南瓜头 + 万圣节攻击 +3。
        com.shinoow.abyssalcraft.common.util.ACHalloween.maybePumpkin(this, this.getRandom());
        com.shinoow.abyssalcraft.common.util.ACHalloween.applyDamageBoost(this, 3.0D);
        return result;
    }

    /**
     * 原作 getExperiencePoints：幼年反僵尸的击杀经验 ×2.5（成年不加成）。
     * <p>1.21 里 {@code getExperienceReward} 是 public final，可覆盖的钩子是 {@code getBaseExperienceReward}。
     */
    @Override
    protected int getBaseExperienceReward() {
        int base = super.getBaseExperienceReward();
        return this.isBaby() ? (int) (base * 2.5F) : base;
    }
}
