package com.shinoow.abyssalcraft.common.armor;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 护甲套装药水效果，1:1 对应原作各 {@code Item*Armor#onArmorTick}：
 * <ul>
 *   <li>{@code ItemAbyssalniteArmor:49-55}</li>
 *   <li>{@code ItemCoraliumPArmor:49-62}</li>
 *   <li>{@code ItemDepthsArmor:66-82}</li>
 *   <li>{@code ItemDreadiumSamuraiArmor:88-105}</li>
 *   <li>{@code ItemEthaxiumArmor:49-79}</li>
 * </ul>
 *
 * <p>原作是"每件装备各自判定"，不是"凑齐整套才生效"，所以这里也逐槽位判定。
 * 全部受 {@code armorPotionEffects} 总开关控制；{@code nightVisionEverywhere}
 * 只影响"别的维度也给夜视"这一条。1.12 的 {@code world.provider.isSurfaceWorld()}
 * 在 1.21 对应 {@code level.dimension() == Level.OVERWORLD}。
 *
 * <p>瘟疫与反物质药水（{@code coralium_plague} / {@code dread_plague} / {@code antimatter_potion}）
 * 的"清除"语句本仓暂时无处可清——这三支药水属于瘟疫/反物质系统，本仓还没有这套系统，
 * 等系统落地后在这里补 {@code removeEffect} 即可，代码位置已留好注释。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class ArmorPotionEffects {

    private ArmorPotionEffects() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        applyFor(event.getEntity());
    }

    /** 供探针直接调用（{@code FakePlayer} 不走 PlayerTickEvent）。 */
    public static void applyFor(Player player) {
        if (player.level().isClientSide || !ACConfig.armorPotionEffects()) {
            return;
        }
        Level level = player.level();
        boolean overworld = level.dimension() == Level.OVERWORLD;

        // ---------- 深渊石（Abyssalnite）：头盔水下呼吸，靴子速度 I ----------
        if (wearing(player, EquipmentSlot.HEAD, ACItems.ABYSSALNITE_HELMET.get())) {
            give(player, MobEffects.WATER_BREATHING, 20, 0);
        }
        if (wearing(player, EquipmentSlot.FEET, ACItems.ABYSSALNITE_BOOTS.get())) {
            give(player, MobEffects.MOVEMENT_SPEED, 20, 0);
        }

        // ---------- 珊瑚板甲：头盔夜视（主世界或 nightVisionEverywhere），靴子在水里更强 ----------
        if (wearing(player, EquipmentSlot.HEAD, ACItems.PLATED_CORALIUM_HELMET.get())) {
            if (overworld || ACConfig.nightVisionEverywhere()) {
                give(player, MobEffects.NIGHT_VISION, 260, 0);
            }
            player.removeEffect(com.shinoow.abyssalcraft.registry.ACEffects.CORALIUM_PLAGUE);
        }
        if (wearing(player, EquipmentSlot.FEET, ACItems.PLATED_CORALIUM_BOOTS.get())) {
            if (player.isInWater()) {
                give(player, MobEffects.MOVEMENT_SPEED, 20, 2);
                give(player, MobEffects.WATER_BREATHING, 20, 1);
            } else {
                give(player, MobEffects.MOVEMENT_SPEED, 20, 1);
            }
        }

        // ---------- 深渊面罩（Depths）：逐件 ----------
        if (wearing(player, EquipmentSlot.HEAD, ACItems.DEPTHS_HELMET.get())) {
            give(player, MobEffects.WATER_BREATHING, 20, 0);
            if (overworld) {
                give(player, MobEffects.NIGHT_VISION, 260, 0);
            }
            player.removeEffect(com.shinoow.abyssalcraft.registry.ACEffects.CORALIUM_PLAGUE);
        }
        if (wearing(player, EquipmentSlot.CHEST, ACItems.DEPTHS_CHESTPLATE.get())) {
            give(player, MobEffects.DAMAGE_RESISTANCE, 20, 0);
        }
        if (wearing(player, EquipmentSlot.LEGS, ACItems.DEPTHS_LEGGINGS.get())) {
            give(player, MobEffects.JUMP, 20, 1);
        }
        if (wearing(player, EquipmentSlot.FEET, ACItems.DEPTHS_BOOTS.get())) {
            give(player, MobEffects.MOVEMENT_SPEED, 20, 1);
        }

        // ---------- 惧质武士：逐件 ----------
        if (wearing(player, EquipmentSlot.HEAD, ACItems.DREADIUM_SAMURAI_HELMET.get())) {
            if (overworld) {
                give(player, MobEffects.NIGHT_VISION, 260, 0);
            }
            player.removeEffect(com.shinoow.abyssalcraft.registry.ACEffects.DREAD_PLAGUE);
        }
        if (wearing(player, EquipmentSlot.CHEST, ACItems.DREADIUM_SAMURAI_CHESTPLATE.get())) {
            give(player, MobEffects.DAMAGE_RESISTANCE, 20, 0);
            give(player, MobEffects.DAMAGE_BOOST, 20, 0);
        }
        if (wearing(player, EquipmentSlot.LEGS, ACItems.DREADIUM_SAMURAI_LEGGINGS.get())) {
            give(player, MobEffects.FIRE_RESISTANCE, 20, 1);
        }
        if (wearing(player, EquipmentSlot.FEET, ACItems.DREADIUM_SAMURAI_BOOTS.get())) {
            give(player, MobEffects.MOVEMENT_SPEED, 20, 1);
        }

        // ---------- 魂素（Ethaxium）：逐件 ----------
        if (wearing(player, EquipmentSlot.HEAD, ACItems.ETHAXIUM_HELMET.get())) {
            if (overworld && level instanceof net.minecraft.server.level.ServerLevel serverLevel && !serverLevel.isDay()) {
                give(player, MobEffects.NIGHT_VISION, 260, 0);
            }
            player.removeEffect(MobEffects.HUNGER);
            player.removeEffect(MobEffects.POISON);
            player.removeEffect(com.shinoow.abyssalcraft.registry.ACEffects.CORALIUM_PLAGUE);
            player.removeEffect(com.shinoow.abyssalcraft.registry.ACEffects.DREAD_PLAGUE);
        }
        if (wearing(player, EquipmentSlot.CHEST, ACItems.ETHAXIUM_CHESTPLATE.get())) {
            if (player.isOnFire() || level.dimensionType().ultraWarm()) {
                give(player, MobEffects.FIRE_RESISTANCE, 20, 2);
            }
            player.removeEffect(com.shinoow.abyssalcraft.registry.ACEffects.ANTIMATTER);
            if (player.getRandom().nextInt(200) == 0) {
                give(player, MobEffects.DAMAGE_BOOST, 60, 0);
            }
        }
        if (wearing(player, EquipmentSlot.LEGS, ACItems.ETHAXIUM_LEGGINGS.get())) {
            if (player.getRandom().nextInt(200) == 0) {
                give(player, MobEffects.REGENERATION, 60, 0);
            }
        }
        if (wearing(player, EquipmentSlot.FEET, ACItems.ETHAXIUM_BOOTS.get())) {
            if (player.isInWater()) {
                give(player, MobEffects.MOVEMENT_SPEED, 20, 2);
                give(player, MobEffects.WATER_BREATHING, 20, 1);
            } else {
                give(player, MobEffects.MOVEMENT_SPEED, 20, 1);
            }
        }
    }

    private static void give(Player player, Holder<MobEffect> effect, int duration, int amplifier) {
        player.addEffect(new MobEffectInstance(effect, duration, amplifier, false, false));
    }

    private static boolean wearing(Player player, EquipmentSlot slot, Item item) {
        ItemStack stack = player.getItemBySlot(slot);
        return stack.is(item);
    }
}
