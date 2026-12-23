package com.shinoow.abyssalcraft.common.disruptions;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.DeityType;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionSpawning;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.EnderMan;

/**
 * 隐身末影人群（原作 {@code DisruptionInvisibleSwarm}）：刷 2..5 只长期隐身、永久存在的末影人。
 * <p>
 * 哈斯塔与奈亚拉托提普各一份。1.21 已没有「死亡不掉落手持方块」的开关，
 * 故只保留隐身与永久的语义（已登记）。
 */
public class DisruptionInvisibleSwarm extends DisruptionEntry {

    public DisruptionInvisibleSwarm(String unlocalizedName, DeityType deity) {
        super(unlocalizedName, deity);
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        int count = level.getRandom().nextInt(4) + 2;
        for (int i = 0; i < count; i++) {
            EnderMan enderman = EntityType.ENDERMAN.create(level);
            if (enderman == null) {
                continue;
            }
            enderman.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 12000, 1, false, false));
            enderman.setPersistenceRequired();
            if (!DisruptionSpawning.spawnNearby(level, pos, enderman)) {
                enderman.discard();
            }
        }
    }
}
