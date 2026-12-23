package com.shinoow.abyssalcraft.client.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 开发期建筑生成探针（{@code -Dabyssalcraft.structureprobe=true}）。
 * <p>
 * 目的：把「建筑生成机制没生效」拆成可判定的事实——直接用服务端 {@code /place feature} 与
 * {@code /place structure} 在玩家附近硬放一次，再数一遍产物方块。
 * 放不出来 = 特征/结构本身坏了；放得出来 = 只是随机概率/群系标签的问题。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.CLIENT)
public final class StructureProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.structureprobe");

    private static int ticks = -1;
    private static boolean done;
    private static BlockPos origin = BlockPos.ZERO;
    private static ServerLevel probeLevel;

    private StructureProbe() {}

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
            run(mc);
        } else if (ticks == 90) {
            verify(mc);
        }
    }

    private static void run(Minecraft mc) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            done = true;
            mc.stop();
            return;
        }
        server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            probeLevel = player.serverLevel();
            origin = player.blockPosition().offset(0, 0, 24);
            int cx = origin.getX() >> 4;
            int cz = origin.getZ() >> 4;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    probeLevel.setChunkForced(cx + dx, cz + dz, true);
                }
            }
            // 先把落脚点周围清空，避免山体挡住结构
            for (int dx = -8; dx <= 8; dx++) {
                for (int dz = -8; dz <= 8; dz++) {
                    for (int dy = -2; dy <= 8; dy++) {
                        probeLevel.setBlockAndUpdate(origin.offset(dx, dy, dz),
                                dy == -2 ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()
                                        : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                    }
                }
            }
            place("structure", "abyssalcraft:aby_stronghold", origin);
            place("feature", "abyssalcraft:graveyard_small", origin.offset(24, 0, 0));
            place("feature", "abyssalcraft:circular_shrine", origin.offset(-24, 0, 0));
            place("feature", "abyssalcraft:graveyard_large", origin.offset(0, 0, 24));
            AbyssalCraft.LOGGER.info("[STRUCTTEST] 已尝试放置 4 个建筑，中心 {}", origin);
        });
    }

    private static void place(String kind, String id, BlockPos pos) {
        var source = probeLevel.getServer().createCommandSourceStack()
                .withLevel(probeLevel)
                .withPosition(Vec3.atCenterOf(pos))
                .withPermission(2)
                .withSuppressedOutput();
        String cmd = "place " + kind + " " + id + " " + pos.getX() + " " + pos.getY() + " " + pos.getZ();
        try {
            probeLevel.getServer().getCommands().performPrefixedCommand(source, cmd);
            AbyssalCraft.LOGGER.info("[STRUCTTEST] 执行 {}", cmd);
        } catch (Exception e) {
            AbyssalCraft.LOGGER.error("[STRUCTTEST] {} 抛异常 {}", cmd, e.toString());
        }
    }

    private static void verify(Minecraft mc) {
        done = true;
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            mc.stop();
            return;
        }
        server.execute(() -> {
            count("aby_stronghold(独石/暗石砖)", origin, 32);
            count("graveyard_small(墓碑)", origin.offset(24, 0, 0), 16);
            count("circular_shrine(独石)", origin.offset(-24, 0, 0), 16);
            count("graveyard_large(墓碑)", origin.offset(0, 0, 24), 16);
            AbyssalCraft.LOGGER.info("[STRUCTTEST] DONE");
        });
        new Thread(() -> {
            try {
                Thread.sleep(2500L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().stop());
        }, "structure-probe-exit").start();
    }

    private static void count(String label, BlockPos pos, int radius) {
        int tombstones = 0;
        int bricks = 0;
        int monolith = 0;
        int nonAir = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -4; dy <= 24; dy++) {
                    BlockPos p = pos.offset(dx, dy, dz);
                    BlockState st = probeLevel.getBlockState(p);
                    if (st.isAir()) {
                        continue;
                    }
                    String id = BuiltInRegistries.BLOCK.getKey(st.getBlock()).toString();
                    if (id.contains("tombstone")) {
                        tombstones++;
                    }
                    if (id.contains("darkstone_brick")) {
                        bricks++;
                    }
                    if (id.contains("monolith")) {
                        monolith++;
                    }
                    nonAir++;
                }
            }
        }
        AbyssalCraft.LOGGER.info("[STRUCTTEST] {} 墓碑={} 暗石砖={} 独石={} 非空气={}", label, tombstones,
                bricks, monolith, nonAir);
    }
}
