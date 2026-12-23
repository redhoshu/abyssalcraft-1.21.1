package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.config.ACConfig;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 26 批自检：配置驱动的刷怪权重（{@code -Pspawnweightprobe=true}）。
 *
 * <p>原作 {@code EntityHandler} 用 {@code evilAnimalSpawnWeight} / {@code demonAnimalSpawnWeight} /
 * {@code darkOffspringSpawnWeight} 注册刷怪（黑暗森林的黑暗子嗣权重 ×2）。本仓此前这些实体
 * **根本没有任何刷怪入口**，配置项也只有字段没人读。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class SpawnWeightProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.spawnweightprobe");

    private static int pass;
    private static int fail;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        var biomes = event.getServer().registryAccess().registryOrThrow(Registries.BIOME);

        check("config_evil_weight_15", ACConfig.evilAnimalSpawnWeight() == 15);
        check("config_demon_weight_15", ACConfig.demonAnimalSpawnWeight() == 15);
        check("config_offspring_weight_5", ACConfig.darkOffspringSpawnWeight() == 5);

        check("plains_no_demon", weightOf(biomes, "minecraft:plains", "abyssalcraft:demon_pig") == -1);
        check("nether_no_evil", weightOf(biomes, "minecraft:nether_wastes", "abyssalcraft:evil_pig") == -1);
        check("taiga_no_offspring", weightOf(biomes, "minecraft:taiga", "abyssalcraft:shub_offspring") == -1);
        check("plains_no_offspring", weightOf(biomes, "minecraft:plains", "abyssalcraft:shub_offspring") == -1);        check("plains_evil_pig_15", weightOf(biomes, "minecraft:plains", "abyssalcraft:evil_pig") == 15);
        check("plains_evil_cow_15", weightOf(biomes, "minecraft:plains", "abyssalcraft:evil_cow") == 15);
        check("plains_evil_chicken_15", weightOf(biomes, "minecraft:plains", "abyssalcraft:evil_chicken") == 15);
        check("plains_evil_sheep_15", weightOf(biomes, "minecraft:plains", "abyssalcraft:evil_sheep") == 15);

        check("nether_demon_pig_15", weightOf(biomes, "minecraft:nether_wastes", "abyssalcraft:demon_pig") == 15);
        check("nether_demon_cow_15", weightOf(biomes, "minecraft:nether_wastes", "abyssalcraft:demon_cow") == 15);
        check("nether_demon_chicken_15", weightOf(biomes, "minecraft:nether_wastes", "abyssalcraft:demon_chicken") == 15);
        check("nether_demon_sheep_15", weightOf(biomes, "minecraft:nether_wastes", "abyssalcraft:demon_sheep") == 15);

        var fh = biomes.getHolder(ResourceKey.create(Registries.BIOME, ResourceLocation.parse("minecraft:forest")));
        if (fh.isPresent()) {
            for (MobSpawnSettings.SpawnerData d : fh.get().value().getMobSettings().getMobs(MobCategory.MONSTER).unwrap()) {
                log("forest monster: " + EntityType.getKey(d.type) + " w=" + d.getWeight().asInt());
            }
        }        int forestW = weightOf(biomes, "minecraft:forest", "abyssalcraft:shub_offspring");
        check("forest_offspring_5", forestW == 5);
        check("dark_forest_offspring_10", weightOf(biomes, "minecraft:dark_forest", "abyssalcraft:shub_offspring") == 10);
        check("darklands_forest_offspring_10",
                weightOf(biomes, "abyssalcraft:darklands_forest", "abyssalcraft:shub_offspring") == 10);

        log("===== 汇总 PASS=" + pass + " FAIL=" + fail + " =====");
        event.getServer().halt(false);
    }

    private static int weightOf(net.minecraft.core.Registry<Biome> biomes, String biomeId, String entityId) {
        ResourceLocation loc = ResourceLocation.parse(biomeId);
        var holderOpt = biomes.getHolder(ResourceKey.create(Registries.BIOME, loc));
        if (holderOpt.isEmpty()) {
            log("群系不存在: " + biomeId);
            return -1;
        }
        Holder<Biome> holder = holderOpt.get();
        for (MobSpawnSettings.SpawnerData data : holder.value().getMobSettings().getMobs(MobCategory.MONSTER).unwrap()) {
            ResourceLocation id = EntityType.getKey(data.type);
            if (id.toString().equals(entityId)) {
                return data.getWeight().asInt();
            }
        }
        return -1;
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            pass++;
            log("[PASS] " + name);
        } else {
            fail++;
            log("[FAIL] " + name);
        }
    }

    private static void log(String msg) {
        AbyssalCraft.LOGGER.info("[SPAWN] {}", msg);
    }

    private SpawnWeightProbe() {}
}
