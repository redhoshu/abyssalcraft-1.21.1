package com.shinoow.abyssalcraft.common.item;

import com.shinoow.abyssalcraft.api.spell.ScrollType;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.spell.SpellKind;
import com.shinoow.abyssalcraft.registry.ACDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 法术卷轴，1:1 对照 1.12.2 的 {@code common/items/ItemScroll}。
 * <p>
 * 原作里法术不是死灵之书里的一页，而是刻在卷轴上的道具：书只负责「读」与「刻」（法术书界面），
 * 真正施法要把卷轴拿在手上右键。刻录信息存在 NBT 键 {@code "Spell"}（这里换成同名数据组件），
 * 施法时按卷轴等级校验法术需求，再从玩家随身的 PE 容器里扣能量。
 */
public class ItemScroll extends Item {

    private final ScrollType scrollType;

    public ItemScroll(Properties properties, ScrollType scrollType) {
        super(properties);
        this.scrollType = scrollType;
    }

    /** 原作 {@code IScroll#getScrollType}。 */
    public ScrollType getScrollType(ItemStack stack) {
        return this.scrollType;
    }

    /** 卷轴上刻着的法术 id；未刻录时返回 {@code null}。 */
    public static String getInscribedSpell(ItemStack stack) {
        String id = stack.get(ACDataComponents.SCROLL_SPELL.get());
        return id == null || id.isEmpty() ? null : id;
    }

    /** 把法术刻进卷轴（原作 {@code SpellRegistry#inscribeSpell}）。 */
    public static ItemStack inscribe(ItemStack stack, SpellKind spell) {
        ItemStack copy = stack.copyWithCount(1);
        copy.set(ACDataComponents.SCROLL_SPELL.get(), spell.id());
        return copy;
    }

