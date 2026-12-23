package com.shinoow.abyssalcraft.client;

import net.minecraft.network.chat.Component;

/**
 * 灵魂石板三条按键的实际键位名（原作 {@code ClientProxy.spirit_tablet_mode/filter/path.getDisplayName()}）。
 * <p>
 * 只在客户端加载：{@code KeyMapping} 属于客户端包，工具提示在服务端也会被渲染（容器里的物品预览），
 * 直接引用会在专用服务器上炸。
 */
public final class TabletKeyNames {

    private TabletKeyNames() {}

    public static Component mode() {
        return ACKeyMappings.TABLET_MODE.getTranslatedKeyMessage();
    }

    public static Component filter() {
        return ACKeyMappings.TABLET_FILTER.getTranslatedKeyMessage();
    }

    public static Component path() {
        return ACKeyMappings.TABLET_PATH.getTranslatedKeyMessage();
    }
}
