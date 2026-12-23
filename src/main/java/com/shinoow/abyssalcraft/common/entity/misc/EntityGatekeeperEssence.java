package com.shinoow.abyssalcraft.common.entity.misc;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 守门人精华：悬浮不落地的掉落物实体。
 */
public class EntityGatekeeperEssence extends ItemEntity {

    public EntityGatekeeperEssence(EntityType<? extends net.minecraft.world.entity.item.ItemEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.lifespan = 6000;
    }

    public EntityGatekeeperEssence(Level level, double x, double y, double z, ItemStack stack) {
        super(level, x, y, z, stack);
        this.setNoGravity(true);
    }

    @Override
    public void tick() {
        super.tick();
        this.setDeltaMovement(this.getDeltaMovement().scale(0.98D));
    }
}
