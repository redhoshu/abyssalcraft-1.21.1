package com.shinoow.abyssalcraft.api.energy.disruption;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.DeityType;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;

/**
 * 群刷型扰乱（原作 {@code DisruptionSwarm}）：<b>每种</b>生物各刷 4 只。
 * <p>
 * 用来复刻“暗影三件套”“变异羊 + 普通羊”这类操作。
 */
public class DisruptionSwarm extends DisruptionEntry {

    private final List<EntityType<?>> entityTypes;

    public DisruptionSwarm(String unlocalizedName, DeityType deity, EntityType<?>... entityTypes) {
        super(unlocalizedName, deity);
        this.entityTypes = List.of(entityTypes);
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        for (EntityType<?> type : entityTypes) {
            for (int i = 0; i < 4; i++) {
                DisruptionSpawning.spawnNearby(level, pos, type);
            }
        }
    }
}
