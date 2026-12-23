package com.shinoow.abyssalcraft.client;

import com.shinoow.abyssalcraft.registry.ACBlocks;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/**
 * 方块着色：传送门锚点的符文层（tintindex 1）统一染成青绿色幽光。
 */
public final class ACColorHandlers {

    private static final int GLYPH_COLOR = 0x6BE8D8;

    private ACColorHandlers() {
    }

    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> tintIndex == 1 ? GLYPH_COLOR : 0xFFFFFF,
                ACBlocks.PORTAL_ANCHOR.get());
    }
}
