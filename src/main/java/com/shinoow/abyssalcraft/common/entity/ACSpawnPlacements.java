package com.shinoow.abyssalcraft.common.entity;

import com.shinoow.abyssalcraft.registry.ACEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * 深渊生物的刷怪放置规则：陆生怪物按原版怪物规则，珊瑚鱿鱼只在水里刷。
 */
public final class ACSpawnPlacements {

    private ACSpawnPlacements() {
    }

    public static void register(RegisterSpawnPlacementsEvent event) {
        monster(event, ACEntities.GHOUL);
        monster(event, ACEntities.DEPTHS_GHOUL);
        monster(event, ACEntities.DREADED_GHOUL);
        monster(event, ACEntities.OMOTHOL_GHOUL);
        monster(event, ACEntities.SHADOW_GHOUL);
        monster(event, ACEntities.ABYSSAL_ZOMBIE);
        monster(event, ACEntities.SHADOW_CREATURE);
        monster(event, ACEntities.SHADOW_MONSTER);
        monster(event, ACEntities.SHADOW_BEAST);
        monster(event, ACEntities.SHUB_OFFSPRING);
        monster(event, ACEntities.SKELETON_GOLIATH);
        monster(event, ACEntities.DREADLING);
        monster(event, ACEntities.DREAD_SPAWN);
        monster(event, ACEntities.GREATER_DREAD_SPAWN);
        monster(event, ACEntities.LESSER_DREADBEAST);
        monster(event, ACEntities.DREADGUARD);
        monster(event, ACEntities.SHOGGOTH);
        monster(event, ACEntities.LESSER_SHOGGOTH);
        monster(event, ACEntities.GREATER_SHOGGOTH);
        monster(event, ACEntities.GATEKEEPER_MINION);
        monster(event, ACEntities.DRAGON_MINION);
        monster(event, ACEntities.REMNANT);
        // 反物质系 / 恐惧恶魔兽 / 奥穆索邪兽：原作都靠普通刷怪规则刷出
        monster(event, ACEntities.ANTI_ZOMBIE);
        monster(event, ACEntities.ANTI_ABYSSAL_ZOMBIE);
        monster(event, ACEntities.ANTI_SKELETON);
        monster(event, ACEntities.ANTI_SPIDER);
        monster(event, ACEntities.ANTI_CREEPER);
        monster(event, ACEntities.ANTI_PLAYER);
        monster(event, ACEntities.ANTI_GHOUL);
        monster(event, ACEntities.DEMON_CHICKEN);
        monster(event, ACEntities.DEMON_COW);
        monster(event, ACEntities.DEMON_PIG);
        monster(event, ACEntities.DEMON_SHEEP);
        monster(event, ACEntities.EVIL_CHICKEN);
        monster(event, ACEntities.EVIL_COW);
        monster(event, ACEntities.EVIL_PIG);
        monster(event, ACEntities.EVIL_SHEEP);
        monster(event, ACEntities.CHAGAROTH_SPAWN);
        monster(event, ACEntities.CHAGAROTH_FIST);
        // 反物质动物走“动物”规则，反蝙蝠走“蝙蝠”规则（与原版同类一致）
        animal(event, ACEntities.ANTI_CHICKEN);
        animal(event, ACEntities.ANTI_COW);
        animal(event, ACEntities.ANTI_PIG);
        event.register(ACEntities.ANTI_BAT.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> net.minecraft.world.entity.ambient.Bat.checkBatSpawnRules(
                        (EntityType<net.minecraft.world.entity.ambient.Bat>) (EntityType<?>) type,
                        level, reason, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);

        event.register(ACEntities.CORALIUM_SQUID.get(), SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getBlockState(pos).is(Blocks.WATER)
                        && level.getBlockState(pos.above()).is(Blocks.WATER),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static <T extends Mob> void monster(RegisterSpawnPlacementsEvent event,
                                                DeferredHolder<EntityType<?>, EntityType<T>> holder) {
        event.register(holder.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> Mob.checkMobSpawnRules(type, level, reason, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    /** 动物规则：原版 {@code Animal.checkAnimalSpawnRules}（草方块/亮度门槛与原版同类一致）。 */
    private static <T extends net.minecraft.world.entity.animal.Animal> void animal(
            RegisterSpawnPlacementsEvent event, DeferredHolder<EntityType<?>, EntityType<T>> holder) {
        event.register(holder.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> net.minecraft.world.entity.animal.Animal.checkAnimalSpawnRules(
                        type, level, reason, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
