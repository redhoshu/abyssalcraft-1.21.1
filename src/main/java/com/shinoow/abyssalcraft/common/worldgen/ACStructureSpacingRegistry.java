package com.shinoow.abyssalcraft.common.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 结构最小间距记录，对应原作 {@code StructureGraveyard#tooClose} /
 * {@code StructureShoggothPit#tooClose}。
 *
 * <p>原作在结构生成器里维护 {@code Map<dim, Set<BlockPos>>}，每放下一个就记一笔，
 * 下一次先算 3D 距离，低于配置的 {@code graveyardGenerationDistance} /
 * {@code shoggothLairGenerationDistance} 就放弃。1.21 侧没有这种位置，所以
 * placed_feature 的概率再密也会贴着长，这里把同一个语义补回来。</p>
 */
public final class ACStructureSpacingRegistry {

    /** 参与间距约束的结构类别。 */
    public enum Kind {
        GRAVEYARD,
        SHOGGOTH_LAIR
    }

    private static final Map<ResourceKey<Level>, Map<Kind, Set<BlockPos>>> POSITIONS = new ConcurrentHashMap<>();

    private ACStructureSpacingRegistry() {}

    /** 该位置周围 {@code minDistance} 格内是否已有同类结构。 */
    public static boolean tooClose(ServerLevel level, Kind kind, BlockPos pos, int minDistance) {
        Set<BlockPos> set = positions(level, kind);
        synchronized (set) {
            for (BlockPos other : set) {
                if (other.distSqr(pos) <= (double) minDistance * minDistance) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 记下已经生成的结构位置。 */
    public static void remember(ServerLevel level, Kind kind, BlockPos pos) {
        Set<BlockPos> set = positions(level, kind);
        synchronized (set) {
            set.add(pos.immutable());
        }
    }

    /** 已记录的数量（探针用）。 */
    public static int count(ServerLevel level, Kind kind) {
        Set<BlockPos> set = positions(level, kind);
        synchronized (set) {
            return set.size();
        }
    }

    /** 清空记录（探针用）。 */
    public static void clear() {
        POSITIONS.clear();
    }

    private static Set<BlockPos> positions(ServerLevel level, Kind kind) {
        return POSITIONS
                .computeIfAbsent(level.dimension(), key -> new ConcurrentHashMap<>())
                .computeIfAbsent(kind, key -> new HashSet<>());
    }
}
