package com.shinoow.abyssalcraft.common.item;

import com.shinoow.abyssalcraft.api.rending.Rending;
import com.shinoow.abyssalcraft.api.rending.RendingRegistry;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 撕裂之杖（原作 {@code common/items/ItemStaffOfRending}）。
 * <p>
 * 对准生物右键，按 {@code tier + 1} 的量往对应能量槽里灌；槽满即产出一件物品并清空该槽。
 * 原作把能量写在 {@code "energy"+type} 的 NBT 整数里，1.21 改存
 * {@link DataComponents#CUSTOM_DATA}，键名保持不变，方便跨版本继承存档。
 */
public class ItemStaffOfRending extends Item {

    private static final double REACH = 50.0D;

    private final int tier;

    public ItemStaffOfRending(Properties properties, int tier) {
        super(properties.stacksTo(1));
        this.tier = tier;
    }

    /** 原作 {@code isEnchantable}：单手堆叠 1 的法杖可附魔，附魔性 5 × (tier + 1)。 */
    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return 5 * (this.tier + 1);
    }

    public int getTier() {
        return this.tier;
    }

    public int getDrainAmount() {
        return this.tier + 1;
    }

    /** 原作 {@code getDrainAmount(ItemStack)}：基础值 + 虹吸等级（0~3）。 */
    public int getDrainAmount(ItemStack stack) {
        return this.tier + 1 + net.minecraft.util.Mth.clamp(
                com.shinoow.abyssalcraft.common.enchantment.ACEnchantmentHooks.level(
                        stack, com.shinoow.abyssalcraft.common.enchantment.ACEnchantmentHooks.SAPPING),
                0, 3);
    }

    public int getEnergy(ItemStack stack, String type) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.getInt("energy" + type);
    }

    public void setEnergy(ItemStack stack, String type, int amount) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putInt("energy" + type, Math.max(0, amount));
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            LivingEntity target = findTarget(level, player);
            if (target != null) {
                boolean success = drain(stack, player, target);
                // 多重撕裂（原作 StaffOfRendingMessage#process）：主目标被撕裂成功时，
                // 对以它为中心 3 格内的其它生物各再撕裂一次。
                if (success && com.shinoow.abyssalcraft.common.enchantment.ACEnchantmentHooks.level(
                        stack, com.shinoow.abyssalcraft.common.enchantment.ACEnchantmentHooks.MULTI_REND) == 1) {
                    for (LivingEntity nearby : level.getEntitiesOfClass(LivingEntity.class,
                            target.getBoundingBox().inflate(3.0D),
                            candidate -> candidate != player && candidate != target
                                    && candidate.isAlive() && !candidate.isSpectator())) {
                        drain(stack, player, nearby);
                    }
                }
            }
        }

        // 槽满的条目在现场就结算，原作同样在右键时结算（不额外走容器 GUI）。
        if (!level.isClientSide) {
            for (Rending rending : RendingRegistry.instance().getRendings()) {
                int energy = getEnergy(stack, rending.getName());
                if (energy >= rending.getMaxEnergy()) {
                    setEnergy(stack, rending.getName(), energy - rending.getMaxEnergy());
                    ItemStack out = rending.getOutput();
                    if (!player.getInventory().add(out)) {
                        player.drop(out, false);
                    }
                }
            }
        }

        return InteractionResultHolder.pass(stack);
    }

    /**
     * 原作 {@code StaffOfRendingMessage#drain}：先对目标造成一次「抽取量」的玩家伤害，
     * 命中成功才给所有适用的条目各灌入抽取量（一次攻击只结算一次伤害，其余条目白拿能量）。
     *
     * @return 是否真的撕开（伤害命中）
     */
    private boolean drain(ItemStack stack, Player player, LivingEntity target) {
        List<Rending> applicable = new java.util.ArrayList<>();
        for (Rending rending : RendingRegistry.instance().getRendings()) {
            if (rending.matches(target)) {
                applicable.add(rending);
            }
        }
        if (applicable.isEmpty()) {
            return false;
        }

        int amount = getDrainAmount(stack);
        boolean success = target.hurt(player.damageSources().playerAttack(player), amount);
        if (!success) {
            return false;
        }

        for (Rending rending : applicable) {
            setEnergy(stack, rending.getName(), getEnergy(stack, rending.getName()) + amount);
        }

        player.level().playSound(null, target.blockPosition(), SoundEvents.SOUL_ESCAPE.value(),
                SoundSource.PLAYERS, 1.0F, 0.8F + player.getRandom().nextFloat() * 0.4F);
        if (player.level() instanceof ServerLevel server) {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL,
                    target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                    8, 0.25D, 0.35D, 0.25D, 0.02D);
        }
        player.swing(InteractionHand.MAIN_HAND, true);
        return true;
    }

    /** 沿准星方向找 50 格内最近的生物，命中盒略微放宽，和原作的 extended reach 一致。 */
    private static LivingEntity findTarget(Level level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(REACH));
        AABB search = new AABB(eye, end).inflate(1.0D);

        LivingEntity best = null;
        double bestDistance = REACH;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, search,
                candidate -> candidate != player && candidate.isAlive() && !candidate.isSpectator())) {
            Optional<Vec3> hit = entity.getBoundingBox().inflate(0.3D).clip(eye, end);
            if (hit.isEmpty()) {
                continue;
            }
            double distance = eye.distanceTo(hit.get());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = entity;
            }
        }
        return best;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        // 原作第一行是法杖等级，之后每类能量一行，格式 "%s: %d/%d"，全部默认色。
        tooltip.add(Component.translatable("tooltip.tiereditem.tier", this.tier));
        for (Rending rending : RendingRegistry.instance().getRendings()) {
            int energy = getEnergy(stack, rending.getName());
            tooltip.add(Component.translatable("tooltip.rending.energy",
                    Component.translatable("tooltip.drainstaff.energy." + rending.getName().toLowerCase()),
                    energy, rending.getMaxEnergy()));
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return this.tier >= 3;
    }
}
