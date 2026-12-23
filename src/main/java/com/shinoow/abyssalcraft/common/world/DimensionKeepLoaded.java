package com.shinoow.abyssalcraft.common.world;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.config.ACConfig;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 原作 {@code keepLoaded1..4}（{@code InitHandler:288-291}）的 1.21 对应实现。
 *
 * <p>1.12 里这四个开关是交给 {@code DimensionType.register(..., keepLoaded)} 的，
 * 含义是"这个维度的世界实例不参与自动卸载"。1.21 的 {@link ServerLevel} 一旦创建就挂在
 * {@code MinecraftServer#levels} 上直到关服，本身不会再被自动卸载，所以"别卸维度"这件事
 * 在新版本里天然成立；能落地的对应语义是"别让这个世界闲下来把出生区块卸了"——
 * 开启后把该维度的出生区块强制加载（{@link ServerLevel#setChunkForced}），
 * 这与原作注释里"might affect performance"的提示一致（强加载区块确实更吃内存）。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class DimensionKeepLoaded {

    /** 每 5 秒确认一次强制加载票还在（区块票可能被其它逻辑回收）。 */
    private static final int INTERVAL = 100;

    private static int tickCounter;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        tickCounter = 0;
        apply(event.getServer());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        tickCounter = 0;
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (++tickCounter < INTERVAL) {
            return;
        }
        tickCounter = 0;
        apply(event.getServer());
    }

    private static void apply(MinecraftServer server) {
        force(server, ACDimensionIds.ABYSSAL_WASTELAND, ACConfig.keepLoadedWasteland());
        force(server, ACDimensionIds.DREADLANDS, ACConfig.keepLoadedDreadlands());
        force(server, ACDimensionIds.OMOTHOL, ACConfig.keepLoadedOmothol());
        force(server, ACDimensionIds.DARK_REALM, ACConfig.keepLoadedDarkRealm());
    }

    private static void force(MinecraftServer server, ResourceKey<Level> key, boolean enabled) {
        if (!enabled) {
            return;
        }
        ServerLevel level = server.getLevel(key);
        if (level == null) {
            return;
        }
        ChunkPos spawn = new ChunkPos(level.getSharedSpawnPos());
        level.setChunkForced(spawn.x, spawn.z, true);
    }

    private DimensionKeepLoaded() {
    }
}
