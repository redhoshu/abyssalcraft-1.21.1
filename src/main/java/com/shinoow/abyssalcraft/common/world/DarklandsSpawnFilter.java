package com.shinoow.abyssalcraft.common.world;

import java.util.Set;

import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.registry.ACEntities;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

/**
 * 黑暗之地群系的“按维度切换刷怪表”。
 *
 * <p>原作 {@code BiomeDarklandsBase} 准备了两份表：{@code aw}（在深渊荒原维度刷）和
 * {@code dl}（在恐惧之地维度刷），靠 {@code getAbyssalWastelandList()} /
 * {@code getDreadlandsList()} 让区块生成器按维度取用。1.21 的刷怪表挂在群系上、拿不到维度，
 * 所以这里把两份表合并进群系 JSON，再用 {@link MobSpawnEvent.PositionCheck} 把“不属于当前维度
 * 那一份”的怪挡掉——效果与按维度换表一致。</p>
 */
public final class DarklandsSpawnFilter {

    /** 只属于 {@code aw} 表（荒原那份）的怪。 */
    private static final Set<EntityType<?>> WASTELAND_ONLY = Set.of(
            EntityType.ZOMBIE,
            EntityType.SKELETON,
            ACEntities.DEPTHS_GHOUL.get(),
            ACEntities.ABYSSAL_ZOMBIE.get(),
            ACEntities.SKELETON_GOLIATH.get());

    /** 只属于 {@code dl} 表（恐惧之地那份）的怪。 */
    private static final Set<EntityType<?>> DREADLANDS_ONLY = Set.of(
            ACEntities.DREAD_SPAWN.get(),
            ACEntities.DREADLING.get(),
            ACEntities.CHAGAROTH_FIST.get(),
            ACEntities.DEMON_PIG.get(),
            ACEntities.DEMON_COW.get(),
            ACEntities.DEMON_CHICKEN.get(),
            ACEntities.DEMON_SHEEP.get(),
            ACEntities.GREATER_DREAD_SPAWN.get(),
            ACEntities.DREADGUARD.get(),
            ACEntities.LESSER_DREADBEAST.get(),
            ACEntities.DREADED_GHOUL.get());

    private DarklandsSpawnFilter() {}

    /** 黑暗之地群系：荒原维度只认 aw 表，恐惧之地维度只认 dl 表。 */
    public static void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        var entity = event.getEntity();
        ResourceLocation biome = entity.level()
                .getBiome(entity.blockPosition())
                .unwrapKey()
                .map(key -> key.location())
                .orElse(null);
        if (biome == null || !biome.getNamespace().equals("abyssalcraft")
                || !biome.getPath().startsWith("darklands_")) {
            return;
        }
        var dimension = entity.level().dimension();
        EntityType<?> type = entity.getType();
        if (dimension.equals(ACDimensionIds.ABYSSAL_WASTELAND) && DREADLANDS_ONLY.contains(type)) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        } else if (dimension.equals(ACDimensionIds.DREADLANDS) && WASTELAND_ONLY.contains(type)) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        } else if (!dimension.equals(ACDimensionIds.ABYSSAL_WASTELAND)
                && !dimension.equals(ACDimensionIds.DREADLANDS)) {
            // 黑暗之地只在这两个维度生成，其他维度（含主世界投影）一律不刷
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }
}
