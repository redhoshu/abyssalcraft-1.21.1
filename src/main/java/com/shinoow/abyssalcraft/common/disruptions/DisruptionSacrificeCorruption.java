package com.shinoow.abyssalcraft.common.disruptions;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.DeityType;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;
import com.shinoow.abyssalcraft.common.entity.demon.EntityDemonAnimal;
import com.shinoow.abyssalcraft.common.entity.demon.EntityEvilAnimal;
import com.shinoow.abyssalcraft.registry.ACEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.AABB;

/**
 * 献祭腐化（原作 {@code DisruptionSacrificeCorruption}，扎哈尔 / 犹格·索托斯专属）：
 * 64 格内所有「修格斯的食物」（动物、蝙蝠、水生生物、邪恶/恶魔动物、蜘蛛）以及村民，
 * 全部原地替换成深渊食尸鬼。
 * <p>
 * 替换保留自定义名与幼年状态，并设为永久存在。
 */
public class DisruptionSacrificeCorruption extends DisruptionEntry {

    public DisruptionSacrificeCorruption(String unlocalizedName, DeityType deity) {
        super(unlocalizedName, deity);
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(64),
                DisruptionSacrificeCorruption::isSacrifice);

        for (LivingEntity target : targets) {
            var created = ACEntities.DEPTHS_GHOUL.get().create(level);
            if (!(created instanceof Mob ghoul)) {
                continue;
            }
            ghoul.moveTo(target.getX(), target.getY(), target.getZ(), target.getYRot(), target.getXRot());
            ghoul.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
            if (target.hasCustomName()) {
                ghoul.setCustomName(target.getCustomName());
            }
            ghoul.setPersistenceRequired();
            if (target instanceof AgeableMob ageable && ageable.isBaby() && ghoul instanceof AgeableMob ghoulAgeable) {
                ghoulAgeable.setBaby(true);
            }
            target.discard();
            level.addFreshEntity(ghoul);
        }
    }

    /** 原作 {@code EntityUtil.isShoggothFood(entity) || entity instanceof EntityVillager}。 */
    private static boolean isSacrifice(LivingEntity entity) {
        return entity instanceof Animal
                || entity instanceof AmbientCreature
                || entity instanceof WaterAnimal
                || entity instanceof EntityEvilAnimal
                || entity instanceof EntityDemonAnimal
                || entity instanceof Spider
                || entity instanceof CaveSpider
                || entity instanceof Villager;
    }
}
