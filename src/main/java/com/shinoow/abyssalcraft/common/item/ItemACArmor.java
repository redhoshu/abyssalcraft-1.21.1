package com.shinoow.abyssalcraft.common.item;

import com.shinoow.abyssalcraft.registry.ACEffects;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 本模组护甲基类：1:1 复刻原作各套护甲的 {@code onArmorTick} 效果。
 * <p>
 * 原作按「具体哪一件」给效果，并把条件写死在代码里（水下加速、夜里夜视、随机回血等），
 * 这里保留同样结构：{@code set} 表示套装名，进入 tick 后按槽位分支。
 */
public class ItemACArmor extends ArmorItem {

    private final String set;

    public ItemACArmor(Holder<ArmorMaterial> material, ArmorItem.Type type, Properties properties, String set) {
        super(material, type, properties);
        this.set = set;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity,
                              int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level.isClientSide() || !(entity instanceof Player player)) {
            return;
        }
        // 原作 onArmorTick 第一行：ACConfig.armorPotionEffects 关闭时整套效果不生效
        if (!com.shinoow.abyssalcraft.config.ACConfig.armorPotionEffects()) {
            return;
        }
        EquipmentSlot worn = getEquipmentSlot();
        if (player.getItemBySlot(worn) != stack) {
            return;
        }
        ArmorItem.Type type = getType();
        boolean overworld = level.dimension() == Level.OVERWORLD;
        boolean night = !level.isDay();

        // 原作 ItemEthaxiumArmor#doesWaterVaporize：穿着胸甲入水/淋雨会冒蒸汽
        if ("ethaxium".equals(set) && type == ArmorItem.Type.CHESTPLATE
                && player.isInWaterRainOrBubble() && player.getRandom().nextInt(4) == 0) {
            if (level instanceof net.minecraft.server.level.ServerLevel server) {
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,
                        player.getX(), player.getY() + 1.0D, player.getZ(),
                        3, 0.2D, 0.2D, 0.2D, 0.02D);
            }
            level.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH,
                    net.minecraft.sounds.SoundSource.PLAYERS, 0.4F,
                    2.0F + player.getRandom().nextFloat() * 0.4F);
        }

        switch (set) {
            case "abyssalnite" -> {
                if (type == ArmorItem.Type.HELMET) {
                    give(player, MobEffects.WATER_BREATHING, 20, 0);
                }
                if (type == ArmorItem.Type.BOOTS) {
                    give(player, MobEffects.MOVEMENT_SPEED, 20, 0);
                }
            }
            case "coralium" -> {
                if (type == ArmorItem.Type.HELMET) {
                    give(player, MobEffects.WATER_BREATHING, 20, 0);
                }
                if (type == ArmorItem.Type.CHESTPLATE) {
                    give(player, MobEffects.DAMAGE_RESISTANCE, 20, 0);
                }
                if (type == ArmorItem.Type.BOOTS) {
                    give(player, MobEffects.MOVEMENT_SPEED, 20, 0);
                }
            }
            case "coraliump" -> {
                if (type == ArmorItem.Type.HELMET) {
                    if (overworld || com.shinoow.abyssalcraft.config.ACConfig.nightVisionEverywhere()) {
                        give(player, MobEffects.NIGHT_VISION, 260, 0);
                    }
                    player.removeEffect(ACEffects.CORALIUM_PLAGUE);
                }
                if (type == ArmorItem.Type.BOOTS) {
                    if (player.isInWater()) {
                        give(player, MobEffects.MOVEMENT_SPEED, 20, 2);
                        give(player, MobEffects.WATER_BREATHING, 20, 1);
                    } else {
                        give(player, MobEffects.MOVEMENT_SPEED, 20, 1);
                    }
                }
            }
            case "depths" -> {
                if (type == ArmorItem.Type.HELMET) {
                    give(player, MobEffects.WATER_BREATHING, 20, 0);
                    if (overworld) {
                        give(player, MobEffects.NIGHT_VISION, 260, 0);
                    }
                    player.removeEffect(ACEffects.CORALIUM_PLAGUE);
                }
                if (type == ArmorItem.Type.CHESTPLATE) {
                    give(player, MobEffects.DAMAGE_RESISTANCE, 20, 0);
                }
                if (type == ArmorItem.Type.LEGGINGS) {
                    give(player, MobEffects.JUMP, 20, 1);
                }
                if (type == ArmorItem.Type.BOOTS) {
                    give(player, MobEffects.MOVEMENT_SPEED, 20, 1);
                }
            }
            case "dreadium" -> {
                if (type == ArmorItem.Type.CHESTPLATE) {
                    give(player, MobEffects.DAMAGE_RESISTANCE, 20, 0);
                }
                if (type == ArmorItem.Type.BOOTS) {
                    give(player, MobEffects.MOVEMENT_SPEED, 20, 0);
                }
            }
            case "dreadiums" -> {
                if (type == ArmorItem.Type.HELMET) {
                    if (overworld) {
                        give(player, MobEffects.NIGHT_VISION, 260, 0);
                    }
                    player.removeEffect(ACEffects.DREAD_PLAGUE);
                }
                if (type == ArmorItem.Type.CHESTPLATE) {
                    give(player, MobEffects.DAMAGE_RESISTANCE, 20, 0);
                    give(player, MobEffects.DAMAGE_BOOST, 20, 0);
                }
                if (type == ArmorItem.Type.LEGGINGS) {
                    give(player, MobEffects.FIRE_RESISTANCE, 20, 1);
                }
                if (type == ArmorItem.Type.BOOTS) {
                    give(player, MobEffects.MOVEMENT_SPEED, 20, 1);
                }
            }
            case "ethaxium" -> {
                if (type == ArmorItem.Type.HELMET) {
                    if (overworld && night) {
                        give(player, MobEffects.NIGHT_VISION, 260, 0);
                    }
                    player.removeEffect(MobEffects.HUNGER);
                    player.removeEffect(MobEffects.POISON);
                    player.removeEffect(ACEffects.CORALIUM_PLAGUE);
                    player.removeEffect(ACEffects.DREAD_PLAGUE);
                }
                if (type == ArmorItem.Type.CHESTPLATE) {
                    // 原作：isBurning() || world.provider.doesWaterVaporize()（下界类维度不燃烧也算）
                    if (player.isOnFire() || level.dimensionType().ultraWarm()) {
                        give(player, MobEffects.FIRE_RESISTANCE, 20, 2);
                    }
                    player.removeEffect(ACEffects.ANTIMATTER);
                    if (level.random.nextInt(200) == 0) {
                        give(player, MobEffects.DAMAGE_BOOST, 60, 0);
                    }
                }
                if (type == ArmorItem.Type.LEGGINGS && level.random.nextInt(200) == 0) {
                    give(player, MobEffects.REGENERATION, 60, 0);
                }
                if (type == ArmorItem.Type.BOOTS) {
                    if (player.isInWater()) {
                        give(player, MobEffects.MOVEMENT_SPEED, 20, 2);
                        give(player, MobEffects.WATER_BREATHING, 20, 1);
                    } else {
                        give(player, MobEffects.MOVEMENT_SPEED, 20, 1);
                    }
                }
            }
            default -> {
            }
        }
    }

    private static void give(LivingEntity living, Holder<MobEffect> effect, int ticks, int amplifier) {
        living.addEffect(new MobEffectInstance(effect, ticks, amplifier, false, false));
    }
}

