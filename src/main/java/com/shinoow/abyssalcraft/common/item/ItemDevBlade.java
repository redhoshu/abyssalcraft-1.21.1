package com.shinoow.abyssalcraft.common.item;

import java.util.List;

import com.shinoow.abyssalcraft.common.entity.boss.EntityJzahar;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * 原作 {@code common/items/AbyssalCraftTool}（注册名 {@code devsword}，显示名「The Dev Blade」）。
 * <p>
 * 开发者彩蛋武器，行为逐条照搬：
 * <ul>
 *   <li>不可堆叠、不进创造物品栏（原作 {@code setCreativeTab(null)}）；</li>
 *   <li>名字是写死的深红「The Dev Blade」，不随语言变化；</li>
 *   <li>悬停两行固定文案；</li>
 *   <li>主手攻击力 500000、攻速修正 −2.4；</li>
 *   <li>右键格挡姿势，使用时长 0x11940（72000 tick）；</li>
 *   <li>右键瞬间对自身周围 40 格立方体内所有活体造成 50000 伤害；若命中 J'zahar，
 *       把玩家打回生存模式、让玩家打自己一下，并把 J'zahar 治疗到满血，同时在客户端聊天栏嘲讽一句
 *       “I really thought I could do that, didn't I?”。</li>
 * </ul>
 */
public class ItemDevBlade extends Item {

    /** 原作 {@code weaponDamage = 500000}。 */
    public static final double WEAPON_DAMAGE = 500000.0D;
    /** 原作 {@code getMaxItemUseDuration} 返回 0x11940。 */
    public static final int USE_DURATION = 0x11940;

    public ItemDevBlade(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        // 原作 getItemStackDisplayName 直接返回 TextFormatting.DARK_RED + "The Dev Blade"，不走语言文件。
        return Component.literal("The Dev Blade").withStyle(ChatFormatting.DARK_RED);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.devblade.1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.devblade.2").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return USE_DURATION;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);

        if (!level.isClientSide()) {
            AABB box = player.getBoundingBox().inflate(40.0D);
            for (Entity entity : level.getEntities(player, box)) {
                if (entity instanceof LivingEntity living && living.isAlive()) {
                    living.hurt(level.damageSources().playerAttack(player), 50000.0F);
                }
                if (entity instanceof EntityJzahar jzahar) {
                    if (player instanceof ServerPlayer serverPlayer) {
                        serverPlayer.setGameMode(GameType.SURVIVAL);
                    }
                    // 原作 attackTargetEntityWithCurrentItem(自己)：拿当前武器打自己一下
                    float selfDamage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
                    player.hurt(level.damageSources().playerAttack(player), selfDamage);
                    jzahar.setHealth(jzahar.getMaxHealth());
                    player.displayClientMessage(
                            Component.literal("I really thought I could do that, didn't I?"), false);
                }
            }
        }
        return InteractionResultHolder.pass(stack);
    }
}
