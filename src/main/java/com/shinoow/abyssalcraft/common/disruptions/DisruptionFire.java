package com.shinoow.abyssalcraft.common.disruptions;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** 着火（原作 {@code DisruptionFire}）：16 格内每个玩家着火 20 tick（1 秒）。 */
public class DisruptionFire extends DisruptionEntry {

    public DisruptionFire() {
        super("fire", null);
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            player.setRemainingFireTicks(20);
        }
    }
}
