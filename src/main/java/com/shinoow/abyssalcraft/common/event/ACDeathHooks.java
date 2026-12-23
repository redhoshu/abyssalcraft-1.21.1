package com.shinoow.abyssalcraft.common.event;

import com.shinoow.abyssalcraft.api.entity.IShadowEntity;
import java.util.List;
import com.shinoow.abyssalcraft.common.damage.ACDamageTypes;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiPlayer;
import com.shinoow.abyssalcraft.common.entity.boss.EntityChagaroth;
import com.shinoow.abyssalcraft.common.entity.boss.EntityDragonBoss;
import com.shinoow.abyssalcraft.common.entity.boss.EntityJzahar;
import com.shinoow.abyssalcraft.common.entity.boss.EntitySacthoth;
import com.shinoow.abyssalcraft.common.entity.demon.EntityEvilSheep;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityGhoulBase;
import com.shinoow.abyssalcraft.common.world.data.NecromancyData;
import com.shinoow.abyssalcraft.registry.ACEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * 原作 {@code AbyssalCraftEventHooks#onDeath} 的全部内容。
 * <p>
 * 四块：
 * <ol>
 *   <li>玩家被<b>邪恶羊</b>打死——羊记住这个人，之后剪它掉腐肉；</li>
 *   <li>玩家被<b>反玩家</b>打死——一半概率原地再刷一只同名倒写的反玩家（持久化）；</li>
 *   <li><b>死灵法术存尸</b>——有自定义名字的非 Boss 生物死掉，整份 NBT 按名字存进
 *       {@link NecromancyData}，并记下复活它所需的结晶尺寸（按身高分碎片/结晶/簇）；</li>
 *   <li><b>暗影替换</b>——死亡发生在暗域，或被暗影生物/暗影伤害打死时：玩家会变成同名的暗影怪，
 *       其他生物有一半概率按体型替换成暗影生物。</li>
 * </ol>
 */
public final class ACDeathHooks {

    private ACDeathHooks() {}

    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        LivingEntity dead = event.getEntity();
        if (!(dead.level() instanceof ServerLevel level)) {
            return;
        }
        Entity killer = event.getSource().getEntity();
        boolean alreadySpawned = false;

        if (dead instanceof ServerPlayer player) {
            if (killer instanceof EntityEvilSheep sheep) {
                // 原作：被邪恶羊杀死 → 羊记住这个人
                sheep.setKilledPlayer(player);
            } else if (killer instanceof EntityAntiPlayer && player.getRandom().nextBoolean()) {
                // 原作：被反玩家杀死，50% 概率再刷一只（名字倒写、持久化）
                spawnAntiPlayerCopy(player);
                alreadySpawned = true;
            }
        } else if (dead.hasCustomName() && !isBoss(dead)) {
            // 原作：有名字的非 Boss 生物死亡 → 存尸，供黑暗复活仪式使用
            storeCorpse(dead);
        } else if (!isBoss(dead)) {
            // 原作：没名字的普通生物死亡 → 查 demon_transformations 表决定要不要变恶魔动物
            transformIntoDemon(level, dead);
        }

        // 原作最后一块：暗影替换。触发条件是「死在暗域 / 被暗影生物打死 / 死于暗影伤害」。
        if (!isShadowContext(dead, event, killer)) {
            return;
        }
        if (dead instanceof ServerPlayer player) {
            if (!alreadySpawned) {
                spawnShadowOfPlayer(level, player);
            }
        } else if (!(dead instanceof IShadowEntity) && !alreadySpawned && level.random.nextBoolean()) {
            replaceWithShadow(level, dead);
        }
    }

    /** 原作 {@code isNonBoss()} 的等价物：本模组的四只 Boss 不参与存尸。 */
    private static boolean isBoss(LivingEntity entity) {
        return entity instanceof EntityDragonBoss
                || entity instanceof EntityJzahar
                || entity instanceof EntitySacthoth
                || entity instanceof EntityChagaroth;
    }

    /** 原作：{@code storeData(e.getName(), e.serializeNBT(), calculateSize(e.height))}。 */
    private static void storeCorpse(LivingEntity dead) {
        if (!(dead.level() instanceof ServerLevel level)) {
            return;
        }
        CompoundTag tag = new CompoundTag();
        dead.saveWithoutId(tag);
        tag.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(dead.getType()).toString());
        NecromancyData.get(level).store(dead.getName().getString(), tag,
                NecromancyData.sizeForHeight(dead.getBbHeight()));
    }

    /**
     * 原作 {@code demon_transformations}：普通生物死亡时按配置表变成恶魔动物。
     * 表默认是空的（原作默认值就是空数组），配一条 {@code entityid;demonanimal;chance}
     * 才会生效；命中一次就只转化一次。
     */
    private static void transformIntoDemon(ServerLevel level, LivingEntity dead) {
        List<? extends String> table;
        try {
            table = com.shinoow.abyssalcraft.config.ACConfig.DEMON_TRANSFORMATIONS.get();
        } catch (Exception ex) {
            return;
        }
        if (table == null || table.isEmpty()) {
            return;
        }
        String deadId = BuiltInRegistries.ENTITY_TYPE.getKey(dead.getType()).toString();
        for (String spec : table) {
            if (spec == null) {
                continue;
            }
            String[] parts = spec.split(";");
            if (parts.length < 3 || !parts[0].trim().equals(deadId)) {
                continue;
            }
            float chance;
            try {
                chance = Float.parseFloat(parts[2].trim());
            } catch (NumberFormatException ex) {
                continue;
            }
            if (level.random.nextFloat() >= chance) {
                continue;
            }
            var demonId = net.minecraft.resources.ResourceLocation.tryParse(parts[1].trim());
            if (demonId == null) {
                continue;
            }
            EntityType<?> demonType = BuiltInRegistries.ENTITY_TYPE.getOptional(demonId).orElse(null);
            if (demonType == null) {
                continue;
            }
            Entity demon = demonType.create(level);
            if (demon == null) {
                continue;
            }
            demon.moveTo(dead.getX(), dead.getY(), dead.getZ(), level.random.nextFloat() * 360.0F, 0.0F);
            if (demon instanceof Mob mob) {
                mob.finalizeSpawn(level, level.getCurrentDifficultyAt(dead.blockPosition()),
                        MobSpawnType.MOB_SUMMONED, null);
            }
            level.addFreshEntity(demon);
            return;
        }
    }

    /** 暗影替换的触发条件（原作三条 or）。 */    private static boolean isShadowContext(LivingEntity dead, LivingDeathEvent event, Entity killer) {
        if (dead.level().dimension().equals(ACDimensionIds.DARK_REALM)) {
            return true;
        }
        if (killer instanceof IShadowEntity) {
            return true;
        }
        return ACDamageTypes.isShadow(event.getSource());
    }

    /** 原作：玩家在暗影条件下死亡 → 换出一只同名的暗影怪（持久化 + 恶魂火球音）。 */
    private static void spawnShadowOfPlayer(ServerLevel level, ServerPlayer player) {
        Mob shadow = (Mob) ACEntities.SHADOW_MONSTER.get().create(level);
        if (shadow == null) {
            return;
        }
        shadow.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        shadow.setCustomName(player.getName());
        shadow.setPersistenceRequired();
        level.addFreshEntity(shadow);
        level.levelEvent(1016, player.blockPosition(), 0);
    }

    /**
     * 原作：其他生物在暗影条件下死亡，一半概率按体型替换成暗影生物——
     * 食尸鬼家族的出影子食尸鬼；身高 ≥2.2 出影子兽；≥1.2 出影子怪；其余出影子生物。
     * 有自定义名字就继承过去。
     */
    private static void replaceWithShadow(ServerLevel level, LivingEntity dead) {
        EntityType<? extends Mob> type;
        if (dead instanceof EntityGhoulBase) {
            type = ACEntities.SHADOW_GHOUL.get();
        } else if (dead.getBbHeight() >= 2.2F) {
            type = ACEntities.SHADOW_BEAST.get();
        } else if (dead.getBbHeight() >= 1.2F) {
            type = ACEntities.SHADOW_MONSTER.get();
        } else {
            type = ACEntities.SHADOW_CREATURE.get();
        }
        Mob shadow = type.create(level);
        if (shadow == null) {
            return;
        }
        BlockPos pos = dead.blockPosition();
        shadow.moveTo(dead.getX(), dead.getY(), dead.getZ(), level.random.nextFloat() * 360.0F, 0.0F);
        if (dead.hasCustomName()) {
            shadow.setCustomName(dead.getCustomName());
            shadow.setCustomNameVisible(dead.isCustomNameVisible());
        }
        level.addFreshEntity(shadow);
        level.levelEvent(1016, pos, 0);
    }

    /** 原作 {@code EntityAntiPlayer} 复制：位置对齐、初始生成、名字倒写、持久化、播一声恶魂火球。 */
    private static void spawnAntiPlayerCopy(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        EntityAntiPlayer copy = ACEntities.ANTI_PLAYER.get().create(level);
        if (copy == null) {
            return;
        }
        copy.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        copy.finalizeSpawn(level, level.getCurrentDifficultyAt(player.blockPosition()),
                MobSpawnType.MOB_SUMMONED, null);
        copy.setCustomName(Component.literal(invert(player.getName().getString())));
        copy.setPersistenceRequired();
        level.addFreshEntity(copy);
        // 原作 World#playEvent(1016)：恶魂火球那一类的「不祥」音效
        level.levelEvent(1016, player.blockPosition(), 0);
    }

    /** 原作 {@code invert(String)}：字符顺序倒过来，并且逐位沿用原名字母的大小写。 */
    public static String invert(String name) {
        int length = name.length();
        StringBuilder sb = new StringBuilder(length);
        for (int i = length - 1; i >= 0; i--) {
            char c = name.charAt(i);
            int k = length - 1 - i;
            sb.append(Character.isUpperCase(name.charAt(k)) ? Character.toUpperCase(c) : Character.toLowerCase(c));
        }
        return sb.toString();
    }
}
