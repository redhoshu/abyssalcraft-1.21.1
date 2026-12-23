package com.shinoow.abyssalcraft.common.disruptions;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionSpawning;
import com.shinoow.abyssalcraft.registry.ACEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;

/**
 * 随机怪物群（原作 {@code DisruptionRandomSwarm}）：按当前群系的怪物刷新表抽 4 只。
 * <p>
 * 原作会尽力避开「小型恐惧兽」（它太强、一次刷 4 只太离谱），最多重抽 10 次；
 * 10 次都抽到就整轮跳过。这里照抄。
 */
public class DisruptionRandomSwarm extends DisruptionEntry {

    public DisruptionRandomSwarm() {
        super("randomSwarm", null);
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        var spawns = level.getBiome(pos).value().getMobSettings().getMobs(MobCategory.MONSTER);
        if (spawns.isEmpty()) {
            return;
        }
        EntityType<?> dreadbeast = ACEntities.LESSER_DREADBEAST.get();

        for (int i = 0; i < 4; i++) {
            MobSpawnSettings.SpawnerData entry = spawns.getRandom(level.getRandom()).orElse(null);
            if (entry == null) {
                continue;
            }
            if (entry.type == dreadbeast) {
                int attempts = 0;
                while (entry.type == dreadbeast && attempts < 10) {
                    attempts++;
                    entry = spawns.getRandom(level.getRandom()).orElse(null);
                    if (entry == null) {
                        break;
                    }
                }
                if (entry == null || (attempts == 10 && entry.type == dreadbeast)) {
                    continue;
                }
            }
            DisruptionSpawning.spawnNearby(level, pos, entry.type);
        }
    }
}
