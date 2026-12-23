package com.shinoow.abyssalcraft.api.energy.disruption;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.DeityType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * 药水型扰乱（原作 {@code DisruptionPotion}）：给 16 格内所有生物挂一个 600 tick 的状态。
 * <p>
 * 原作先过一遍 {@code EntityUtil.isEntityImmune}——珊瑚 / 恐惧 / 反物质生物对自家瘟疫免疫。
 */
public class DisruptionPotion extends DisruptionEntry {

    private final Holder<MobEffect> effect;

    public DisruptionPotion(String unlocalizedName, DeityType deity, Holder<MobEffect> effect) {
        super(unlocalizedName, deity);
        this.effect = effect;
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class,
                net.minecraft.world.phys.AABB.encapsulatingFullBlocks(
                        pos.offset(-16, -16, -16), pos.offset(16, 16, 16)));
        for (LivingEntity entity : entities) {
            if (!immuneTo(entity)) {
                entity.addEffect(new MobEffectInstance(effect, 600));
            }
        }
    }

    /** 原作 {@code EntityUtil.isEntityImmune(entity, potion)}。 */
    private boolean immuneTo(LivingEntity entity) {
        if (effect.is(com.shinoow.abyssalcraft.registry.ACEffects.CORALIUM_PLAGUE)) {
            return entity instanceof com.shinoow.abyssalcraft.api.entity.ICoraliumEntity;
        }
        if (effect.is(com.shinoow.abyssalcraft.registry.ACEffects.DREAD_PLAGUE)) {
            return entity instanceof com.shinoow.abyssalcraft.api.entity.IDreadEntity;
        }
        if (effect.is(com.shinoow.abyssalcraft.registry.ACEffects.ANTIMATTER)) {
            return entity instanceof com.shinoow.abyssalcraft.api.entity.IAntiEntity;
        }
        return false;
    }
}
