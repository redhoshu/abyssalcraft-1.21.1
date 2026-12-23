package com.shinoow.abyssalcraft.common.effect;

import java.util.List;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.entity.IDreadEntity;
import com.shinoow.abyssalcraft.common.armor.ACArmorHooks;
import com.shinoow.abyssalcraft.common.damage.ACDamageTypes;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityGhoulBase;
import com.shinoow.abyssalcraft.common.knowledge.PlayerKnowledge;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACDataAttachments;
import com.shinoow.abyssalcraft.registry.ACEffects;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.api.knowledge.UnlockType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.phys.AABB;

/**
 * 恐惧瘟疫全行为，1:1 对应原作 {@code PotionEffectUtil#applyDreadEffect}。
 *
 * <p>原作这个方法每 tick 跑一次，里面按 {@code ticksExisted % 100 / 200 / 25} 分档处理：
 * <ol>
 *   <li>每 100 tick、70% 概率：把瘟疫传给身边 3 格内的活体（对方已有高级瘟疫 → 直接升到 I 级）；</li>
 *   <li>每 100 tick：等级 &gt; 0（或硬核模式）时把脚下 3×3 的群系刷成恐惧之地，
 *       受 {@code no_dreadlands_spread} 开关控制，黑暗领域/奥莫索维度里不刷；</li>
 *   <li>每 200 tick：给玩家解锁死灵之书里的「恐惧瘟疫」知识页；</li>
 *   <li>每 tick：恐惧生物与戴抗性头盔的免伤，其余按 {@code (ticksExisted % 25) >> 等级} 打 1 点恐惧伤害，
 *       玩家额外按 {@code 0.025 × (等级 + 2)} 掉饱食度；</li>
 *   <li>死亡瞬间：按生物种类变成恐惧造物（僵尸→恐惧仆从、猪→恶魔猪、玩家原地刷一只恐惧仆从……）。</li>
 * </ol>
 */
public final class DreadPlagueLogic {

