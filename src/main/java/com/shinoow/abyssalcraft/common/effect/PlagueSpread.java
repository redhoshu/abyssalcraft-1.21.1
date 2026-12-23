package com.shinoow.abyssalcraft.common.effect;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.entity.ICoraliumEntity;
import com.shinoow.abyssalcraft.api.entity.IDreadEntity;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEffects;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * 瘟疫扩散，1:1 对应原作 {@code PlagueEventHandler#onDeath}：
 * <p>
 * 带瘟疫的生物死亡时：
 * <ul>
 *   <li>90% 概率（且没关 {@code no_potion_clouds}）在原地生成一团瘟疫药水云；</li>
 *   <li>否则把瘟疫传染给 6×2×6 格内、距离平方 &lt; 32、能中状态且不属于对应种族免疫的生物，
 *       传染时长按 {@code (1 - 距离/8) * 原时长} 折算，低于 20 tick 不传染。</li>
 * </ul>
 * 原作在净化过的群系（{@code purged}）里直接不扩散，这里同样跳过。
 *
 * <p>注意：原作那个 90% 的判断是 {@code nextFloat() > 0.1} —— 也就是"大概率出云"，
 * 只有 10% 才走人传人分支，这里照抄，没有改成直觉上的反比例。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class PlagueSpread {

    private PlagueSpread() {}

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        Level level = entity.level();
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (isPurged(level, entity)) {
            return;
        }
        handle(serverLevel, entity, ACEffects.CORALIUM_PLAGUE, false);
        handle(serverLevel, entity, ACEffects.DREAD_PLAGUE, true);
    }

    private static void handle(ServerLevel level, LivingEntity dead, Holder<MobEffect> plague, boolean dread) {
        MobEffectInstance own = dead.getEffect(plague);
        if (own == null) {
            return;
        }
        boolean cloud = dead.getRandom().nextFloat() > 0.1F && !ACConfig.noPlaguePotionClouds();
        if (cloud) {
            AreaEffectCloud aec = new AreaEffectCloud(level, dead.getX(), dead.getY(), dead.getZ());
            aec.setRadius(3.0F);
            aec.setDuration(600);
            aec.addEffect(new MobEffectInstance(plague, Math.max(own.getDuration(), 200), own.getAmplifier()));
            level.addFreshEntity(aec);
            return;
        }
        AABB box = dead.getBoundingBox().inflate(6.0D, 2.0D, 6.0D);
        List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class, box);
        for (LivingEntity target : nearby) {
            if (target == dead) {
                continue;
            }
            if (dread ? target instanceof IDreadEntity : target instanceof ICoraliumEntity) {
                continue;
            }
            double distSq = dead.distanceToSqr(target);
            if (distSq >= 32.0D) {
                continue;
            }
            double factor = 1.0D - Math.sqrt(distSq) / 8.0D;
            int duration = (int) (factor * own.getDuration() + 0.5D);
            if (duration > 20) {
                target.addEffect(new MobEffectInstance(plague, duration, own.getAmplifier(),
                        own.isAmbient(), own.isVisible()));
            }
        }
    }

    /** 原作：{@code world.getBiome(pos) == ACBiomes.purged} 时不扩散。 */
    private static boolean isPurged(Level level, LivingEntity entity) {
        return level.getBiome(entity.blockPosition()).unwrapKey()
                .map(key -> key.location().getPath().equals("purged"))
                .orElse(false);
    }
}
