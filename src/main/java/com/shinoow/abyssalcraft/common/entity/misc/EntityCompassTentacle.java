package com.shinoow.abyssalcraft.common.entity.misc;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * 触手罗盘指示物，围绕玩家缓慢旋转后自毁。
 */
public class EntityCompassTentacle extends Entity {

    public EntityCompassTentacle(EntityType<? extends EntityCompassTentacle> type, Level level) {
        super(type, level);
    }

    private int life = 60;

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && --this.life <= 0) {
            this.discard();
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
}
