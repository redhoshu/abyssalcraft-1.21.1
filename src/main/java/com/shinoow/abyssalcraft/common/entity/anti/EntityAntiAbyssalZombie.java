package com.shinoow.abyssalcraft.common.entity.anti;

import com.shinoow.abyssalcraft.api.entity.IAntiEntity;
import com.shinoow.abyssalcraft.common.entity.EntityAbyssalZombie;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.level.Level;

/**
 * 反深渊僵尸（原作 {@code EntityAntiAbyssalZombie}）：深渊僵尸的反物质镜像。
 * <p>
 * 40 血 / 6 攻 / 移速 0.23 / 跟随 42，撞上非反物质深渊僵尸即湮灭。
 */
public class EntityAntiAbyssalZombie extends EntityAbyssalZombie implements IAntiEntity {

    public EntityAntiAbyssalZombie(EntityType<? extends EntityAbyssalZombie> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityAbyssalZombie.createAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 80.0D : 50.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 12D : 6.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // 原作 targetTasks：2 → 反僵尸（反物质世界的普通僵尸），3 → 深渊僵尸
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, EntityAntiZombie.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, EntityAbyssalZombie.class, true,
                target -> !(target instanceof IAntiEntity)));
    }

    /** 反物质版本不做「击杀转化」，避免把尸体变成正物质深渊僵尸。 */
    @Override
    public boolean killedEntity(net.minecraft.server.level.ServerLevel level,
                                net.minecraft.world.entity.LivingEntity entity) {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {        if (AntiAnnihilation.tryAnnihilate(this, entity,
                entity instanceof EntityAbyssalZombie && !(entity instanceof IAntiEntity))) {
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
        return result;
    }
}
