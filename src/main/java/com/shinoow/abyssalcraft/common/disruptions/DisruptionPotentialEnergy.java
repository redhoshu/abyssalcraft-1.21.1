package com.shinoow.abyssalcraft.common.disruptions;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;
import com.shinoow.abyssalcraft.common.energy.ItemPE;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * 潜在能量反噬（原作 {@code DisruptionPotentialEnergy}）。
 * <p>
 * 每个玩家身上<b>第一件</b>含 PE 的物品被抽走 1/10 存量，并吃 2 点魔法伤害。
 * 破折号位置照抄原作：伤害在 {@code consumeEnergy} 之后，且每个玩家只处理一件。
 */
public class DisruptionPotentialEnergy extends DisruptionEntry {

    public DisruptionPotentialEnergy() {
        super("potentialEnergy", null);
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            for (ItemStack stack : player.getInventory().items) {
                if (!stack.isEmpty() && ItemPE.accepts(stack) && ItemPE.get(stack) > 0.0F) {
                    ItemPE.set(stack, ItemPE.get(stack) * 0.9F);
                    player.hurt( level.damageSources().magic(), 2.0F);
                    break;
                }
            }
        }
    }
}
