package com.shinoow.abyssalcraft.common.entity.anti;

import com.shinoow.abyssalcraft.api.entity.IAntiEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.Level;

/**
 * 反蝙蝠（原作 {@code EntityAntiBat}）：12 血，飞行徘徊，撞上非反物质蝙蝠即湮灭。
 * <p>
 * 沿用原版蝙蝠的飞行与休眠逻辑（模型层面必须继承 {@link Bat}），只替换数值与湮灭行为。
 */
public class EntityAntiBat extends Bat implements IAntiEntity {

    public EntityAntiBat(EntityType<? extends Bat> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Bat.createAttributes()
                .add(Attributes.MAX_HEALTH, 12.0D);
    }

    @Override
    protected void doPush(Entity entity) {
        if (AntiAnnihilation.tryAnnihilate(this, entity, entity instanceof Bat && !(entity instanceof IAntiEntity))) {
            return;
        }
        super.doPush(entity);
    }

    /** 原作 {@code getCanSpawnHere}：海平面以下，且亮度判定带一次随机拒绝。 */
    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level,
                                   net.minecraft.world.entity.MobSpawnType spawnType) {
        if (level instanceof net.minecraft.world.level.Level world) {
            if (this.getY() >= world.getSeaLevel()) {
                return false;
            }
            if (this.random.nextBoolean()) {
                return false;
            }
            int light = world.getMaxLocalRawBrightness(this.blockPosition());
            if (light > this.random.nextInt(4)) {
                return false;
            }
        }
        return super.checkSpawnRules(level, spawnType);
    }
}