package com.shinoow.abyssalcraft.client;

import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

/**
 * 按键绑定，1:1 对照 1.12.2 {@code ClientProxy} 里的 {@code KeyBinding}：
 * V 切灵魂石板模式、B 打开过滤面板、G 清空路径，分类名同为「深渊国度」。
 */
public final class ACKeyMappings {

    public static final String CATEGORY = "key.abyssalcraft.category";

    public static final KeyMapping TABLET_MODE =
            new KeyMapping("key.configurator_mode.desc", GLFW.GLFW_KEY_V, CATEGORY);
    public static final KeyMapping TABLET_FILTER =
            new KeyMapping("key.configurator_filter.desc", GLFW.GLFW_KEY_B, CATEGORY);
    public static final KeyMapping TABLET_PATH =
            new KeyMapping("key.configurator_path.desc", GLFW.GLFW_KEY_G, CATEGORY);

    /** 跨维度笼捕获（原作 {@code ClientProxy.use_cage}，默认 N）。 */
    public static final KeyMapping CAGE_CAPTURE =
            new KeyMapping("key.use_cage.desc", GLFW.GLFW_KEY_N, CATEGORY);

    private ACKeyMappings() {}

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(TABLET_MODE);
        event.register(TABLET_FILTER);
        event.register(TABLET_PATH);
        event.register(CAGE_CAPTURE);
    }
}
