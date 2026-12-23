package com.shinoow.abyssalcraft.api.energy.disruption;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.DeityType;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;

/**
 * 生成型扰乱（原作 {@code DisruptionSpawn}）：在操纵器周围刷出<b>一只</b>指定生物。
 */
public class DisruptionSpawn extends DisruptionEntry {

    private final EntityType<?> entityType;

    public DisruptionSpawn(String unlocalizedName, DeityType deity, EntityType<?> entityType) {
        super(unlocalizedName, deity);
        this.entityType = entityType;
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        DisruptionSpawning.spawnNearby(level, pos, entityType);
    }
}
