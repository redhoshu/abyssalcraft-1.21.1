package com.shinoow.abyssalcraft.common.energy;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * 能量干扰（原作 {@code EnergyDisruption}）：被干扰的区域内所有 PE 机器停摆。
 * 只按到期游戏刻比较，不需要逐 tick 清理。
 */
public final class EnergyDisruption {

    private static final Map<Level, Map<BlockPos, Long>> ACTIVE = new HashMap<>();

    private EnergyDisruption() {}

    public static void disrupt(Level level, BlockPos center, int radius, int ticks) {
        if (level.isClientSide()) {
            return;
        }
        // 原作 {@code no_disruptions}：整条干扰机制关掉时不再记录任何干扰。
        if (com.shinoow.abyssalcraft.config.ACConfig.flag(
                com.shinoow.abyssalcraft.config.ACConfig.NO_DISRUPTIONS)) {
            return;
        }
        long until = level.getGameTime() + ticks;
        Map<BlockPos, Long> map = ACTIVE.computeIfAbsent(level, k -> new HashMap<>());
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius),
                center.offset(radius, radius, radius))) {
            map.merge(pos.immutable(), until, Math::max);
        }
    }

    public static boolean isDisrupted(Level level, BlockPos pos) {
        Map<BlockPos, Long> map = ACTIVE.get(level);
        if (map == null || map.isEmpty()) {
            return false;
        }
        Long until = map.get(pos);
        if (until == null) {
            return false;
        }
        if (level.getGameTime() >= until) {
            map.remove(pos);
            return false;
        }
        return true;
    }

    /** 清掉已过期的记录，避免长期存档里 map 无限膨胀。 */
    public static void tick(Level level) {
        Map<BlockPos, Long> map = ACTIVE.get(level);
        if (map == null || map.isEmpty()) {
            return;
        }
        long now = level.getGameTime();
        for (Iterator<Long> it = map.values().iterator(); it.hasNext();) {
            if (now >= it.next()) {
                it.remove();
            }
        }
    }
}
