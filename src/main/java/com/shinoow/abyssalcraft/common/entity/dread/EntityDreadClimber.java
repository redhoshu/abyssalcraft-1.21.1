package com.shinoow.abyssalcraft.common.entity.dread;

import com.shinoow.abyssalcraft.api.entity.IDreadEntity;
import com.shinoow.abyssalcraft.common.entity.ACPlague;
import com.shinoow.abyssalcraft.common.entity.base.EntityClimbingMonster;
import com.shinoow.abyssalcraft.common.util.ACHalloween;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 会爬墙的恐惧生物基类（原作 {@code EntityClimbingMobBase} + 恐惧族共性）。
 * <p>
 * 三项共同行为：免疫火焰、命中附 100 tick 恐惧瘟疫、踩踏声为丧尸脚步 0.15；
 * 万圣节同样走南瓜头 + 攻击力的彩蛋。
 */
abstract class EntityDreadClimber extends EntityClimbingMonster implements IDreadEntity {

    protected EntityDreadClimber(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    @Override
    protected void onHitEffect(LivingEntity target) {
        ACPlague.dread(target, 100);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    /** 恐惧孽生一族可在水下呼吸（1.21 由实体类型标签 can_breathe_under_water 决定）。 */
    protected double halloweenDamageBoost() {
        return 0.0D;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, @Nullable SpawnGroupData data) {
        data = super.finalizeSpawn(level, difficulty, reason, data);
        ACHalloween.maybePumpkin(this, this.getRandom());
        double boost = this.halloweenDamageBoost();
        if (boost > 0.0D) {
            ACHalloween.applyDamageBoost(this, boost);
        }
        return data;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.ZOMBIE_STEP, 0.15F, 1.0F);
    }
}
