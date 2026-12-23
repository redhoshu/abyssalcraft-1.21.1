package com.shinoow.abyssalcraft.common.item;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * 瘟疫解药（原作 {@code common/items/ItemAntidote}）。
 * <p>
 * 喝一次要 2 秒，喝完先像牛奶一样清掉身上的全部效果，再挂上对应解药效果 60 秒；
 * 一瓶能用 10 次，最后一次喝完变成玻璃瓶，创造模式不消耗。剩余次数以
 * {@code Content} 存在自定义数据里，未写入时按 10 次算（与原作 NBT 语义一致）。
 */
public class ItemAntidote extends Item {

    /** 一瓶的可用次数（原作 content 从 9 递减到 0，等价于 10 次）。 */
    public static final int MAX_USES = 10;

    private static final String CONTENT = "Content";

    private final Holder<MobEffect> antidote;

    public ItemAntidote(Properties properties, Holder<MobEffect> antidote) {
        super(properties);
        this.antidote = antidote;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 40;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide) {
            // 原作先 curePotionEffects（等价于牛奶），再挂 1200 tick 的解药标记。
            entity.removeAllEffects();
            entity.addEffect(new MobEffectInstance(antidote, 1200));
        }
        boolean free = entity instanceof Player player && player.getAbilities().instabuild;
        if (!free && drink(stack) <= 0) {
            return new ItemStack(Items.GLASS_BOTTLE);
        }
        return stack;
    }

    /** 剩余次数；没有 {@code Content} 时为满瓶。 */
    public static int contents(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return MAX_USES;
        }
        CompoundTag tag = data.copyTag();
        return tag.contains(CONTENT) ? tag.getInt(CONTENT) : MAX_USES;
    }

    /** 喝一口，返回剩余次数。 */
    private static int drink(ItemStack stack) {
        int remaining = Math.max(0, contents(stack) - 1);
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = data == null ? new CompoundTag() : data.copyTag();
        tag.putInt(CONTENT, remaining);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return remaining;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.antidote.contents", contents(stack)));
    }
}
