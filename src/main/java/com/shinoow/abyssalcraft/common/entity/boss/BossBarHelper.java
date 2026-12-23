package com.shinoow.abyssalcraft.common.entity.boss;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Boss 血条：对应原作的 {@code BossInfoServer}（蓝色进度条 + 压暗天空）。
 * <p>
 * 原作在血量 75% / 50% / 25% 三个节点换色（蓝 → 绿 → 黄 → 红），这里照抄阈值。
 */
public final class BossBarHelper {

    private final net.minecraft.server.level.ServerBossEvent event;

    public BossBarHelper(Component name) {
        this.event = new net.minecraft.server.level.ServerBossEvent(name,
                BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
        this.event.setDarkenScreen(true);
    }

    public void addPlayer(ServerPlayer player) {
        this.event.addPlayer(player);
    }

    public void removePlayer(ServerPlayer player) {
        this.event.removePlayer(player);
    }

    /** 每 tick 刷新进度与颜色。 */
    public void update(LivingEntity boss) {
        float percent = boss.getHealth() / boss.getMaxHealth();
        this.event.setProgress(percent);
        if (percent > 0.75F) {
            this.event.setColor(BossEvent.BossBarColor.BLUE);
        } else if (percent > 0.5F) {
            this.event.setColor(BossEvent.BossBarColor.GREEN);
        } else if (percent > 0.25F) {
            this.event.setColor(BossEvent.BossBarColor.YELLOW);
        } else {
            this.event.setColor(BossEvent.BossBarColor.RED);
        }
    }

    public void removeAll() {
        this.event.removeAllPlayers();
    }

    /** 找最近的玩家（原作 {@code world.getClosestPlayerToEntity}）。 */
    public static Player closestPlayer(LivingEntity boss, double range) {
        return boss.level().getNearestPlayer(boss, range);
    }
}
