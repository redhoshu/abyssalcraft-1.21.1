package com.shinoow.abyssalcraft.client.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 开发期世界生成探针（{@code -Dabyssalcraft.worldprobe=true}）。
 * <p>
 * 目的：真实验证「建筑生成 / 怪物生成」到底有没有发生——把玩家丢进黑暗之地，
 * 强制加载一块区域，等区块生成完，数一遍结构方块（墓碑 / 暗石砖 / 独石柱）和实体。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.CLIENT)
public final class WorldProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.worldprobe");

    private static final ResourceKey<Level> DARK_REALM = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "dark_realm"));

    private static int ticks = -1;
    private static boolean done;
    private static BlockPos center = BlockPos.ZERO;

    private WorldProbe() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!ENABLED || done) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.player.connection == null) {
            return;
        }
        ticks++;
        if (ticks == 1) {
            mc.options.pauseOnLostFocus = false;
            mc.options.save();
        } else if (ticks == 30) {
            mc.options.hideGui = true;
            setup(mc);
        } else if (ticks == 60) {
            move(mc);
        } else if (ticks == 520) {
            scan(mc);
        }
    }

    private static void setup(Minecraft mc) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            AbyssalCraft.LOGGER.warn("[WORLDTEST] 没有内置服务端，探针跳过");
            done = true;
            mc.stop();
            return;
        }
        server.execute(() -> {
            ServerLevel level = server.getLevel(DARK_REALM);
            if (level == null) {
                AbyssalCraft.LOGGER.error("[WORLDTEST] 找不到 dark_realm 维度");
                return;
            }
            for (int cx = -3; cx <= 3; cx++) {
                for (int cz = -3; cz <= 3; cz++) {
                    level.setChunkForced(cx, cz, true);
                }
            }
            AbyssalCraft.LOGGER.info("[WORLDTEST] 已强制加载 dark_realm 7x7 区块");
        });
    }

    private static void move(Minecraft mc) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            return;
        }
        server.execute(() -> {
            ServerLevel level = server.getLevel(DARK_REALM);
            if (level == null) {
                return;
            }
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            player.teleportTo(level, 8.5D, 90.0D, 8.5D, 0.0F, 0.0F);
            center = new BlockPos(8, 80, 8);
            AbyssalCraft.LOGGER.info("[WORLDTEST] 玩家已传送到 dark_realm {}", player.blockPosition());
        });
    }

    private static void scan(Minecraft mc) {
        done = true;
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            mc.stop();
            return;
        }
        server.execute(() -> {
            ServerLevel level = server.getLevel(DARK_REALM);
            if (level == null) {
                mc.stop();
                return;
            }
            int minY = level.getMinBuildHeight();
            int maxY = Math.min(level.getMaxBuildHeight(), 140);
            long tombstones = 0L;
            long darkstoneBrick = 0L;
            long monolith = 0L;
            long chests = 0L;
            java.util.Map<String, Integer> palette = new java.util.HashMap<>();
            for (int x = -48; x <= 48; x += 1) {
                for (int z = -48; z <= 48; z += 1) {
                    for (int y = minY; y < maxY; y += 1) {
                        BlockPos p = center.offset(x, 0, z).atY(y);
                        BlockState st = level.getBlockState(p);
                        if (st.isAir()) {
                            continue;
                        }
                        String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(st.getBlock()).toString();
                        palette.merge(id, 1, Integer::sum);
                        if (id.contains("tombstone")) {
                            tombstones++;
                        }
                        if (id.endsWith("darkstone_brick") || id.endsWith("darkstone_bricks")) {
                            darkstoneBrick++;
                        }
                        if (id.contains("monolith")) {
                            monolith++;
                        }
                        if (id.equals("minecraft:chest")) {
                            chests++;
                        }
                    }
                }
            }
            int entities = level.getEntities((Entity) null,
                    new AABB(center).inflate(64.0D), e -> true).size();
            int ourMobs = level.getEntities((Entity) null, new AABB(center).inflate(64.0D),
                    e -> net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                            .getKey(e.getType()).getNamespace().equals(AbyssalCraft.MOD_ID)).size();
            AbyssalCraft.LOGGER.info("[WORLDTEST] 扫描完成 墓碑={} 暗石砖={} 独石={} 箱子={} 实体={} 本模组实体={}",
                    tombstones, darkstoneBrick, monolith, chests, entities, ourMobs);
            palette.entrySet().stream()
                    .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                    .limit(18)
                    .forEach(e -> AbyssalCraft.LOGGER.info("[WORLDTEST] 方块 {} x{}", e.getKey(), e.getValue()));
            AbyssalCraft.LOGGER.info("[WORLDTEST] DONE");
        });
        new Thread(() -> {
            try {
                Thread.sleep(3000L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().stop());
        }, "world-probe-exit").start();
    }
}
