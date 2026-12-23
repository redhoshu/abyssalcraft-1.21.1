package com.shinoow.abyssalcraft.common.disruptions;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.AmplifierType;
import com.shinoow.abyssalcraft.api.energy.IEnergyContainer;
import com.shinoow.abyssalcraft.api.energy.IEnergyManipulator;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.energy.PeNetwork;
import com.shinoow.abyssalcraft.registry.ACItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 抽干附近 PE（原作 {@code DisruptionDrainNearbyPE}）。
 * <ol>
 *   <li>操纵器本体在场：按「范围增幅 + 结构范围增幅」扫一片收集器，每个抽掉 1/4 存量
 *       （1/4 概率直接抽干）；</li>
 *   <li>不在场（祭坛触发等）：退化成固定范围 4、高度 0..2，抽 1/2（1/4 概率抽干）；</li>
 *   <li>一个收集器都没抽到：改抽玩家背包里的 PE 物品（1/10，1/4 概率 1/2），
 *       死灵之书系列额外吃 2 点魔法伤害。</li>
 * </ol>
 */
public class DisruptionDrainNearbyPE extends DisruptionEntry {

    public DisruptionDrainNearbyPE() {
        super("potentialEnergyDrain", null);
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        int drained = 0;
        BlockEntity be = level.getBlockEntity(pos);

        if (be instanceof IEnergyManipulator manipulator) {
            int amplifiers = PeNetwork.getRangeAmplifiers(level, pos, manipulator);
            int range = (int) (amplifiers + manipulator.getAmplifier(AmplifierType.RANGE) / 2.0F);
            int span = 3 + range;

            for (int dx = -span; dx <= span; dx++) {
                for (int dy = 0; dy <= amplifiers; dy++) {
                    for (int dz = -span; dz <= span; dz++) {
                        BlockPos target = pos.offset(dx, -dy, dz);
                        if (PeNetwork.isCollector(level, target)) {
                            BlockEntity collectorBe = level.getBlockEntity(target);
                            if (collectorBe instanceof IEnergyContainer collector) {
                                float take = collector.getContainedEnergy()
                                        / (level.getRandom().nextInt(4) == 0 ? 1.0F : 4.0F);
                                collector.consumeEnergy(take);
                            }
                            drained++;
                            smoke(level, target);
                        }
                    }
                }
            }
        } else {
            int range = 4;
            int span = 3 + range;

            for (int dx = -span; dx <= span; dx++) {
                for (int dy = 0; dy <= 2; dy++) {
                    for (int dz = -span; dz <= span; dz++) {
                        BlockPos target = pos.offset(dx, -dy, dz);
                        if (PeNetwork.isCollector(level, target)) {
                            BlockEntity collectorBe = level.getBlockEntity(target);
                            if (collectorBe instanceof IEnergyContainer collector) {
                                float take = collector.getContainedEnergy()
                                        / (level.getRandom().nextInt(4) == 0 ? 1.0F : 2.0F);
                                collector.consumeEnergy(take);
                            }
                            drained++;
                            smoke(level, target);
                        }
                    }
                }
            }
        }

        if (drained == 0) {
            for (ServerPlayer player : players) {
                for (ItemStack stack : player.getInventory().items) {
                    if (stack.isEmpty() || !ItemPE.accepts(stack) || ItemPE.get(stack) <= 0.0F) {
                        continue;
                    }
                    float take = ItemPE.get(stack)
                            / (level.getRandom().nextInt(4) == 0 ? 2.0F : 10.0F);
                    ItemPE.set(stack, ItemPE.get(stack) - take);
                    if (isNecronomicon(stack.getItem())) {
                        player.hurt( level.damageSources().magic(), 2.0F);
                    }
                    for (int i = 0; i < 3; i++) {
                        level.sendParticles(ParticleTypes.LARGE_SMOKE,
                                player.getX() + (level.getRandom().nextDouble() - 0.5D) * player.getBbWidth(),
                                player.getY() + level.getRandom().nextDouble() * player.getBbHeight(),
                                player.getZ() + (level.getRandom().nextDouble() - 0.5D) * player.getBbWidth(),
                                1, 0.0D, 0.0D, 0.0D, 0.0D);
                    }
                }
            }
        }
    }

    private static void smoke(ServerLevel level, BlockPos pos) {
        for (int i = 0; i < 3; i++) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 1,
                    0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    /** 原作 {@code isNecronomicon}：五本书都算。 */
    private static boolean isNecronomicon(Item item) {
        return item == ACItems.NECRONOMICON.get()
                || item == ACItems.NECRONOMICON_ABYSSAL_WASTELAND.get()
                || item == ACItems.NECRONOMICON_DREADLANDS.get()
                || item == ACItems.NECRONOMICON_OMOTHOL.get()
                || item == ACItems.ABYSSALNOMICON.get();
    }
}
