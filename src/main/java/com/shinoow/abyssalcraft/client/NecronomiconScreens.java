package com.shinoow.abyssalcraft.client;

import com.shinoow.abyssalcraft.client.screen.NecronomiconScreen;
import net.minecraft.client.Minecraft;

/** 客户端入口：只负责开界面，避免通用代码直接引用客户端类。 */
public final class NecronomiconScreens {

    private NecronomiconScreens() {}

    public static void openBook() {
        Minecraft.getInstance().setScreen(new NecronomiconScreen());
    }
}
