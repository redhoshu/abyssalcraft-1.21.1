package com.shinoow.abyssalcraft.common.disruptions;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * 冰冻（原作 {@code DisruptionFreeze}）：16 格内每个玩家获得缓慢 XV 5 秒。
 * <p>
 * 注意这是 {@code amplifier = 14}（游戏内显示 缓慢 XV），不是缓慢 I —— 玩家基本动不了。
 */
public class DisruptionFreeze extends DisruptionEntry {

    public DisruptionFreeze() {
        super("freeze", null);
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 14));
        }
    }
}
