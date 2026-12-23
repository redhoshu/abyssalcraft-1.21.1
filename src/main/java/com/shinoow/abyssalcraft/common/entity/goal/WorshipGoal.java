package com.shinoow.abyssalcraft.common.entity.goal;

import com.shinoow.abyssalcraft.common.block.StatueBlock;
import com.shinoow.abyssalcraft.common.entity.shoggoth.EntityShoggoth;
import com.shinoow.abyssalcraft.registry.ACSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 膜拜雕像，对应原作 {@code EntityAIWorship}（1.12.2 {@code common/entity/ai/EntityAIWorship.java}）。
 *
 * <p>每 tick 有 1% 的概率在自身 ±8 格立方体内搜一次雕像方块；找到就往雕像旁边走一步、播
 * {@code remnant.priest.chant}，然后盯着雕像看 20~40 tick。原作里修格斯系、遗迹祭司、遗迹商人都有这个 goal，
 * 是奥穆索「神像前跪拜」氛围的来源。</p>
 */
public class WorshipGoal extends Goal {

    private final Mob mob;
    private BlockPos statuePos;
    private int idleTime;

    public WorshipGoal(Mob mob) {
        this.mob = mob;
        // 原作 setMutexBits(3)：互斥「移动」和「看向」
        this.setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.mob.getRandom().nextFloat() >= 0.01F) {
            return false;
        }
        Level level = this.mob.level();
        BlockPos origin = this.mob.blockPosition();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = -8; x < 9; x++) {
            for (int y = -8; y < 9; y++) {
                for (int z = -8; z < 9; z++) {
                    cursor.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
                    // 1.12 是 TileEntityStatue：这里雕像是带 BlockEntity 的 StatueBlock
                    if (level.getBlockEntity(cursor) != null) {
                        BlockState state = level.getBlockState(cursor);
                        Block block = state.getBlock();
                        if (block instanceof StatueBlock) {
                            this.statuePos = cursor.immutable();
                            return true;
                        }
                    } else if (level.getBlockState(cursor).getBlock() instanceof StatueBlock) {
                        this.statuePos = cursor.immutable();
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return this.idleTime >= 0;
    }

    @Override
    public void start() {
        this.idleTime = 20 + this.mob.getRandom().nextInt(20);
        if (this.statuePos == null) {
            return;
        }
        this.mob.getNavigation().moveTo(
                this.statuePos.getX() + (this.mob.getRandom().nextBoolean() ? 1 : -1),
                this.mob.getY(),
                this.statuePos.getZ() + (this.mob.getRandom().nextBoolean() ? 1 : -1),
                0.5D);
        if (!this.mob.level().isClientSide) {
            float pitch;
            if (this.mob instanceof EntityShoggoth) {
                pitch = this.mob.isBaby() ? 1.5F : 0.8F;
            } else {
                pitch = (this.mob.getRandom().nextFloat() - this.mob.getRandom().nextFloat()) * 0.2F + 1.0F;
            }
            this.mob.level().playSound(null, this.mob.blockPosition(), ACSounds.REMNANT_CHANT.get(),
                    SoundSource.NEUTRAL, 1.0F, pitch);
        }
    }

    @Override
    public void tick() {
        --this.idleTime;
        if (this.statuePos != null) {
            // 原作 updateTask：getLookHelper().setLookPosition(雕像)
            this.mob.getLookControl().setLookAt(
                    this.statuePos.getX() + 0.5D, this.statuePos.getY() + 0.5D, this.statuePos.getZ() + 0.5D);
        }
    }

    @Override
    public void stop() {
        this.idleTime = 0;
        this.statuePos = null;
    }
}
