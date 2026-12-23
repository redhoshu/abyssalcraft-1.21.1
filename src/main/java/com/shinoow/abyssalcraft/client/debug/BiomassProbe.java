package com.shinoow.abyssalcraft.client.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.blockentity.ShoggothBiomassBlockEntity;
import com.shinoow.abyssalcraft.common.entity.shoggoth.EntityLesserShoggoth;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 开发期修格斯生物质探针（{@code -Dabyssalcraft.biomassprobe=true}）。
 * <p>
 * 判定三件事：①生物质方块真的带方块实体并按 400 tick 周期召唤修格斯；②召唤满 5 只后
 * 本体变成独石柱（原作行为）；③主世界修格斯洞穴特征能放出来、且
 * {@code #abyssalcraft:shoggoth_lair_swamps} 标签确实解析到沼泽群系。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.CLIENT)
public final class BiomassProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.biomassprobe");

    private static int ticks = -1;
    private static boolean done;
    private static BlockPos origin = BlockPos.ZERO;
    private static BlockPos lairPos = BlockPos.ZERO;
    private static ServerLevel probeLevel;

    private BiomassProbe() {}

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
        } else if (ticks == 80) {
            sample(mc, "基线");
        } else if (ticks == 2400) {
            finish(mc);
        }
    }

    private static void setup(Minecraft mc) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            done = true;
            mc.stop();
            return;
        }
        server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            probeLevel = player.serverLevel();
            server.setDifficulty(Difficulty.NORMAL, true);
            probeLevel.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(true, server);
            origin = player.blockPosition().offset(0, 0, 5);
            lairPos = origin.offset(-30, 0, 0);
            int cx = origin.getX() >> 4;
            int cz = origin.getZ() >> 4;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    probeLevel.setChunkForced(cx + dx, cz + dz, true);
                }
            }
            // 清出一块平地：底部石头，上面空气
            for (int dx = -6; dx <= 6; dx++) {
                for (int dz = -6; dz <= 6; dz++) {
                    for (int dy = -1; dy <= 6; dy++) {
                        BlockPos p = origin.offset(dx, dy, dz);
                        probeLevel.setBlockAndUpdate(p, dy == -1 ? Blocks.STONE.defaultBlockState()
                                : Blocks.AIR.defaultBlockState());
                    }
                }
            }
            probeLevel.setBlockAndUpdate(origin, ACBlocks.SHOGGOTH_BIOMASS.get().defaultBlockState());
            if (probeLevel.getBlockEntity(origin) instanceof ShoggothBiomassBlockEntity biomass) {
                biomass.setCooldown(0);
                AbyssalCraft.LOGGER.info("[BIOMASSTEST] 生物质已放置 {} 冷却归零", origin);
            } else {
                AbyssalCraft.LOGGER.error("[BIOMASSTEST] 方块实体缺失，生物质不会召唤");
            }
            placeFeature("abyssalcraft:shoggoth_lair", lairPos);
            logWorldgenWiring();
        });
    }

    private static void placeFeature(String id, BlockPos pos) {
        var source = probeLevel.getServer().createCommandSourceStack()
                .withLevel(probeLevel)
                .withPosition(Vec3.atCenterOf(pos))
                .withPermission(2)
                .withSuppressedOutput();
        String cmd = "place feature " + id + " " + pos.getX() + " " + pos.getY() + " " + pos.getZ();
        try {
            probeLevel.getServer().getCommands().performPrefixedCommand(source, cmd);
            AbyssalCraft.LOGGER.info("[BIOMASSTEST] 执行 {}", cmd);
        } catch (Exception e) {
            AbyssalCraft.LOGGER.error("[BIOMASSTEST] {} 抛异常 {}", cmd, e.toString());
        }
    }

    /** 核对主世界接线：placed_feature 是否注册、沼泽标签是否解析到群系。 */
    private static void logWorldgenWiring() {
        var placed = probeLevel.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
        String[] ids = {"overworld_shrine_circular", "overworld_shrine_dark", "overworld_ritual_grounds",
                "overworld_shoggoth_lair_swamp", "overworld_shoggoth_lair_river", "graveyard_small"};
        for (String id : ids) {
            boolean present = placed.containsKey(ResourceLocation.fromNamespaceAndPath("abyssalcraft", id));
            AbyssalCraft.LOGGER.info("[BIOMASSTEST] placed_feature {} 存在={}", id, present);
        }
        TagKey<Biome> swamps = TagKey.create(Registries.BIOME,
                ResourceLocation.fromNamespaceAndPath("abyssalcraft", "shoggoth_lair_swamps"));
        TagKey<Biome> rivers = TagKey.create(Registries.BIOME,
                ResourceLocation.fromNamespaceAndPath("abyssalcraft", "shoggoth_lair_rivers"));
        var biomes = probeLevel.registryAccess().registryOrThrow(Registries.BIOME);
        AbyssalCraft.LOGGER.info("[BIOMASSTEST] 沼泽标签群系数={} 河流标签群系数={}",
                biomes.getTag(swamps).map(h -> h.size()).orElse(-1),
                biomes.getTag(rivers).map(h -> h.size()).orElse(-1));
    }

    private static void sample(Minecraft mc, String label) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            return;
        }
        server.execute(() -> {
            int count = probeLevel.getEntitiesOfClass(EntityLesserShoggoth.class,
                    new AABB(origin).inflate(16.0D)).size();
            BlockState state = probeLevel.getBlockState(origin);
            int cd = probeLevel.getBlockEntity(origin) instanceof ShoggothBiomassBlockEntity b ? b.getCooldown() : -1;
            AbyssalCraft.LOGGER.info("[BIOMASSTEST] {} 小型修格斯={} 方块={} 冷却={}", label, count,
                    state.getBlock().builtInRegistryHolder().key().location(), cd);
        });
    }

    private static void finish(Minecraft mc) {
        done = true;
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            mc.stop();
            return;
        }
        server.execute(() -> {
            List<EntityLesserShoggoth> mobs = probeLevel.getEntitiesOfClass(EntityLesserShoggoth.class,
                    new AABB(origin).inflate(16.0D));
            BlockState state = probeLevel.getBlockState(origin);
            int cd = probeLevel.getBlockEntity(origin) instanceof ShoggothBiomassBlockEntity b ? b.getCooldown() : -1;
            AbyssalCraft.LOGGER.info("[BIOMASSTEST] 终检 小型修格斯={} 生物质方块={} 冷却={}", mobs.size(),
                    state.getBlock().builtInRegistryHolder().key().location(), cd);
            int monolith = 0;
            int biomassBlocks = 0;
            for (int dx = -20; dx <= 20; dx++) {
                for (int dz = -20; dz <= 20; dz++) {
                    for (int dy = -14; dy <= 8; dy++) {
                        Block block = probeLevel.getBlockState(lairPos.offset(dx, dy, dz)).getBlock();
                        if (block == ACBlocks.MONOLITHSTONE.get()) {
                            monolith++;
                        } else if (block == ACBlocks.SHOGGOTH_BIOMASS.get()) {
                            biomassBlocks++;
                        }
                    }
                }
            }
            AbyssalCraft.LOGGER.info("[BIOMASSTEST] 巢穴硬放 独石={} 生物质方块={}", monolith, biomassBlocks);
            AbyssalCraft.LOGGER.info("[BIOMASSTEST] DONE");
        });
        new Thread(() -> {
            try {
                Thread.sleep(2500L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().stop());
        }, "biomass-probe-exit").start();
    }
}
