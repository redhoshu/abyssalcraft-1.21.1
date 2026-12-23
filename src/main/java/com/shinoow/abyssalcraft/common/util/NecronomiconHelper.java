package com.shinoow.abyssalcraft.common.util;

import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 原作 {@code api/entity/EntityUtil} 里跟死灵之书有关的判定。
 * <p>
 * 原作 {@code hasNecronomicon} 会检查普通、深渊荒原、恐惧之地、奥莫索尔四种死灵之书以及
 * 深渊全书（{@code abyssalnomicon}）。
 */
public final class NecronomiconHelper {

    private NecronomiconHelper() {}

    public static boolean has(Player player) {
        if (player == null) {
            return false;
        }
        for (ItemStack stack : player.getInventory().items) {
            if (isBook(stack.getItem())) {
                return true;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (isBook(stack.getItem())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isBook(Item item) {
        return item == ACItems.NECRONOMICON.get()
                || item == ACItems.NECRONOMICON_ABYSSAL_WASTELAND.get()
                || item == ACItems.NECRONOMICON_DREADLANDS.get()
                || item == ACItems.NECRONOMICON_OMOTHOL.get()
                || item == ACItems.ABYSSALNOMICON.get();
    }
}
