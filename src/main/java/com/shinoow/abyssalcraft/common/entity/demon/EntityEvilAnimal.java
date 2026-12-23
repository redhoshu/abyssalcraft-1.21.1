package com.shinoow.abyssalcraft.common.entity.demon;

import com.shinoow.abyssalcraft.config.ACConfig;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.IShearable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 邪恶动物基类（原作 {@code EntityEvilAnimal}）：普通外观（用原版贴图）的仇恨版本动物。
 * <p>
 * 原作的行为里有一条关键规则：被打死时（除非凶手是修格斯）如果
 * {@code demonAnimalsSpawnOnDeath} 开着，就当场把尸体换成对应的恶魔动物。
 */
public abstract class EntityEvilAnimal extends Monster implements IShearable {

    protected EntityEvilAnimal(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        com.shinoow.abyssalcraft.common.entity.ACHardcoreStats.apply(this);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createEvilAttributes() {
        return Monster.createMonsterAttributes()
                // 原作只写血量，攻击落回 EntityMob 默认 2 点、移速落回 0.7、跟随 16（硬核 4 点由 ACHardcoreStats 补）
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.7D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    /** 对应的恶魔动物（原作每个子类各写一个 {@code getDemonAnimal()}）。 */
    protected abstract EntityType<? extends EntityDemonAnimal> getDemonType();

    /** 原作 {@code getHurtSound}：邪恶动物挨打时全是恶魂的惨叫。 */
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GHAST_HURT;
    }

    /** 原作 {@code isShearable}：无条件返回 true——邪恶动物剪完还能接着剪。 */
    @Override
    public boolean isShearable(Player player, ItemStack stack, Level level, BlockPos pos) {
        return this.isAlive();
    }

    /** 原作 {@code onSheared}：给子类指定的战利品，播一声剪羊毛 + 一声低吼。 */
    @Override
    public List<ItemStack> onSheared(Player player, ItemStack stack, Level level, BlockPos pos) {
        List<ItemStack> drops = new ArrayList<>();
        drops.add(this.getShearingDrop());
        this.playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.0F);
        this.playSound(SoundEvents.GHAST_HURT, 1.0F, 0.2F);
        return drops;
    }

    /** 原作 {@code getShearingDrop()}：每种邪恶动物剪下来的东西不同。 */
    public abstract ItemStack getShearingDrop();

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.35D, true));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.35D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /**
     * 原作 {@code onDeath}：死亡后把这只邪恶动物换成恶魔动物（凶手是修格斯时不换）。
     */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level().isClientSide || this.isRemoved()) {
            return;
        }
        if (!ACConfig.demonAnimalsSpawnOnDeath()) {
            return;
        }
        if (source.getEntity() instanceof com.shinoow.abyssalcraft.common.entity.shoggoth.EntityShoggoth) {
            return;
        }
        spawnDemonAnimal(this.level(), this.getDemonType(), this);
        this.discard();
    }

    /** 在邪恶动物倒下的位置生成恶魔动物（原作 {@code copyLocationAndAnglesFrom} + {@code onInitialSpawn}）。 */
    static void spawnDemonAnimal(Level level, @Nullable EntityType<? extends EntityDemonAnimal> type,
                                 EntityEvilAnimal from) {
        if (type == null || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        EntityDemonAnimal demon = type.create(serverLevel);
        if (demon == null) {
            return;
        }
        demon.moveTo(from.getX(), from.getY(), from.getZ(), from.getYRot(), from.getXRot());
        demon.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(from.blockPosition()),
                MobSpawnType.MOB_SUMMONED, null);
        serverLevel.addFreshEntity(demon);
    }

    /**
     * 原作 {@code getCanSpawnHere}：仅在满月之夜生成（1.12 月相因子 0 ↔ 1.21 moonPhase == 4），
     * 由 {@code evilAnimalNewMoonSpawning} 开关控制，默认开启。
     */
    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level,
                                   net.minecraft.world.entity.MobSpawnType spawnType) {
        if (level instanceof net.minecraft.world.level.Level world) {
            boolean newMoonNight = !world.isDay() && world.getMoonPhase() == 4;
            if (!newMoonNight) {
                return false;
            }
        }
        return super.checkSpawnRules(level, spawnType);
    }
}