    @Override
    public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        // 原作 ItemScroll#getMaxItemUseDuration：蓄力型法术 50 tick（2.5 秒），其余 0。
        SpellKind spell = inscribed(stack);
        return spell == null ? 0 : spell.useDuration();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        String spellId = getInscribedSpell(stack);
        if (Boolean.getBoolean("abyssalcraft.spellprobe")) {
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[SPELLTRACE] use() side={} spell={} dur={}",
                    level.isClientSide, spellId, getUseDuration(stack, player));
        }
        if (spellId == null) {
            // 原作里空卷轴右键也是「什么都不发生」，但玩家没有任何线索可循，所以这里补一条提示。
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.displayClientMessage(
                        Component.translatable("spell.abyssalcraft.scroll.blank"), true);
            }
            return InteractionResultHolder.pass(stack);
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            // 客户端：蓄力型法术要由服务端接管「按住」状态，这里返回 success 让客户端等到同步结果。
            return InteractionResultHolder.success(stack);
        }

        SpellKind spell = SpellKind.byId(spellId);
        if (spell == null) {
            serverPlayer.displayClientMessage(
                    Component.translatable("spell.abyssalcraft.scroll.unknown", spellId), true);
            return InteractionResultHolder.fail(stack);
        }

        if (spell.requiresCharging()) {
            // 原作 SpellUtils#castInstantSpell 的 else 分支：只进蓄力 + 冒三颗火星，PE 与等级留到真正施放时再校验。
            player.startUsingItem(hand);
            if (Boolean.getBoolean("abyssalcraft.spellprobe")) {
                com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[SPELLTRACE] started using, isUsing={} remaining={}",
                        player.isUsingItem(), player.getUseItemRemainingTicks());
            }
            for (int i = 0; i < 3; i++) {
                serverPlayer.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,
                        player.getX() + (player.getRandom().nextDouble() - 0.5D) * player.getBbWidth(),
                        player.getY() + 1.0D,
                        player.getZ() + (player.getRandom().nextDouble() - 0.5D) * player.getBbWidth(),
                        1, 0, 0, 0, 0);
            }
            return InteractionResultHolder.consume(stack);
        }

        return this.tryCast(serverPlayer, spell) ? InteractionResultHolder.success(stack)
                : InteractionResultHolder.fail(stack);
    }

    /** 原作 ItemScroll#onItemUseFinish → 蓄力型法术在这里真正放出去。 */
    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, net.minecraft.world.entity.LivingEntity entity) {
        if (Boolean.getBoolean("abyssalcraft.spellprobe")) {
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[SPELLTRACE] finishUsingItem side={} spell={}",
                    level.isClientSide, getInscribedSpell(stack));
        }
        if (entity instanceof ServerPlayer serverPlayer) {
            SpellKind spell = inscribed(stack);
            if (spell != null && spell.requiresCharging()) {
                this.tryCast(serverPlayer, spell);
            }
        }
        return stack;
    }

    /** 提前松手：原作也不施放（不扣 PE、不进冷却）。 */
    @Override
    public void releaseUsing(ItemStack stack, Level level, net.minecraft.world.entity.LivingEntity entity, int timeLeft) {
        // 有意留空，行为与原作一致。
    }

    @Override
    public void onUseTick(Level level, net.minecraft.world.entity.LivingEntity entity, ItemStack stack, int remaining) {
        if (Boolean.getBoolean("abyssalcraft.spellprobe")) {
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[SPELLTRACE] onUseTick side={} remaining={}",
                    level.isClientSide, remaining);
        }
    }

    private SpellKind inscribed(ItemStack stack) {
        String id = getInscribedSpell(stack);
        return id == null ? null : SpellKind.byId(id);
    }

    /** 只做「等级够不够 + PE 够不够」的前置校验，不够就提示并返回 false。 */
    boolean canPay(ServerPlayer player, SpellKind spell) {
        if (this.scrollType.getQuality() < spell.scrollType().getQuality()) {
            player.displayClientMessage(
                    Component.translatable("spell.abyssalcraft.scroll.too_weak"), true);
            return false;
        }
        // 原作 SpellUtils#hasEnoughPE 不认识创造模式：创造玩家没有 PE 容器一样放不出来。
        if (!findPEHolder(player, spell.peCost()).isEmpty()) {
            return true;
        }
        ItemStack holder = findPEHolder(player, 0.0F);
        float stored = holder.isEmpty() ? 0.0F : ItemPE.get(holder);
        player.displayClientMessage(
                Component.translatable("spell.abyssalcraft.not_enough_pe",
                        (int) stored, spell.peCost()), true);
        return false;
    }

    /** 实际的施法：校验 → 效果 → 扣 PE。原作没有冷却。 */
    private boolean tryCast(ServerPlayer player, SpellKind spell) {
        boolean trace = Boolean.getBoolean("abyssalcraft.spellprobe");
        if (!this.canPay(player, spell)) {
            if (trace) {
                com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[SPELLTRACE] tryCast {} blocked by canPay", spell.id());
            }
            return false;
        }
        boolean cast = spell.cast(player, this.scrollType);
        if (trace) {
            StringBuilder eff = new StringBuilder();
            for (var inst : player.getActiveEffects()) {
                eff.append(inst.getEffect().value().getDisplayName().getString()).append(' ');
            }
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info(
                    "[SPELLTRACE] tryCast {} castResult={} creative={} activeEffects=[{}]",
                    spell.id(), cast, player.isCreative(), eff.toString().trim());
        }
        if (!cast) {
            player.displayClientMessage(
                    Component.translatable("spell.abyssalcraft.no_target"), true);
            return false;
        }
        // 原作 drainPE 不看游戏模式：能放出来就一定从副手/快捷栏扣。
        ItemStack holder = findPEHolder(player, spell.peCost());
        if (!holder.isEmpty()) {
            ItemPE.drain(holder, spell.peCost());
        }
        return true;
    }

    /**
     * 原作 {@code SpellUtils#hasEnoughPE / drainPE}：只查「副手 + 快捷栏 0..8」，
     * 并要求那一件容器本身的能量就 ≥ 需求（不做跨容器拼凑）。
     */
    static ItemStack findPEHolder(Player player, float need) {
        ItemStack offhand = player.getOffhandItem();
        if (need <= 0.0F ? ItemPE.get(offhand) > 0.0F : ItemPE.get(offhand) >= need) {
            if (!offhand.isEmpty()) {
                return offhand;
            }
        }
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            float stored = ItemPE.get(stack);
            if (need <= 0.0F ? stored > 0.0F : stored >= need) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        // 原作 ItemScroll#addInformation 只有这一行：卷轴品质（GREATER=3、UNIQUE=4），
        // 刻了什么法术要靠死灵之书的「法术」页和 JEI 查，物品提示里不写。
        tooltip.add(Component.translatable("tooltip.tiereditem.tier", this.scrollType.getQuality()));
    }
}
