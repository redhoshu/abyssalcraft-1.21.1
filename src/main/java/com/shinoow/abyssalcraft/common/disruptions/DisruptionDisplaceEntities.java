package com.shinoow.abyssalcraft.common.disruptions;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

/**
 * 位置互换（原作 {@code DisruptionDisplaceEntities}）：16 格内每个生物都和随机一个同伴换位。
 * <p>
 * 原作的实现有个“特性”：换完之后列表里后面的实体再被处理时，坐标已经是新的，
 * 所以同一对可能被换多次。这里照抄，不做去重。
 */
public class DisruptionDisplaceEntities extends DisruptionEntry {

    public DisruptionDisplaceEntities() {
        super("displace", null);
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(16));
        if (entities.isEmpty()) {
            return;
        }
        for (LivingEntity entity : entities) {
            LivingEntity other = entities.get(level.getRandom().nextInt(entities.size()));
            double x = entity.getX();
            double y = entity.getY();
            double z = entity.getZ();
            entity.teleportTo(other.getX(), other.getY(), other.getZ());
            other.teleportTo(x, y, z);
        }
    }
}
