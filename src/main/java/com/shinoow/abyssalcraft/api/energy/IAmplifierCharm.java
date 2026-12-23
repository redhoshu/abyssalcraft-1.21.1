package com.shinoow.abyssalcraft.api.energy;

import javax.annotation.Nullable;

/**
 * 可以给「能量操纵器」（雕像等）挂载增幅的物品（原作 {@code IAmplifierCharm}）。
 */
public interface IAmplifierCharm {

    /** 该物品提供的增幅类型，{@code null} 表示这是一个「卸下」用的空符咒。 */
    @Nullable
    AmplifierType getAmplifier();

    /** 该物品绑定的神祇，仪式符咒为 {@code null}。 */
    @Nullable
    DeityType getDeity();
}
