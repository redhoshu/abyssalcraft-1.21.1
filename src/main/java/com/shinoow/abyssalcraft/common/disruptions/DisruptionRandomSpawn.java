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
 * 随机怪物（原作 {@code DisruptionRandomSpawn}）：按当前群系的怪物刷新表抽 1 只。
 * <p>
 * 与 {@link DisruptionRandomSwarm} 同一套避让规则，但抽到小型恐惧兽 10 次后直接放弃（原作 {@code return}）。
 */
public class DisruptionRandomSpawn extends DisruptionEntry {

    public DisruptionRandomSpawn() {
        super("randomSpawn", null);
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        var spawns = level.getBiome(pos).value().getMobSettings().getMobs(MobCategory.MONSTER);
        if (spawns.isEmpty()) {
            return;
        }
        EntityType<?> dreadbeast = ACEntities.LESSER_DREADBEAST.get();

        MobSpawnSettings.SpawnerData entry = spawns.getRandom(level.getRandom()).orElse(null);
        if (entry == null) {
            return;
        }
        if (entry.type == dreadbeast) {
            int attempts = 0;
            while (entry.type == dreadbeast) {
                if (attempts == 10) {
                    return;
                }
                attempts++;
                entry = spawns.getRandom(level.getRandom()).orElse(null);
                if (entry == null) {
                    return;
                }
            }
        }
        DisruptionSpawning.spawnNearby(level, pos, entry.type);
    }
}