    /** 恐惧之地群系标签（本仓只有统一 {@code dreadlands} 一张，标签里可继续扩）。 */
    private static final TagKey<Biome> DREADLANDS_TAG =
            TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "dreadlands"));

    /** 原地转化映射里用到的原版/本仓实体 id。 */
    private static final String[] DREADLING_SOURCES = {
            "minecraft:zombie", "minecraft:skeleton",
            "abyssalcraft:abyssal_zombie", "abyssalcraft:anti_zombie",
            "abyssalcraft:anti_abyssal_zombie", "abyssalcraft:anti_skeleton",
            "abyssalcraft:anti_player"
    };

    /** 主入口：每 tick 由 {@code ACEffects.PlagueEffect} 调用。 */
    public static void tick(LivingEntity entity, int amplifier) {
        Level level = entity.level();
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        // ---- 1. 活体传播：每 100 tick，70% 概率
        if (entity.tickCount % 100 == 0
                && entity.getRandom().nextFloat() > 0.3F
                && !isPurged(level, entity.blockPosition())) {
            spreadToNearby(entity, amplifier);
        }

        // ---- 2. 恐惧之地扩散：每 100 tick，等级 > 0 或硬核模式
        if (!ACConfig.noDreadlandsSpread()
                && (amplifier > 0 || ACConfig.hardcore())
                && entity.tickCount % 100 == 0
                && level.dimension() != ACDimensionIds.DARK_REALM
                && level.dimension() != ACDimensionIds.OMOTHOL) {
            spreadBiome(serverLevel, entity.blockPosition());
        }

        // ---- 3. 玩家解锁「恐惧瘟疫」知识
        if (entity instanceof ServerPlayer player && entity.tickCount % 200 == 0) {
            PlayerKnowledge knowledge = player.getData(ACDataAttachments.KNOWLEDGE);
            if (knowledge.trigger(UnlockType.MISC, "dread_plague")) {
                knowledge.sync(player);
            }
        }

        // ---- 4. 免疫与跳伤
        if (entity instanceof IDreadEntity) {
            return;
        }
        if (ACArmorHooks.resistsDread(entity)) {
            return;
        }
        int shift = Math.min(amplifier, 20);
        if (((entity.tickCount % 25) >> shift) == 0) {
            entity.hurt(ACDamageTypes.dread(level), 1.0F);
        }
        if (entity instanceof Player player) {
            player.causeFoodExhaustion(0.025F * (amplifier + 2));
        }

        // ---- 5. 死亡瞬间的转化
        if (entity.isDeadOrDying() && entity.deathTime == 0
                && entity.getRandom().nextBoolean()
                && !isPurged(level, entity.blockPosition())) {
            convertOnDeath(serverLevel, entity);
        }
    }

    // ------------------------------------------------------------------ 1. 传播

    private static void spreadToNearby(LivingEntity source, int amplifier) {
        Level level = source.level();
        MobEffectInstance own = source.getEffect(ACEffects.DREAD_PLAGUE);
        if (own == null) {
            return;
        }
        AABB box = source.getBoundingBox().inflate(3.0D, 3.0D, 3.0D);
        List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class, box);
        for (LivingEntity target : nearby) {
            if (target == source) {
                continue;
            }
            if (!target.getRandom().nextBoolean()) {
                continue;
            }
            MobEffectInstance existing = target.getEffect(ACEffects.DREAD_PLAGUE);
            int newAmplifier;
            if (existing != null && existing.getAmplifier() > 0) {
                newAmplifier = 1;
            } else {
                newAmplifier = (existing != null && source.getRandom().nextInt(10) == 0) ? 1 : 0;
            }
            target.addEffect(new MobEffectInstance(ACEffects.DREAD_PLAGUE, own.getDuration(), newAmplifier,
                    own.isAmbient(), own.isVisible(), own.showIcon()));
        }
    }

    // ------------------------------------------------------------------ 2. 群系扩散

    private static void spreadBiome(ServerLevel level, BlockPos center) {
        Holder<Biome> dreadlands = level.registryAccess()
                .lookupOrThrow(Registries.BIOME)
                .getOrThrow(ResourceKey.create(Registries.BIOME,
                        ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "dreadlands")));
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos pos = center.offset(dx, 0, dz);
                Holder<Biome> current = level.getBiome(pos);
                if (current.is(DREADLANDS_TAG) || isPurged(level, pos)) {
                    continue;
                }
                replaceColumn(level, pos, dreadlands);
            }
        }
    }

    /** 1.12 改的是整列群系（chunk 的 biomeArray 是 16×16），这里把该列所有 section 的 4×4 都写掉。 */
    @SuppressWarnings("unchecked")
    private static void replaceColumn(ServerLevel level, BlockPos pos, Holder<Biome> biome) {
        ChunkPos chunkPos = new ChunkPos(pos);
        ChunkAccess chunk = level.getChunk(chunkPos.x, chunkPos.z);
        int localX = QuartPos.fromBlock(pos.getX()) & 3;
        int localZ = QuartPos.fromBlock(pos.getZ()) & 3;
        boolean changed = false;
        for (LevelChunkSection section : chunk.getSections()) {
            if (section == null) {
                continue;
            }
            // 空气 section 也照样写：群系和方块是两套存储，1.12 里改的本来就是整列
            PalettedContainer<Holder<Biome>> container =
                    (PalettedContainer<Holder<Biome>>) (PalettedContainer<?>) section.getBiomes();
            for (int localY = 0; localY < 4; localY++) {
                container.set(localX, localY, localZ, biome);
            }
            changed = true;
        }
        if (changed) {
            chunk.setUnsaved(true);
        }
    }

    // ------------------------------------------------------------------ 5. 死亡转化

    private static void convertOnDeath(ServerLevel level, LivingEntity dead) {
        EntityType<?> type = null;

        if (dead instanceof Player player) {
            // 原作：玩家死亡时原地刷一只恐惧仆从，并把自己身上的瘟疫摘掉（不替换玩家）
            spawn(level, ACEntities.DREADLING.get(), player);
            player.removeEffect(ACEffects.DREAD_PLAGUE);
            return;
        }

        if (isAny(dead, DREADLING_SOURCES)) {
            type = ACEntities.DREADLING.get();
        } else if (is(dead, "abyssalcraft:skeleton_goliath")) {
            type = ACEntities.DREADGUARD.get();
        } else if (is(dead, "minecraft:pig")) {
            type = ACEntities.DEMON_PIG.get();
        } else if (is(dead, "minecraft:cow")) {
            type = ACEntities.DEMON_COW.get();
        } else if (is(dead, "minecraft:chicken")) {
            type = ACEntities.DEMON_CHICKEN.get();
        } else if (is(dead, "minecraft:sheep")) {
            type = ACEntities.DEMON_SHEEP.get();
        } else if (dead instanceof EntityGhoulBase && !(dead instanceof IDreadEntity)) {
            type = ACEntities.DREADED_GHOUL.get();
        } else {
            type = ACEntities.DREAD_SPAWN.get();
        }

        if (type != null) {
            spawn(level, type, dead);
            dead.discard();
        }
    }

    private static void spawn(ServerLevel level, EntityType<?> type, LivingEntity at) {
        Entity spawned = type.create(level);
        if (spawned == null) {
            return;
        }
        spawned.moveTo(at.getX(), at.getY(), at.getZ(), at.getYRot(), at.getXRot());
        if (spawned instanceof Mob mob) {
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(at.blockPosition()), MobSpawnType.EVENT, null);
        }
        level.addFreshEntity(spawned);
    }

    // ------------------------------------------------------------------ 小工具

    private static boolean is(Entity entity, String id) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id));
        return type != null && entity.getType() == type;
    }

    private static boolean isAny(Entity entity, String[] ids) {
        for (String id : ids) {
            if (is(entity, id)) {
                return true;
            }
        }
        return false;
    }

    /** 原作：净化过的群系里不传播、不扩散、不变身。 */
    private static boolean isPurged(Level level, BlockPos pos) {
        return level.getBiome(pos).unwrapKey()
                .map(key -> key.location().getPath().equals("purged"))
                .orElse(false);
    }

    private DreadPlagueLogic() {}
}
