package com.shinoow.abyssalcraft.api.energy.disruption;

import com.shinoow.abyssalcraft.api.energy.DeityType;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionAnimalCorruption;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionDisplaceEntities;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionDrainNearbyPE;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionFamine;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionFire;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionFireRain;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionFreeze;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionInvisibleSwarm;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionLightning;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionOoze;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionPotentialEnergy;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionRandomSpawn;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionRandomSwarm;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionSacrificeCorruption;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionTeleportRandomly;
import com.shinoow.abyssalcraft.registry.ACEffects;
import com.shinoow.abyssalcraft.registry.ACEntities;

import net.minecraft.world.effect.MobEffects;

/**
 * 本模组自带的全部能量扰乱（原作 {@code Disruptions} + {@code AbyssalCrafting} 里的注册表）。
 * <p>
 * <b>27 条，顺序与注册写法完全照抄原作</b>（顺序会影响抽签时 {@code nextInt} 的落点，
 * 也就是说顺序本身就是“行为”的一部分）。
 * <p>
 * 神祇绑定情况：莎布·尼古拉丝 3 条（变异羊群、动物腐化、莎布子嗣）、
 * 哈斯塔 / 奈亚拉托提普 各 1 条（隐身末影人群）、扎哈尔 / 犹格·索托斯 各 1 条（献祭腐化）、
 * 阿撒托斯 / 莎布·尼古拉丝 各 1 条（饥荒），其余 18 条不绑定神祇。
 */
public final class Disruptions {

    public static DisruptionEntry LIGHTNING;
    public static DisruptionEntry FIRE;
    public static DisruptionEntry SHOGGOTH;
    public static DisruptionEntry POISON;
    public static DisruptionEntry SLOWNESS;
    public static DisruptionEntry WEAKNESS;
    public static DisruptionEntry WITHER;
    public static DisruptionEntry CORALIUM;
    public static DisruptionEntry POTENTIAL_ENERGY;
    public static DisruptionEntry FREEZE;
    public static DisruptionEntry SHADOW_SWARM;
    public static DisruptionEntry FIRE_RAIN;
    public static DisruptionEntry DISPLACE_ENTITIES;
    public static DisruptionEntry TELEPORT_RANDOMLY;
    public static DisruptionEntry DRAIN_POTENTIAL_ENERGY;
    public static DisruptionEntry SHEEP_SWARM;
    public static DisruptionEntry ANIMAL_CORRUPTION;
    public static DisruptionEntry OOZE;
    public static DisruptionEntry RANDOM_SWARM;
    public static DisruptionEntry RANDOM_SPAWN;
    public static DisruptionEntry SHUB_OFFSPRING;
    public static DisruptionEntry INVISIBLE_SWARM_HASTUR;
    public static DisruptionEntry INVISIBLE_SWARM_NYARLATHOTEP;
    public static DisruptionEntry SACRIFICE_CORRUPTION_JZAHAR;
    public static DisruptionEntry SACRIFICE_CORRUPTION_YOG_SOTHOTH;
    public static DisruptionEntry FAMINE_AZATHOTH;
    public static DisruptionEntry FAMINE_SHUB_NIGGURATH;

    private Disruptions() {}

    /** 注册全部条目；由 {@code AbyssalCraft} 在 {@code FMLCommonSetupEvent} 里调一次。 */
    public static void init() {
        DisruptionHandler handler = DisruptionHandler.instance();

        handler.registerDisruption(LIGHTNING = new DisruptionLightning());
        handler.registerDisruption(FIRE = new DisruptionFire());
        handler.registerDisruption(SHOGGOTH = new DisruptionSpawn("spawnShoggoth", null, ACEntities.LESSER_SHOGGOTH.get()));
        handler.registerDisruption(POISON = new DisruptionPotion("poisonPotion", null, MobEffects.POISON));
        handler.registerDisruption(SLOWNESS = new DisruptionPotion("slownessPotion", null, MobEffects.MOVEMENT_SLOWDOWN));
        handler.registerDisruption(WEAKNESS = new DisruptionPotion("weaknessPotion", null, MobEffects.WEAKNESS));
        handler.registerDisruption(WITHER = new DisruptionPotion("witherPotion", null, MobEffects.WITHER));
        handler.registerDisruption(CORALIUM = new DisruptionPotion("coraliumPotion", null, ACEffects.CORALIUM_PLAGUE));
        handler.registerDisruption(POTENTIAL_ENERGY = new DisruptionPotentialEnergy());
        handler.registerDisruption(FREEZE = new DisruptionFreeze());
        handler.registerDisruption(SHADOW_SWARM = new DisruptionSwarm("swarmShadow", null,
                ACEntities.SHADOW_CREATURE.get(), ACEntities.SHADOW_MONSTER.get(), ACEntities.SHADOW_BEAST.get()));
        handler.registerDisruption(FIRE_RAIN = new DisruptionFireRain());
        handler.registerDisruption(DISPLACE_ENTITIES = new DisruptionDisplaceEntities());
        handler.registerDisruption(TELEPORT_RANDOMLY = new DisruptionTeleportRandomly());
        handler.registerDisruption(DRAIN_POTENTIAL_ENERGY = new DisruptionDrainNearbyPE());
        handler.registerDisruption(SHEEP_SWARM = new DisruptionSwarm("swarmSheep", DeityType.SHUBNIGGURATH,
                ACEntities.EVIL_SHEEP.get(), net.minecraft.world.entity.EntityType.SHEEP));
        handler.registerDisruption(ANIMAL_CORRUPTION = new DisruptionAnimalCorruption());
        handler.registerDisruption(OOZE = new DisruptionOoze());
        handler.registerDisruption(RANDOM_SWARM = new DisruptionRandomSwarm());
        handler.registerDisruption(RANDOM_SPAWN = new DisruptionRandomSpawn());
        handler.registerDisruption(SHUB_OFFSPRING = new DisruptionSpawn("spawnShubOffspring",
                DeityType.SHUBNIGGURATH, ACEntities.SHUB_OFFSPRING.get()));
        handler.registerDisruption(INVISIBLE_SWARM_HASTUR = new DisruptionInvisibleSwarm("invisibleSwarmHastur",
                DeityType.HASTUR));
        handler.registerDisruption(INVISIBLE_SWARM_NYARLATHOTEP = new DisruptionInvisibleSwarm(
                "invisibleSwarmNyarlathotep", DeityType.NYARLATHOTEP));
        handler.registerDisruption(SACRIFICE_CORRUPTION_JZAHAR = new DisruptionSacrificeCorruption(
                "sacrificeCorruptionJzahar", DeityType.JZAHAR));
        handler.registerDisruption(SACRIFICE_CORRUPTION_YOG_SOTHOTH = new DisruptionSacrificeCorruption(
                "sacrificeCorruptionYogSothoth", DeityType.YOGSOTHOTH));
        handler.registerDisruption(FAMINE_AZATHOTH = new DisruptionFamine("famineAzathoth", DeityType.AZATHOTH));
        handler.registerDisruption(FAMINE_SHUB_NIGGURATH = new DisruptionFamine("famineShuNiggurath",
                DeityType.SHUBNIGGURATH));
    }
}
