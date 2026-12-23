package com.shinoow.abyssalcraft.client;

import net.minecraft.network.chat.Component;

/**
 * 跨维度笼 tooltip 里那个金色按键名（原作 {@code ClientProxy.use_cage.getDisplayName()}）。
 * <p>
 * 单独拆成一个只在客户端加载的类：{@code KeyMapping} 属于客户端包，
 * 物品类在服务端也会被加载，直接引用会在专用服务器上炸。
 */
public final class CageKeyName {

    private CageKeyName() {}

    public static Component get() {
        return ACKeyMappings.CAGE_CAPTURE.getTranslatedKeyMessage();
    }
}
