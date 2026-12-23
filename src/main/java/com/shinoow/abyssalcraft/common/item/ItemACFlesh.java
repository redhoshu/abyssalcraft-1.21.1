package com.shinoow.abyssalcraft.common.item;

import com.shinoow.abyssalcraft.registry.ACEffects;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 深渊腐肉 / 反物质食物（原作 {@code ItemCorflesh} + {@code ItemGhoulFlesh} + {@code ItemAntiFood}）。
 *
 * <p>原作的营养值与饱和值写在构造参数里，食用后的状态效果写在 {@code onFoodEaten} 里，按物品实例分派。
 * 本移植把三套分派合并到一处：营养 / 饱和由 {@code FoodProperties} 承担，效果在这里按注册名分派，
 * 数值与时长逐条照原作：</p>
 *
 * <pre>
 * corflesh / abyssal_ghoul_flesh  饥饿 600 II；非珊瑚眷属再挂珊瑚瘟疫 600 0；反胃 600 0
 * anticorflesh / anti_ghoul_flesh 饱和 600 II、再生 600 0
 * ghoul_flesh                     饥饿 600 II、反胃 600 0
 * dreaded_ghoul_flesh             饥饿 600 II、恐惧瘟疫 600 0、反胃 600 0
 * omotholflesh                    虚弱 100；珊瑚眷属饥饿 300 II / 反胃 200，否则饥饿 400 II / 反胃 300；
 *                                 两种情况都挂失明 40、夜视 40
 * shadow_ghoul_flesh              饥饿 600 II、反胃 600 0、失明 600、夜视 600
 * antiflesh                       饱和 600 II
 * antispidereye                   再生 400 0
 * antibeef / antipork / antichicken 饥饿 600 II
 * </pre>
 */
public class ItemACFlesh extends Item {

    /** 原作 {@code EntityUtil.Vars} 里的两个 UUID（正式环境按 UUID 认人）。 */
    private static final UUID CORALIUM_UUID_1 = UUID.fromString("a5d8abca-0979-4bb0-825a-f1ccda0b350b");
    private static final UUID CORALIUM_UUID_2 = UUID.fromString("08f3211c-d425-47fd-afd8-f0e7f94152c4");

    public ItemACFlesh(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        Item item = stack.getItem();
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof Player player) {
            applyEffects(item, player);
        }
        return result;
    }

    /**
     * 原作 {@code EntityUtil.isPlayerCoralium}：开发环境按玩家名（shinoow / Oblivionaire），
     * 正式环境按两个固定 UUID。
     */
    public static boolean isCoraliumPlayer(Player player) {
        if (net.minecraft.SharedConstants.IS_RUNNING_IN_IDE) {
            String name = player.getName().getString();
            return "shinoow".equals(name) || "Oblivionaire".equals(name);
        }
        UUID id = player.getUUID();
        return CORALIUM_UUID_1.equals(id) || CORALIUM_UUID_2.equals(id);
    }

    private static void applyEffects(Item item, Player player) {
        String id = BuiltInRegistries.ITEM.getKey(item).getPath();
        switch (id) {
            case "corflesh", "abyssal_ghoul_flesh" -> {
                give(player, MobEffects.HUNGER, 600, 1);
                if (!isCoraliumPlayer(player)) {
                    give(player, ACEffects.CORALIUM_PLAGUE, 600, 0);
                }
                give(player, MobEffects.CONFUSION, 600, 0);
            }
            case "anticorflesh", "anti_ghoul_flesh" -> {
                give(player, MobEffects.SATURATION, 600, 1);
                give(player, MobEffects.REGENERATION, 600, 0);
            }
            case "ghoul_flesh" -> {
                give(player, MobEffects.HUNGER, 600, 1);
                give(player, MobEffects.CONFUSION, 600, 0);
            }
            case "dreaded_ghoul_flesh" -> {
                give(player, MobEffects.HUNGER, 600, 1);
                give(player, ACEffects.DREAD_PLAGUE, 600, 0);
                give(player, MobEffects.CONFUSION, 600, 0);
            }
            case "omotholflesh" -> {
                boolean coralium = isCoraliumPlayer(player);
                give(player, MobEffects.WEAKNESS, 100, 0);
                give(player, MobEffects.HUNGER, coralium ? 300 : 400, 1);
                give(player, MobEffects.CONFUSION, coralium ? 200 : 300, 0);
                give(player, MobEffects.BLINDNESS, 40, 0);
                give(player, MobEffects.NIGHT_VISION, 40, 0);
            }
            case "shadow_ghoul_flesh" -> {
                give(player, MobEffects.HUNGER, 600, 1);
                give(player, MobEffects.CONFUSION, 600, 0);
                give(player, MobEffects.BLINDNESS, 600, 0);
                give(player, MobEffects.NIGHT_VISION, 600, 0);
            }
            case "antiflesh" -> give(player, MobEffects.SATURATION, 600, 1);
            case "antispidereye" -> give(player, MobEffects.REGENERATION, 400, 0);
            case "antibeef", "antipork", "antichicken" -> give(player, MobEffects.HUNGER, 600, 1);
            default -> {
            }
        }
    }

    private static void give(Player player, Holder<MobEffect> effect,
                             int duration, int amplifier) {
        player.addEffect(new MobEffectInstance(effect, duration, amplifier));
    }
}
