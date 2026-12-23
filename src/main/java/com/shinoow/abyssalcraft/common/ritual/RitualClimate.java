package com.shinoow.abyssalcraft.common.ritual;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 环境仪式的"按柱推进"引擎（净化 / 治疫 / 清理 / 侵染四条）。
 *
 * <p>原作这四条仪式的 {@code completeRitualServer} 是同一套写法：范围取
 * {@code ACConfig.xxxRitualRange * 8} 格（配置单位是区块，默认 32 → 256 格），
 * 逐根柱子筛群系，然后按 {@code ScheduledProcess(num * 2)} 调度——每 256 根柱用 2 tick，
 * 也就是每 tick 128 根。作用范围太大，一次做完会把服务端卡死，所以这里也排队分帧。
 *
 * <p>1.21 没有 {@code ChunkAccess#fillBiome}，写群系只能走区块段的生物群系调色板，
 * 这里用 {@code PalettedContainer#set} 直接写（区块段内坐标是 x&amp;3 / y&amp;3 / z&amp;3）。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class RitualClimate {

    /** 每 tick 处理的柱子数（原作 256 根柱 / 2 tick）。 */
    private static final int COLUMNS_PER_TICK = 128;
    /** 小范围直接同步做完，省得分帧把小仪式拖成好几秒。 */
    private static final int SYNC_LIMIT = 4096;

    private static final Deque<Job> JOBS = new ArrayDeque<>();

    private RitualClimate() {}

    /** 柱子回调：第二参是这根柱子被筛中时的群系（原作也是读一次就往下用）。 */
    public interface ColumnAction {
        void apply(BlockPos column, Holder<Biome> biome);
    }

    private static final class Job {
        private final ServerLevel level;
        private final List<BlockPos> columns;
        private final List<Holder<Biome>> biomes;
        private final ColumnAction action;
        private int cursor;

        private Job(ServerLevel level, List<BlockPos> columns, List<Holder<Biome>> biomes,
                    ColumnAction action) {
            this.level = level;
            this.columns = columns;
            this.biomes = biomes;
            this.action = action;
        }
    }

    // ------------------------------------------------------------------ 调度

    /** 在 {@code ±radius} 的方形范围内，把群系满足 {@code filter} 的柱子逐根交给 {@code action}。 */
    public static void run(ServerLevel level, BlockPos origin, int radius, Predicate<Holder<Biome>> filter,
                           ColumnAction action) {
        int side = radius * 2 + 1;
        List<BlockPos> columns = new ArrayList<>();
        List<Holder<Biome>> biomes = new ArrayList<>();
        int y = origin.getY();
        for (int x = origin.getX() - radius; x <= origin.getX() + radius; ++x) {
            for (int z = origin.getZ() - radius; z <= origin.getZ() + radius; ++z) {
                BlockPos column = new BlockPos(x, y, z);
                // 用 getNoiseBiome：它读的是 chunk 里那份可改写的群系容器（setBiome 写的就是这里）。
                // 注意别换成 Level#getBiome —— 那个走 BiomeManager 的噪声缓存，改了容器也读不到新值。
                Holder<Biome> here = level.getNoiseBiome(column.getX() >> 2, column.getY() >> 2, column.getZ() >> 2);
                if (filter.test(here)) {
                    columns.add(column);
                    biomes.add(here);
                }
            }
        }
        if (columns.isEmpty()) {
            return;
        }
        if ((long) side * side <= SYNC_LIMIT) {
            for (int i = 0; i < columns.size(); ++i) {
                action.apply(columns.get(i), biomes.get(i));
            }
            return;
        }
        JOBS.add(new Job(level, columns, biomes, action));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        Job job = JOBS.peek();
        int budget = COLUMNS_PER_TICK;
        while (job != null && budget > 0) {
            while (job.cursor < job.columns.size() && budget > 0) {
                job.action.apply(job.columns.get(job.cursor), job.biomes.get(job.cursor));
                ++job.cursor;
                --budget;
            }
            if (job.cursor >= job.columns.size()) {
                JOBS.poll();
                job = JOBS.peek();
            } else {
                break;
            }
        }
    }

    // ------------------------------------------------------------------ 群系

    /** 按 id 取群系（mod 命名空间）。 */
    public static Holder<Biome> biome(ServerLevel level, String path) {
        ResourceKey<Biome> key = ResourceKey.create(Registries.BIOME,
                ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, path));
        return level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(key);
    }

    /** 按 {@code 命名空间:路径} 取群系。 */
    public static Holder<Biome> vanityBiome(ServerLevel level, String fullId) {
        ResourceLocation id = ResourceLocation.parse(fullId);
        return level.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(ResourceKey.create(Registries.BIOME, id));
    }

    public static boolean is(Holder<Biome> holder, String... fullOrModPaths) {
        var key = holder.unwrapKey();
        if (key.isEmpty()) {
            return false;
        }
        ResourceLocation id = key.get().location();
        for (String candidate : fullOrModPaths) {
            if (candidate.indexOf(':') >= 0) {
                if (id.equals(ResourceLocation.parse(candidate))) {
                    return true;
                }
            } else if (id.getNamespace().equals(AbyssalCraft.MOD_ID) && id.getPath().equals(candidate)) {
                return true;
            }
        }
        return false;
    }

    /** 写一格群系（1.21 没有 fillBiome，直接改区块段的调色板）。 */
    public static void setBiome(ServerLevel level, BlockPos pos, Holder<Biome> biome) {
        LevelChunk chunk = level.getChunkAt(pos);
        LevelChunkSection section = chunk.getSection(chunk.getSectionIndex(pos.getY()));
        if (section.getBiomes() instanceof PalettedContainer<Holder<Biome>> container) {
            // 生物群系容器是 4×4×4 的「quart 级」格，索引要先把方块坐标压到 quart 坐标再取低 2 位。
            container.set((pos.getX() >> 2) & 3, (pos.getY() >> 2) & 3, (pos.getZ() >> 2) & 3, biome);
            chunk.setUnsaved(true);
        }
    }

    // ------------------------------------------------------------------ 柱子

    /** 把整根柱子按映射改写，返回改动的方块数。 */
    public static int convertColumn(ServerLevel level, BlockPos column, UnaryOperator<BlockState> mapping) {
        int changed = 0;
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = minY; y < maxY; ++y) {
            cursor.set(column.getX(), y, column.getZ());
            BlockState state = level.getBlockState(cursor);
            if (state.isAir()) {
                continue;
            }
            BlockState mapped = mapping.apply(state);
            if (mapped != null && mapped != state) {
                level.setBlock(cursor, mapped, 2);
                ++changed;
            }
        }
        return changed;
    }

    /** 目标方块同名属性跟着带过去（朝向、半砖、原木轴向之类）。 */
    public static BlockState copyProperties(BlockState from, BlockState to) {
        BlockState result = to;
        for (Property<?> property : from.getProperties()) {
            if (result.hasProperty(property)) {
                result = copyOne(from, result, property);
            }
        }
        return result;
    }

    private static <T extends Comparable<T>> BlockState copyOne(BlockState from, BlockState to,
                                                                Property<T> property) {
        return to.setValue(property, from.getValue(property));
    }
}
