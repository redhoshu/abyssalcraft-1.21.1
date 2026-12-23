package com.shinoow.abyssalcraft.common.entity.dread;

import com.shinoow.abyssalcraft.api.entity.IDreadEntity;
import com.shinoow.abyssalcraft.common.entity.ACPlague;
import com.shinoow.abyssalcraft.common.entity.base.EntityACMonster;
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
 * 恐惧生物基类：免疫火焰与恐惧瘟疫，命中附带 100 tick 恐惧瘟疫，踩踏声统一用丧尸脚步（音量 0.15）。
 * <p>
 * 万圣节彩蛋（原作每只恐惧生物 onInitialSpawn 都调 {@code EntityUtil.hahaPumpkinGoesBrrr}，
 * 并在 10/31 追加攻击力修饰符）集中在 {@link #finalizeSpawn} 里统一处理，
 * 各族的加成值由 {@link #halloweenDamageBoost()} 给出。
 */
abstract class EntityDreadBase extends EntityACMonster implements IDreadEntity {

    protected EntityDreadBase(EntityType<? extends Monster> type, Level level) {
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

    /** 万圣节攻击力加成，0 表示这一族不加（原作里恐惧者、守门人仆从等各自写了修饰符）。 */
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
