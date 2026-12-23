package com.shinoow.abyssalcraft.common.world;

import java.util.Set;

import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEntities;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

/**
 * 原作 {@code purgeMobSpawns} 的等价实现。
 *
 * <p>原作在 {@code WorldHandler#loadComplete} 里对流经 {@code IControlledSpawnList} 的群系
 * （即全部本源维度群系）调用 {@code setMobSpawns()} 清空怪物刷怪表，随后
 * {@code EntityHandler#loadComplete} 只把三种修格斯重新注册回去。1.21 的刷怪表是数据驱动的，
 * 运行期不好原地清空，因此在 {@link MobSpawnEvent.PositionCheck} 阶段把“本源维度群系里的
 * 非修格斯怪物”直接判为位置检查失败，等价于刷怪表里没有它。</p>
 */
public final class PurgeSpawnControl {

    /** 原作 {@code IControlledSpawnList} 覆盖的本源维度群系。 */
    private static final Set<ResourceLocation> CONTROLLED_BIOMES = Set.of(
            ResourceLocation.parse("abyssalcraft:abyssal_wasteland"),
            ResourceLocation.parse("abyssalcraft:abyssal_desert"),
            ResourceLocation.parse("abyssalcraft:abyssal_plateau"),
            ResourceLocation.parse("abyssalcraft:abyssal_swamp"),
            ResourceLocation.parse("abyssalcraft:coralium_lake"),
            ResourceLocation.parse("abyssalcraft:darklands_plains"),
            ResourceLocation.parse("abyssalcraft:darklands_forest"),
            ResourceLocation.parse("abyssalcraft:darklands_hills"),
            ResourceLocation.parse("abyssalcraft:darklands_mountains"),
            ResourceLocation.parse("abyssalcraft:dreadlands"),
            ResourceLocation.parse("abyssalcraft:cor_swamp"),
            ResourceLocation.parse("abyssalcraft:omothol"),
            ResourceLocation.parse("abyssalcraft:dark_realm"),
            ResourceLocation.parse("abyssalcraft:purged"));

    private PurgeSpawnControl() {}

    /** 净化刷怪模式：本源维度群系只允许三种修格斯生成。 */
    public static void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (!ACConfig.purgeMobSpawns()) {
            return;
        }
        EntityType<?> type = event.getEntity().getType();
        if (type.getCategory() != MobCategory.MONSTER) {
            return;
        }
        if (type == ACEntities.LESSER_SHOGGOTH.get() || type == ACEntities.SHOGGOTH.get()
                || type == ACEntities.GREATER_SHOGGOTH.get()) {
            return;
        }
        ResourceLocation biome = event.getEntity().level()
                .getBiome(event.getEntity().blockPosition())
                .unwrapKey()
                .map(key -> key.location())
                .orElse(null);
        if (biome != null && CONTROLLED_BIOMES.contains(biome)) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }
}
