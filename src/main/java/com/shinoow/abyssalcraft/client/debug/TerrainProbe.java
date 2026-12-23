package com.shinoow.abyssalcraft.client.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.common.world.ACLegacyWorldInit;
import com.shinoow.abyssalcraft.common.worldgen.ACLegacyMultiPartStructure;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 开发期地形/结构全量核查探针（{@code -Dabyssalcraft.terrainprobe=true}）。
 * <p>
 * 三件事：① 5 个地形 placed_feature 是否注册；② 目标群系的 features 列表里是否真的挂上了
 * （即 biome_modifier 生效）；③ 在对应维度硬放一次特征/封印锁巢穴，数产物方块。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.CLIENT)
public final class TerrainProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.terrainprobe");

    private static int ticks = -1;
    private static boolean done;

    private TerrainProbe() {}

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
        } else if (ticks == 120) {
            finish(mc);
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
            registry(server);
            wiring(server);

            ServerLevel wasteland = server.getLevel(ACDimensionIds.ABYSSAL_WASTELAND);
            ServerLevel dreadlands = server.getLevel(ACDimensionIds.DREADLANDS);
            ServerLevel darkRealm = server.getLevel(ACDimensionIds.DARK_REALM);

            if (wasteland != null) {
                BlockPos at = force(wasteland, 4000, 4000);
                place(wasteland, "feature", "abyssalcraft:abyssal_stalagmite", at);
                place(wasteland, "feature", "abyssalcraft:abyssal_stone_lake", at.offset(40, 0, 0));
            }
            if (dreadlands != null) {
                BlockPos at = force(dreadlands, 4000, 4000);
                place(dreadlands, "feature", "abyssalcraft:dreadlands_stalagmite", at);
                place(dreadlands, "feature", "abyssalcraft:chagaroth_entrance", at.offset(40, 0, 0));
                sealingLock(dreadlands, at.offset(0, 0, 40));
            }
            if (darkRealm != null) {
                BlockPos at = force(darkRealm, 4000, 4000);
                place(darkRealm, "feature", "abyssalcraft:darklands_stalagmite", at);
            }
            AbyssalCraft.LOGGER.info("[TERRAINTEST] 硬放结束；扎哈尔神殿自动放置={}", ACLegacyWorldInit.jzaharPlaced);
        });
    }

    private static void registry(MinecraftServer server) {
        var placed = server.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
        String[] ids = {"abyssal_stalagmite", "dreadlands_stalagmite", "darklands_stalagmite",
                "liquid_coralium_lake", "abyssal_stone_lake", "chagaroth_entrance", "jzahar_temple",
                "omothol_building", "omothol_temple", "omothol_tower", "omothol_storage"};
        for (String id : ids) {
            ResourceLocation key = ResourceLocation.fromNamespaceAndPath("abyssalcraft", id);
            AbyssalCraft.LOGGER.info("[TERRAINTEST] placed {} 存在={}", id, placed.containsKey(key));
        }
        var features = server.registryAccess().registryOrThrow(Registries.FEATURE);
        String[] featureIds = {"abyssal_stalagmite", "dreadlands_stalagmite", "liquid_coralium_lake",
                "abyssal_stone_lake"};
        for (String id : featureIds) {
            AbyssalCraft.LOGGER.info("[TERRAINTEST] feature {} 存在={}", id,
                    features.containsKey(ResourceLocation.fromNamespaceAndPath("abyssalcraft", id)));
        }
    }

    /** 群系 features 列表里是否挂上了这些 placed_feature（biome_modifier 生效性）。 */
    private static void wiring(MinecraftServer server) {
        var biomes = server.registryAccess().registryOrThrow(Registries.BIOME);
        var placed = server.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
        check(biomes, placed, "abyssal_wasteland", "abyssal_stalagmite");
        check(biomes, placed, "abyssal_wasteland", "abyssal_stone_lake");
        check(biomes, placed, "abyssal_swamp", "liquid_coralium_lake");
        check(biomes, placed, "dreadlands", "dreadlands_stalagmite");
        check(biomes, placed, "dreadlands", "chagaroth_entrance");
        check(biomes, placed, "darklands_plains", "darklands_stalagmite");
        check(biomes, placed, "darklands_plains", "darklands_gen_shrines");
        check(biomes, placed, "dreadlands", "chagaroth_lair");
        check(biomes, placed, "abyssal_wasteland", "shoggoth_lair");
        check(biomes, placed, "abyssal_wasteland", "graveyard_small");
        check(biomes, placed, "omothol", "shoggoth_lair");
        check(biomes, placed, "omothol", "graveyard_small");
        check(biomes, placed, "omothol", "omothol_temple");
        check(biomes, placed, "purged", "darklands_gen_shrines");
        check(biomes, placed, "coralium_lake", "shoggoth_lair");
    }

    private static void check(net.minecraft.core.Registry<net.minecraft.world.level.biome.Biome> biomes,
                              net.minecraft.core.Registry<PlacedFeature> placed,
                              String biome, String feature) {
        ResourceLocation biomeId = ResourceLocation.fromNamespaceAndPath("abyssalcraft", biome);
        ResourceLocation featureId = ResourceLocation.fromNamespaceAndPath("abyssalcraft", feature);
        var biomeHolder = biomes.getHolder(biomeId);
        if (biomeHolder.isEmpty()) {
            AbyssalCraft.LOGGER.info("[TERRAINTEST] 群系 {} 不存在", biome);
            return;
        }
        boolean found = false;
        for (var step : biomeHolder.get().value().getGenerationSettings().features()) {
            for (Holder<PlacedFeature> holder : step) {
                if (holder.unwrapKey().map(k -> k.location().equals(featureId)).orElse(false)) {
                    found = true;
                }
            }
        }
        AbyssalCraft.LOGGER.info("[TERRAINTEST] {} <- {} 命中={}", biome, feature, found);
    }

    private static BlockPos force(ServerLevel level, int x, int z) {
        int cx = x >> 4;
        int cz = z >> 4;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                level.setChunkForced(cx + dx, cz + dz, true);
            }
        }
        level.getChunk(cx, cz);
        return new BlockPos(x, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z), z);
    }

    private static void place(ServerLevel level, String kind, String id, BlockPos pos) {
        var source = level.getServer().createCommandSourceStack()
                .withLevel(level)
                .withPosition(Vec3.atCenterOf(pos))
                .withPermission(2)
                .withCallback((success, result) -> AbyssalCraft.LOGGER.info(
                        "[TERRAINTEST] 命令反馈 success={} 返回值={}", success, result));
        String cmd = "place " + kind + " " + id + " " + pos.getX() + " " + pos.getY() + " " + pos.getZ();
        try {
            level.getServer().getCommands().performPrefixedCommand(source, cmd);
            AbyssalCraft.LOGGER.info("[TERRAINTEST] {} 已执行 坐标={}", cmd, pos);
        } catch (Exception e) {
            AbyssalCraft.LOGGER.error("[TERRAINTEST] {} 抛异常 {}", cmd, e.toString());
        }
        int hits = 0;
        for (int dx = -12; dx <= 12; dx++) {
            for (int dz = -12; dz <= 12; dz++) {
                for (int dy = -3; dy <= 24; dy++) {
                    BlockPos p = pos.offset(dx, dy, dz);
                    if (level.getBlockState(p).getBlock() == com.shinoow.abyssalcraft.registry.ACBlocks.ABYSSAL_STONE.get()
                            || level.getBlockState(p).getBlock() == com.shinoow.abyssalcraft.registry.ACBlocks.CORALIUM_STONE.get()
                            || level.getBlockState(p).getBlock() == com.shinoow.abyssalcraft.registry.ACBlocks.ELYSIAN_STONE.get()
                            || level.getBlockState(p).getBlock() == com.shinoow.abyssalcraft.registry.ACBlocks.DREADSTONE.get()) {
                        hits++;
                    }
                }
            }
        }
        int air = 0;
        for (int dx = -12; dx <= 12; dx++) {
            for (int dz = -12; dz <= 12; dz++) {
                for (int dy = -12; dy <= -1; dy++) {
                    if (level.getBlockState(pos.offset(dx, dy, dz)).isAir()) {
                        air++;
                    }
                }
            }
        }
        AbyssalCraft.LOGGER.info("[TERRAINTEST] {} 落点石柱方块={} 落点下空气={}", id, hits, air);
    }

    /** 封印锁：放锁 + 真实右键（走 BlockState.useItemOn → BlockSealingLock），数恐惧石砖。 */
    private static void sealingLock(ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos, com.shinoow.abyssalcraft.registry.ACBlocks.SEALING_LOCK.get().defaultBlockState());
        BlockState state = level.getBlockState(pos);
        AbyssalCraft.LOGGER.info("[TERRAINTEST] 封印锁方块={} 类={}", state.getBlock(),
                state.getBlock().getClass().getSimpleName());

        MinecraftServer server = level.getServer();
        ServerPlayer player = server.getPlayerList().getPlayers().get(0);
        player.teleportTo(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 2.5D, 180.0F, 0.0F);
        var key = new net.minecraft.world.item.ItemStack(com.shinoow.abyssalcraft.registry.ACItems.SEALING_KEY.get());
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, key);
        var hit = new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(pos),
                net.minecraft.core.Direction.NORTH, pos, false);
        var result = level.getBlockState(pos).useItemOn(key, level, player,
                net.minecraft.world.InteractionHand.MAIN_HAND, hit);
        AbyssalCraft.LOGGER.info("[TERRAINTEST] 右键结果={} 锁还在={} 钥匙余量={} 创造={}", result,
                !level.getBlockState(pos).isAir(), key.getCount(), player.getAbilities().instabuild);

        int bricks = 0;
        for (int dx = -48; dx <= 48; dx += 2) {
            for (int dz = -96; dz <= 32; dz += 2) {
                for (int dy = -40; dy <= 12; dy += 2) {
                    if (level.getBlockState(pos.offset(dx, dy, dz)).getBlock()
                            == com.shinoow.abyssalcraft.registry.ACBlocks.DREADSTONE_BRICK.get()) {
                        bricks++;
                    }
                }
            }
        }
        AbyssalCraft.LOGGER.info("[TERRAINTEST] 巢穴恐惧石砖采样={}", bricks);
    }

    private static void finish(Minecraft mc) {
        done = true;
        MinecraftServer server = mc.getSingleplayerServer();
        if (server != null) {
            server.execute(() -> {
                ServerLevel wasteland = server.getLevel(ACDimensionIds.ABYSSAL_WASTELAND);
                if (wasteland != null) {
                    count(wasteland, "深渊石笋(荒原 4000,4000)", new BlockPos(4000, 0, 4000), "abyssal_stone");
                    count(wasteland, "深渊石湖(荒原 4040,4000)", new BlockPos(4040, 0, 4000), "abyssal_stone");
                }
                ServerLevel dreadlands = server.getLevel(ACDimensionIds.DREADLANDS);
                if (dreadlands != null) {
                    count(dreadlands, "恐惧石笋(恐惧之地 4000,4000)", new BlockPos(4000, 0, 4000), "elysian");
                }
                AbyssalCraft.LOGGER.info("[TERRAINTEST] DONE");
            });
        }
        new Thread(() -> {
            try {
                Thread.sleep(2500L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().stop());
        }, "terrain-probe-exit").start();
    }

    private static void count(ServerLevel level, String label, BlockPos center, String keyword) {
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,
                center.getX(), center.getZ());
        int hits = 0;
        int airBelow = 0;
        for (int dx = -12; dx <= 12; dx++) {
            for (int dz = -12; dz <= 12; dz++) {
                for (int dy = -20; dy <= 20; dy++) {
                    BlockPos p = new BlockPos(center.getX() + dx, y + dy, center.getZ() + dz);
                    BlockState st = level.getBlockState(p);
                    if (st.isAir() && dy < 0) {
                        airBelow++;
                    }
                    String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(st.getBlock()).toString();
                    if (id.contains(keyword)) {
                        hits++;
                    }
                }
            }
        }
        AbyssalCraft.LOGGER.info("[TERRAINTEST] {} 命中{}={} 地表下空气={}", label, keyword, hits, airBelow);
    }
}
