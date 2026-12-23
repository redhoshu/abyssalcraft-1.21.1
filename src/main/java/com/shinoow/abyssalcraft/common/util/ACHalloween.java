package com.shinoow.abyssalcraft.common.util;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.time.LocalDate;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/**
 * 万圣节彩蛋（对应原作 {@code EntityUtil.hahaPumpkinGoesBrrr} 与各处 onInitialSpawn 里的攻击力加成）。
 * <p>
 * 判定用系统本地日期 10 月 31 日，和原作 {@code Calendar.getInstance()} 的取法一致；
 * 生效内容两条：25% 概率戴南瓜头（其中 10% 是南瓜灯，且不掉落），攻击力 +N。
 */
public final class ACHalloween {

    private ACHalloween() {}

    public static boolean isHalloween() {
        LocalDate today = LocalDate.now();
        return today.getMonthValue() == 10 && today.getDayOfMonth() == 31;
    }

    /** 戴南瓜头：头部为空且命中 25%，南瓜灯占其中 10%，掉落率归零。 */
    public static void maybePumpkin(Mob mob, RandomSource random) {
        if (!isHalloween() || !mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            return;
        }
        if (random.nextFloat() < 0.25F) {
            mob.setItemSlot(EquipmentSlot.HEAD,
                    new ItemStack(random.nextFloat() < 0.1F ? Blocks.JACK_O_LANTERN : Blocks.PUMPKIN));
            mob.setDropChance(EquipmentSlot.HEAD, 0.0F);
        }
    }

    /** 攻击力加成（原作 AttributeModifier，UUID 全族共用同一枚，名称 Halloween Attack Damage Boost）。 */
    public static void applyDamageBoost(Mob mob, double amount) {
        if (!isHalloween()) {
            return;
        }
        AttributeInstance attack = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack == null) {
            return;
        }
        attack.addOrReplacePermanentModifier(new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "halloween_attack_damage_boost"),
                amount, AttributeModifier.Operation.ADD_VALUE));
    }

    /** 原作里给修饰符预留的固定 UUID，保留用于存档对齐。 */
    public static final UUID HALLOWEEN_UUID = UUID.fromString("648D7064-6A60-4F59-8ABE-C2C23A6DD7A9");
}
