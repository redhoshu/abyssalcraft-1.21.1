package com.shinoow.abyssalcraft.api.energy.disruption;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.DeityType;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * 一条能量扰乱（原作 {@code DisruptionEntry}）。
 * <p>
 * 扰乱是“从高层位面偷 PE 被惩罚”的随机事件：当操纵器（雕像 / 能量沉积器）的不稳定度越过阈值，
 * 就在它附近随机挑一条扰乱打出来。条目可以绑定某个神祇（只有该神祇下的操纵器会抽到），
 * 也可以不绑定（{}@code null}，任何操纵器都可能抽到）。
 * <p>
 * 1.12.2 用 {@code World + EntityPlayer + I18n}；这里统一收敛到 {@link ServerLevel} 与
 * {@link ServerPlayer}——原作所有条目内部都先判 {@code if(!world.isRemote)}，语义等价。
 */
public abstract class DisruptionEntry {

    /** 语言键前缀，与原作一致。 */
    public static final String PREFIX = "ac.disruption.";

    private final DeityType deity;
    private final String unlocalizedName;

    /**
     * @param unlocalizedName 条目名（主要给死灵之书分类用）
     * @param deity           必须出现该神祇的雕像才会触发；{@code null} 表示不限
     */
    public DisruptionEntry(String unlocalizedName, DeityType deity) {
        this.deity = deity;
        this.unlocalizedName = unlocalizedName;
    }

    /** 该扰乱限定的神祇；{@code null} 表示不限。 */
    public DeityType getDeity() {
        return deity;
    }

    public String getUnlocalizedName() {
        return PREFIX + unlocalizedName;
    }

    public String getLocalizedName() {
        return Component.translatable(getUnlocalizedName()).getString();
    }

    public String getDescription() {
        return Component.translatable(getUnlocalizedName() + ".desc").getString();
    }

    /**
     * 所有“坏事”发生的地方。
     *
     * @param level   当前服务端世界
     * @param pos     操纵器坐标
     * @param players 附近玩家（16 格半径或更大）
     */
    public abstract void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players);
}
