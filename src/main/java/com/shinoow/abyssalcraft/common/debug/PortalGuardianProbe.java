package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.misc.EntityPortal;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEntities;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 27 批自检：传送门守卫刷怪 + 修格斯坑配置概率 + 若干配置访问器（{@code -Pportalprobe=true}）。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class PortalGuardianProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.portalprobe");

    private static int pass;
    private static int fail;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        var access = event.getServer().registryAccess();

        // 配置默认值
        check("config_portal_near_player", ACConfig.portalSpawnsNearPlayer());
        check("config_lair_rate_35", ACConfig.shoggothLairSpawnRate() == 35);
        check("config_lair_rate_rivers_30", ACConfig.shoggothLairSpawnRateRivers() == 30);
        check("config_knowledge_sync_60", ACConfig.knowledgeSyncDelay() == 60);
        check("config_vanilla_handling", ACConfig.vanillaHandling());

        // 维度 → 门口守卫（原作 DimensionData#getMob）
        check("guardian_wasteland_zombie",
                EntityPortal.guardianFor(ACDimensionIds.ABYSSAL_WASTELAND) == ACEntities.ABYSSAL_ZOMBIE.get());
        check("guardian_dreadlands_dreadling",
                EntityPortal.guardianFor(ACDimensionIds.DREADLANDS) == ACEntities.DREADLING.get());
        check("guardian_omothol_minion",
                EntityPortal.guardianFor(ACDimensionIds.OMOTHOL) == ACEntities.GATEKEEPER_MINION.get());
        check("guardian_dark_realm_shadow",
                EntityPortal.guardianFor(ACDimensionIds.DARK_REALM) == ACEntities.SHADOW_MONSTER.get());
        check("guardian_nether_piglin", EntityPortal.guardianFor(Level.NETHER) == EntityType.ZOMBIFIED_PIGLIN);
        check("guardian_overworld_none", EntityPortal.guardianFor(Level.OVERWORLD) == null);
        check("guardian_end_none", EntityPortal.guardianFor(Level.END) == null);

        // 修格斯坑：两个主世界 placed_feature 已不再带 rarity_filter（概率改由配置掷骰）
        check("swamp_lair_no_rarity_filter", !hasRarityFilter(access, "abyssalcraft:overworld_shoggoth_lair_swamp"));
        check("river_lair_no_rarity_filter", !hasRarityFilter(access, "abyssalcraft:overworld_shoggoth_lair_river"));

        // 沼泽标签确实能解析到群系（概率闸按它判断）
        var swampTag = TagKey.create(Registries.BIOME,
                ResourceLocation.fromNamespaceAndPath("abyssalcraft", "shoggoth_lair_swamps"));
        int swampBiomes = access.registryOrThrow(Registries.BIOME).getTag(swampTag).map(set -> set.size()).orElse(0);
        check("swamp_tag_resolves(" + swampBiomes + ")", swampBiomes > 0);

        log("===== 汇总 PASS=" + pass + " FAIL=" + fail + " =====");
        event.getServer().halt(false);
    }

    private static boolean hasRarityFilter(net.minecraft.core.RegistryAccess access, String placedId) {
        var placedRegistry = access.registryOrThrow(Registries.PLACED_FEATURE);
        var key = ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.parse(placedId));
        var holder = placedRegistry.getHolder(key);
        if (holder.isEmpty()) {
            log("找不到 placed_feature: " + placedId);
            return true;
        }
        return holder.get().value().placement().stream().anyMatch(m -> m instanceof RarityFilter);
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
        AbyssalCraft.LOGGER.info("[PORTAL] {}", msg);
    }

    private PortalGuardianProbe() {}
}
