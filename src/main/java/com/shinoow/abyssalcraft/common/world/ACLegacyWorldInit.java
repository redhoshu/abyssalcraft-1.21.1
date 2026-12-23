package com.shinoow.abyssalcraft.common.world;

import com.shinoow.abyssalcraft.common.worldgen.ACLegacyMultiPartStructure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 维度一次性生成物：原作 {@code ChunkGeneratorOmothol.populate} 里的
 * {@code if(x == 0 && z == 0) temple.generate(worldObj, rand, new BlockPos(4, height, 7))}。
 * <p>
 * 1.12 的 {@code populate} 每个区块都会跑，但只有区块 (0,0) 会命中原点判断；1.21 把原点的
 * 东西单独做成「开服建一次」，用 {@link SavedData} 记住是否已经放过，避免重复叠塔。
 */
public final class ACLegacyWorldInit {

    private static final String DATA_NAME = "abyssalcraft_legacy_world";

    /** 本次启动是否成功放下扎哈尔神殿（探针用）。 */
    public static boolean jzaharPlaced;

    /**
     * 是否还等着在第一个 tick 放神殿。
     * <p>
     * {@link ServerStartedEvent} 里没有任何区块票，任何 {@code getChunk}/{@code setChunkForced}
     * 都会把主线程卡死在区块系统上（栈里表现为 ServerChunkCache#managedBlock 自锁），
     * 所以真正的落位推迟到第一个服务器 tick。
     */
    private static boolean pendingJzahar;

    private ACLegacyWorldInit() {
    }

    public static void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        // 奥莫托城市坐标表（神殿/塔的 200 格互斥要用）
        com.shinoow.abyssalcraft.common.worldgen.ACOmotholStructureMemory.bind(server);
        ServerLevel omothol = server.getLevel(ACDimensionIds.OMOTHOL);
        if (omothol == null) {
            return;
        }
        Flags flags = server.overworld().getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(Flags::new, Flags::load), DATA_NAME);
        if (flags.jzaharTemple) {
            return;
        }
        pendingJzahar = true;
    }

    /** 第一个服务器 tick 里落位扎哈尔神殿（此时区块加载才不会被主线程自锁卡死）。 */
    public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        // 世界生成期登记的遗迹商人统一在 tick 里补生成
        com.shinoow.abyssalcraft.common.worldgen.ACOmotholCityStructure.flushPendingRemnants(server);
        if (!pendingJzahar) {
            return;
        }
        pendingJzahar = false;
        ServerLevel omothol = server.getLevel(ACDimensionIds.OMOTHOL);
        if (omothol == null) {
            return;
        }
        Flags flags = server.overworld().getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(Flags::new, Flags::load), DATA_NAME);
        if (flags.jzaharTemple) {
            return;
        }

        // 神殿跨好几个区块，模板落位时 StructureTemplate 会 getFluidState 触发区块加载，
        // 先把覆盖范围强制加载出来，落完再全部放掉
        for (int cx = -2; cx <= 3; cx++) {
            for (int cz = -2; cz <= 3; cz++) {
                omothol.setChunkForced(cx, cz, true);
                omothol.getChunk(cx, cz);
            }
        }
        int y = omothol.getHeight(Heightmap.Types.WORLD_SURFACE, 4, 7);
        boolean placed = new ACLegacyMultiPartStructure.JzaharTemple()
                .placeAtOrigin(omothol, new BlockPos(4, y, 7), omothol.getRandom());
        jzaharPlaced = placed;
        if (placed) {
            flags.jzaharTemple = true;
            flags.setDirty();
        }
        for (int cx = -2; cx <= 3; cx++) {
            for (int cz = -2; cz <= 3; cz++) {
                omothol.setChunkForced(cx, cz, false);
            }
        }
    }

    /** 存档级一次性标记。 */
    public static final class Flags extends SavedData {

        private boolean jzaharTemple;

        static Flags load(CompoundTag tag, HolderLookup.Provider registries) {
            Flags flags = new Flags();
            flags.jzaharTemple = tag.getBoolean("JzaharTemple");
            return flags;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            tag.putBoolean("JzaharTemple", jzaharTemple);
            return tag;
        }
    }
}
