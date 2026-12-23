package com.shinoow.abyssalcraft.common.disruptions;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.DeityType;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * 饥荒（原作 {@code DisruptionFamine}）：把附近玩家的饥饿值直接抹成 0。
 * <p>
 * 只有阿撒托斯与莎布·尼古拉丝两种神祇各有一份。
 */
public class DisruptionFamine extends DisruptionEntry {

    public DisruptionFamine(String unlocalizedName, DeityType deity) {
        super(unlocalizedName, deity);
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            player.getFoodData().setFoodLevel(0);
        }
    }
}
