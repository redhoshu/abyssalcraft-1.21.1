package com.shinoow.abyssalcraft.api.entity;

/**
 * 暗影生物标记（对应原作 {@code AbyssalCraftAPI.SHADOW} 这个 creature attribute）。
 * <p>
 * 1.21 的 {@code MobType} 里没有「暗影」这一档，所以用空接口代替。
 * 目前的用处是死亡钩子：暗影生物在暗域里倒下**不会**再变成别的暗影生物
 * （原作 {@code e.getCreatureAttribute() != AbyssalCraftAPI.SHADOW} 那个条件）。
 */
public interface IShadowEntity {
}
