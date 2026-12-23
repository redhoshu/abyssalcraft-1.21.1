package com.shinoow.abyssalcraft.common.enchantment;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

/**
 * 原作 5 个附魔的生效点（1:1 对应 1.12.2 的 5 个 {@code Enchantment} 子类）。
 * <p>
 * 1.21.1 的 {@link Enchantment} 是 final record，只能靠数据包定义 + 事件钩子实现行为，
 * 因此这里承接原作中写在附魔类里的两个被动效果：
 * <ul>
 *   <li>{@code iron_wall}（原作 {@code EnchantmentIronWall#onUserHurt}）：穿在胸口的护甲被打时
 *       把受击者的 motionX/Y/Z 清零，也就是完全免疫击退。</li>
 *   <li>{@code blinding_light}（原作 {@code AbyssalCraftEventHooks} 暗影伤害分支）：举盾吃到暗影生物
 *       的伤害时，盾牌按 2 倍伤害掉耐久，本次伤害归零。</li>
 * </ul>
 * {@code light_pierce} 走数据包的 {@code minecraft:damage} 效果（等同原作
 * {@code calcDamageByCreature}：对暗影生物每级 +2.5），{@code sapping} / {@code multi_rend}
 * 在 {@code ItemStaffOfRending} 里结算。
 */
public final class ACEnchantmentHooks {

    public static final ResourceKey<Enchantment> LIGHT_PIERCE = key("light_pierce");
    public static final ResourceKey<Enchantment> IRON_WALL = key("iron_wall");
    public static final ResourceKey<Enchantment> SAPPING = key("sapping");
    public static final ResourceKey<Enchantment> MULTI_REND = key("multi_rend");
    public static final ResourceKey<Enchantment> BLINDING_LIGHT = key("blinding_light");

    /** 原作 {@code AbyssalCraftAPI.SHADOW} 的生物属性在 1.21.1 用实体类型标签表达。 */
    public static final TagKey<EntityType<?>> SHADOW_MOBS =
            TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,
                    ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "shadow_mobs"));

    private ACEnchantmentHooks() {}

    private static ResourceKey<Enchantment> key(String path) {
        return ResourceKey.create(net.minecraft.core.registries.Registries.ENCHANTMENT,
                ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, path));
    }

    /** 读某件物品上某个附魔的等级；没有就是 0。 */
    public static int level(ItemStack stack, ResourceKey<Enchantment> enchantment) {
        if (stack.isEmpty()) {
            return 0;
        }
        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (Holder<Enchantment> holder : enchantments.keySet()) {
            if (holder.is(enchantment)) {
                return enchantments.getLevel(holder);
            }
        }
        return 0;
    }

    public static boolean isShadow(Entity entity) {
        return entity != null && entity.getType().is(SHADOW_MOBS);
    }

    /**
     * 耀眼之光：举盾挡下暗影生物的攻击时，盾牌按原作承受双倍耐久损耗。
     * <p>
     * 1.21.1 里格挡发生在伤害事件之前（被格挡的伤害根本不会进 {@code LivingIncomingDamageEvent}），
     * 所以必须挂在 {@code LivingShieldBlockEvent} 上，不能沿用 1.12 的 LivingHurtEvent 写法。
     */
    public static void onShieldBlock(net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) {
            return;
        }
        if (Boolean.getBoolean("abyssalcraft.enchantprobe")) {
            AbyssalCraft.LOGGER.info("[ENCHTEST] 格挡事件 实体={} 伤害来源={} 真的挡住={} 挡下={} 盾损={} 暗影={} 附魔={}",
                    entity.getName().getString(), event.getDamageSource().getEntity(), event.getBlocked(),
                    event.getBlockedDamage(), event.shieldDamage(),
                    isShadow(event.getDamageSource().getEntity()),
                    level(entity.getUseItem(), BLINDING_LIGHT));
        }
        if (!event.getBlocked()) {
            return;
        }
        if (!isShadow(event.getDamageSource().getEntity())
                && !isShadow(event.getDamageSource().getDirectEntity())) {
            return;
        }
        ItemStack shield = entity.getUseItem();
        if (shield.isEmpty() || level(shield, BLINDING_LIGHT) <= 0) {
            return;
        }
        // 原作 1:1：暗影伤害被盾完全挡下（伤害归零），盾牌承受 2 倍耐久损耗。
        float blocked = Math.max(event.getOriginalBlockedDamage(), event.getBlockedDamage());
        event.setBlockedDamage(0.0F);
        event.setShieldDamage(Math.max(event.shieldDamage(), 1.0F) * 2.0F);
        shield.hurtAndBreak((int) (blocked * 2.0F), entity, EquipmentSlot.OFFHAND);
    }

    /** 铁壁：胸口护甲带 iron_wall 时，受击不产生任何击退。 */
    public static void onKnockback(LivingKnockBackEvent event) {
        if (!(event.getEntity() instanceof LivingEntity living)) {
            return;
        }
        ItemStack chest = living.getItemBySlot(EquipmentSlot.CHEST);
        if (level(chest, IRON_WALL) > 0) {
            event.setStrength(0.0F);
        }
    }
}
