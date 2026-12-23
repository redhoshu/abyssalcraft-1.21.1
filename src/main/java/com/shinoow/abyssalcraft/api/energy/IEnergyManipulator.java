package com.shinoow.abyssalcraft.api.energy;

import java.util.Set;

import javax.annotation.Nullable;

/**
 * 「能量操纵器」（原作 {@code IEnergyManipulator}）的本移植子集。
 * <p>
 * 目前只有神祇雕像实现：符咒插进去之后会给出对应类型的增幅，
 * 数值按原作在「神祇匹配 / 不匹配」两种情况下取值。
 */
public interface IEnergyManipulator {

    /** 当前是否挂了增幅。 */
    boolean isActive();

    /** 挂上增幅（仅在尚未激活时生效，与原作一致）。 */
    void setActive(AmplifierType amplifier, @Nullable DeityType deity);

    /** 卸下增幅。 */
    void setActiveAmplifier(@Nullable AmplifierType amplifier);

    /** 卸下神祇。 */
    void setActiveDeity(@Nullable DeityType deity);

    @Nullable
    AmplifierType getActiveAmplifier();

    @Nullable
    DeityType getActiveDeity();

    /** 本体自带的神祇（雕像来自方块类型），非神祇方块为 {@code null}。 */
    @Nullable
    DeityType getDeity();

    /** 某类增幅的实际数值，未激活或不匹配时返回 0。 */
    float getAmplifier(AmplifierType type);

    /** 累计「不稳定度」，到 100 触发扰乱（原作阈值）。 */
    void addTolerance(int amount);

    int getTolerance();

    /**
     * 一次供能的量（原作 {@code IEnergyManipulator#getEnergyQuanta}）：
     * 雕像未激活 5、激活后 {@code 10 × max(力量增幅, 1)}。
     */
    default float getEnergyQuanta() {
        return 5.0F;
    }

    /** 是否还拿得出 PE 往外给（原作 {@code IEnergyManipulator#canTransferPE}）。 */
    default boolean canTransferPE() {
        return true;
    }

    /** 不稳定度超限时的扰乱（原作落雷 + 扰乱表）；子类按自己神祇改写。 */
    default void disrupt() {
    }

    /**
     * 已经被这台操纵器锁定、会被定期灌 PE 的收集器位置。
     * <p>
     * 必须是<b>可变</b>集合：{@code locateCollectors} 会先 {@code clear()} 再重新填。
     */
    default Set<net.minecraft.core.BlockPos> getEnergyCollectors() {
        return Set.of();
    }
}
