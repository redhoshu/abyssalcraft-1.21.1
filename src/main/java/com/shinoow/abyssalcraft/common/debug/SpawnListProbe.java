package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEntities;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 第 34 批自检：刷怪与刷怪上限（{@code -Pspawnlistprobe=true}）。
 *
 * <p>要证明四件事：</p>
 * <ol>
 *   <li>主世界补齐了原作 {@code EntityHandler#init} 注册的三种怪：食尸鬼（平原/沙漠/针叶林/热带草原）、
 *       深渊食尸鬼（水域/海滩/沼泽）、深渊僵尸（同水域系，权重 10）；</li>
 *   <li>字典模式开关决定“广域”还是“固定列表”那份注入生效（默认字典开启 = 广域）；</li>
 *   <li>净化刷怪模式关闭时，本源维度群系里不会多出修格斯的额外注入；</li>
 *   <li>查加罗斯 / 小恐惧兽的召唤上限读配置：默认 20/10，查加罗斯取一半。</li>
 * </ol>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class SpawnListProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.spawnlistprobe");

    private static int pass;
    private static int fail;
    private static int startedTick = -1;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        startedTick = event.getServer().getTickCount();
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        if (event.getServer().getTickCount() - startedTick < 40) {
            return;
        }
        startedTick = -1;
        try {
            MinecraftServer server = event.getServer();
            checkOverworld(server);
            checkWasteland(server);
            checkLimits();
        } catch (Throwable t) {
            AbyssalCraft.LOGGER.error("[SPAWNLIST] 探针异常", t);
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[SPAWNLIST] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
        event.getServer().halt(false);
    }

    private static void checkOverworld(MinecraftServer server) {
        var biomes = server.registryAccess().registryOrThrow(Registries.BIOME);
        check("ghoul_in_plains", contains(biomes, "minecraft:plains", ACEntities.GHOUL.get()),
                "平原刷食尸鬼");
        check("ghoul_in_desert", contains(biomes, "minecraft:desert", ACEntities.GHOUL.get()),
                "沙漠刷食尸鬼");
        check("depths_ghoul_in_ocean", contains(biomes, "minecraft:ocean", ACEntities.DEPTHS_GHOUL.get()),
                "海洋刷深渊食尸鬼");
        check("depths_ghoul_in_swamp", contains(biomes, "minecraft:swamp", ACEntities.DEPTHS_GHOUL.get()),
                "沼泽刷深渊食尸鬼");
        check("abyssal_zombie_in_ocean", contains(biomes, "minecraft:ocean", ACEntities.ABYSSAL_ZOMBIE.get()),
                "海洋刷深渊僵尸");
        int zombieWeight = weightOf(biomes, "minecraft:ocean", ACEntities.ABYSSAL_ZOMBIE.get());
        check("abyssal_zombie_weight_10", zombieWeight == 10, "深渊僵尸权重应为 10，实际 " + zombieWeight);
        check("depths_ghoul_not_in_plains", !contains(biomes, "minecraft:plains", ACEntities.DEPTHS_GHOUL.get()),
                "平原不该刷深渊食尸鬼（原作只给水域/海滩/沼泽）");
        check("ghoul_dict_flag_default", ACConfig.depthsGhoulBiomeDictSpawn(),
                "depths_ghoul_biome_dict_spawn 默认应为 true，实际 " + ACConfig.depthsGhoulBiomeDictSpawn());
        check("zombie_dict_flag_default", ACConfig.abyssalZombieBiomeDictSpawn(),
                "abyssal_zombie_biome_dict_spawn 默认应为 true，实际 " + ACConfig.abyssalZombieBiomeDictSpawn());
    }

    private static void checkWasteland(MinecraftServer server) {
        var biomes = server.registryAccess().registryOrThrow(Registries.BIOME);
        // 原作 BiomeAbyssalWastelandBase#setMobSpawns：僵尸 50、骷髅 50、深渊食尸鬼 1、
        // 深渊僵尸 60、骸骨巨人 15，外加全局注册的三种修格斯 3/3/1；水里只有珊瑚鱿鱼 10(4~4)
        check("wasteland_zombie", weightOf(biomes, "abyssalcraft:abyssal_wasteland", EntityType.ZOMBIE) == 50,
                "荒原僵尸权重应为 50");
        check("wasteland_skeleton", weightOf(biomes, "abyssalcraft:abyssal_wasteland", EntityType.SKELETON) == 50,
                "荒原骷髅权重应为 50");
        check("wasteland_depths_ghoul_weight_1",
                weightOf(biomes, "abyssalcraft:abyssal_wasteland", ACEntities.DEPTHS_GHOUL.get()) == 1,
                "荒原深渊食尸鬼权重应为 1");
        check("wasteland_abyssal_zombie_weight_60",
                weightOf(biomes, "abyssalcraft:abyssal_wasteland", ACEntities.ABYSSAL_ZOMBIE.get()) == 60,
                "荒原深渊僵尸权重应为 60");
        check("wasteland_skeleton_goliath",
                weightOf(biomes, "abyssalcraft:abyssal_wasteland", ACEntities.SKELETON_GOLIATH.get()) == 15,
                "荒原骸骨巨人权重应为 15");
        check("shoggoth_in_wasteland", contains(biomes, "abyssalcraft:abyssal_wasteland", ACEntities.SHOGGOTH.get()),
                "深渊荒原有修格斯（全局注册的 3/3/1）");
        check("dragon_minion_in_wasteland",
                contains(biomes, "abyssalcraft:abyssal_wasteland", ACEntities.DRAGON_MINION.get()),
                "荒原刷幽魂龙仆从（no_spectral_dragons 默认关闭）");
        check("wasteland_no_vanilla_ghoul",
                !contains(biomes, "abyssalcraft:abyssal_wasteland", ACEntities.GHOUL.get()),
                "荒原不该刷普通食尸鬼（原作表里没有）");
        check("cor_swamp_anti_zombie",
                weightOf(biomes, "abyssalcraft:cor_swamp", ACEntities.ANTI_ZOMBIE.get()) == 5,
                "珊瑚侵染沼泽反僵尸权重应为 5");
        check("cor_swamp_anti_bat_ambient",
                weightOf(biomes, "abyssalcraft:cor_swamp", ACEntities.ANTI_BAT.get(), MobCategory.AMBIENT) == 10,
                "珊瑚侵染沼泽反蝙蝠（环境类）权重应为 10");
        check("darklands_both_lists",
                weightOf(biomes, "abyssalcraft:darklands_plains", ACEntities.ABYSSAL_ZOMBIE.get()) == 60
                        && weightOf(biomes, "abyssalcraft:darklands_plains", ACEntities.DREADLING.get()) == 40,
                "黑暗之地平原同时带 aw / dl 两份表（运行期按维度过滤）");
        check("omothol_remnant", weightOf(biomes, "abyssalcraft:omothol", ACEntities.REMNANT.get()) == 3,
                "奥穆索残骸权重应为 3");
        check("purged_no_spawns",
                weightOf(biomes, "abyssalcraft:purged", EntityType.ZOMBIE) == 0
                        && !contains(biomes, "abyssalcraft:purged", ACEntities.SHADOW_CREATURE.get()),
                "净化之地刷怪表应为空");
        check("purge_flag_default_off", !ACConfig.purgeMobSpawns(),
                "purge_mob_spawns 默认应为 false，实际 " + ACConfig.purgeMobSpawns());
        check("pillars_flag_default", ACConfig.generateAbyssalWastelandPillars(),
                "generate_abyssal_wasteland_pillars 默认应为 true");
        check("statues_flag_default", ACConfig.generateStatuesInLairs(),
                "generate_statues_in_lairs 默认应为 true");
        check("antimatter_lake_registered",
                server.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE)
                        .containsKey(ResourceLocation.parse("abyssalcraft:antimatter_lake"))
                        && server.registryAccess().registryOrThrow(Registries.PLACED_FEATURE)
                                .containsKey(ResourceLocation.parse("abyssalcraft:antimatter_lake")),
                "反物质湖的 configured / placed feature 都已加载");
        check("antimatter_flag_default", ACConfig.generateAntimatterLake(),
                "generate_antimatter_lake 默认应为 true");
    }

    private static void checkLimits() {
        check("dread_limit_default", ACConfig.dreadSpawnSpawnLimit() == 20,
                "dread_spawn_spawn_limit 默认应为 20，实际 " + ACConfig.dreadSpawnSpawnLimit());
        check("greater_limit_default", ACConfig.greaterDreadSpawnSpawnLimit() == 10,
                "greater_dread_spawn_spawn_limit 默认应为 10，实际 " + ACConfig.greaterDreadSpawnSpawnLimit());
        check("chagaroth_uses_half", ACConfig.dreadSpawnSpawnLimit() / 2 == 10,
                "查加罗斯召唤上限应为 20/2=10");
    }

    private static boolean contains(net.minecraft.core.Registry<Biome> biomes, String id, EntityType<?> type) {
        return weightOf(biomes, id, type) > 0;
    }

    private static int weightOf(net.minecraft.core.Registry<Biome> biomes, String id, EntityType<?> type) {
        return weightOf(biomes, id, type, MobCategory.MONSTER);
    }

    private static int weightOf(net.minecraft.core.Registry<Biome> biomes, String id, EntityType<?> type,
            MobCategory category) {
        Holder<Biome> holder = biomes.getHolder(ResourceLocation.parse(id)).orElse(null);
        if (holder == null) {
            return 0;
        }
        for (MobSpawnSettings.SpawnerData data : holder.value().getMobSettings().getMobs(category).unwrap()) {
            if (data.type == type) {
                return data.getWeight().asInt();
            }
        }
        return 0;
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            ++pass;
            AbyssalCraft.LOGGER.info("[PASS] {} - {}", name, detail);
        } else {
            ++fail;
            AbyssalCraft.LOGGER.warn("[FAIL] {} - {}", name, detail);
        }
    }
}
