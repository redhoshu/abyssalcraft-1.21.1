package com.shinoow.abyssalcraft.common.disruptions;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.DeityType;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;
import com.shinoow.abyssalcraft.registry.ACEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.phys.AABB;

/**
 * 动物腐化（原作 {@code DisruptionAnimalCorruption}，莎布·尼古拉丝专属）：
 * 64 格内的动物被改造成对应的邪恶版本。
 * <ul>
 *   <li>牛 / 鸡 / 猪 / 羊 → 邪恶牛 / 邪恶鸡 / 邪恶猪 / 邪恶羊（保留自定义名、永久存在）</li>
 *   <li>亡灵以外的马 → 随机僵尸马或骷髅马（保留成长阶段）</li>
 *   <li>已驯服的狼 → 解除驯服、变敌对、直接锁定随机玩家</li>
 *   <li>兔子 → 杀手兔</li>
 * </ul>
 * 原作的豹猫分支在 1.21 没有等价物（原版把“驯服”搬到了猫身上，豹猫本身不可驯服），故略过。
 */
public class DisruptionAnimalCorruption extends DisruptionEntry {

    public DisruptionAnimalCorruption() {
        super("animalCorruption", DeityType.SHUBNIGGURATH);
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        List<Animal> animals = level.getEntitiesOfClass(Animal.class, new AABB(pos).inflate(64));
        for (Animal animal : animals) {
            if (animal instanceof Cow) {
                replace(level, pos, animal, ACEntities.EVIL_COW.get());
            } else if (animal instanceof Chicken) {
                replace(level, pos, animal, ACEntities.EVIL_CHICKEN.get());
            } else if (animal instanceof Pig) {
                replace(level, pos, animal, ACEntities.EVIL_PIG.get());
            } else if (animal instanceof Sheep) {
                replace(level, pos, animal, ACEntities.EVIL_SHEEP.get());
            } else if (animal instanceof AbstractHorse horse) {
                EntityType<?> type = level.getRandom().nextBoolean()
                        ? EntityType.ZOMBIE_HORSE : EntityType.SKELETON_HORSE;
                var undead = type.create(level);
                if (undead instanceof AbstractHorse newHorse) {
                    newHorse.moveTo(horse.getX(), horse.getY(), horse.getZ(), horse.getYRot(), horse.getXRot());
                    newHorse.setAge(horse.getAge());
                    if (horse.hasCustomName()) {
                        newHorse.setCustomName(horse.getCustomName());
                    }
                    newHorse.setPersistenceRequired();
                    horse.hurt( level.damageSources().generic(), Float.MAX_VALUE);
                    horse.discard();
                    level.addFreshEntity(newHorse);
                }
            } else if (animal instanceof Wolf wolf && wolf.isTame() && !players.isEmpty()) {
                ServerPlayer target = players.get(level.getRandom().nextInt(players.size()));
                wolf.setTame(false, false);
                wolf.setOwnerUUID(null);
                wolf.setPersistentAngerTarget(target.getUUID());
                wolf.startPersistentAngerTimer();
                wolf.setTarget(target);
            } else if (animal instanceof Rabbit rabbit) {
                rabbit.setVariant(Rabbit.Variant.EVIL);
            }
        }
    }

    /** 换成对应的邪恶版本，保留坐标 / 朝向 / 自定义名，并设为永久存在。 */
    private static void replace(ServerLevel level, BlockPos pos, Animal old, EntityType<?> type) {
        var created = type.create(level);
        if (!(created instanceof LivingEntity replacement)) {
            return;
        }
        replacement.moveTo(old.getX(), old.getY(), old.getZ(), old.getYRot(), old.getXRot());
        if (replacement instanceof net.minecraft.world.entity.Mob mob) {
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
            mob.setPersistenceRequired();
        }
        if (old.hasCustomName()) {
            replacement.setCustomName(old.getCustomName());
        }
        old.discard();
        level.addFreshEntity(replacement);
    }
}
