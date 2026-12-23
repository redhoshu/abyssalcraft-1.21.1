package com.shinoow.abyssalcraft.api.event;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.DeityType;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.bus.api.ICancellableEvent;

/**
 * 一条能量扰乱即将发生前触发（原作 {@code ACEvents.DisruptionEvent}，{@code @Cancelable}）。
 * <p>
 * 字段与 getter 一一对应原作：{@link #getDeityType()}（可为 {@code null}）、{@link #getWorld()}、
 * {@link #getPos()}、{@link #getPlayers()}（可为空表）、{@link #getDisruption()}。
 * <p>
 * 取消后本条扰乱不再执行，<b>但服务端仍会照常给客户端发扰乱通知包</b>——原作
 * {@code DisruptionHandler#generateDisruption} 里 {@code sendDisruption} 就写在 if 之外。
 */
public class ACDisruptionEvent extends Event implements ICancellableEvent {

    private final DeityType deity;
    private final Level world;
    private final BlockPos pos;
    private final List<Player> players;
    private final DisruptionEntry disruption;

    public ACDisruptionEvent(DeityType deity, Level world, BlockPos pos, List<Player> players,
                             DisruptionEntry disruption) {
        this.deity = deity;
        this.world = world;
        this.pos = pos;
        this.players = players;
        this.disruption = disruption;
    }

    public DeityType getDeityType() {
        return deity;
    }

    public Level getWorld() {
        return world;
    }

    public BlockPos getPos() {
        return pos;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public DisruptionEntry getDisruption() {
        return disruption;
    }

    /** 原作没有 result，这里也不设；仅为将来兼容保留明确语义。 */
    public TriState hasResult() {
        return TriState.DEFAULT;
    }
}
