package com.shinoow.abyssalcraft.common.world;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.enchantment.ACEnchantmentHooks;
import com.shinoow.abyssalcraft.config.ACConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * 黑暗领域相关事件（原作 {@code AbyssalCraftEventHooks#darkRealm}，LivingUpdateEvent 里的两段逻辑）。
 *
 * <ol>
 *   <li><b>奥莫索掉底传送</b>：玩家在 {@code omothol} 维度里 {@code posY <= 0} 时，
 *       先给「抗性 80 tick / 255 级 + 失明 20 tick」，再送到 {@code dark_realm}，
 *       落点是同 X/Z、Y = 80（原作 {@code TeleporterDarkRealm#placeInPortal}）。</li>
 *   <li><b>黑暗领域里冒黑烟</b>：非玩家、且不属于阴影生物（原作 {@code CreatureAttribute.SHADOW}，
 *       本仓用 {@code abyssalcraft:shadow_mobs} 实体标签等价表达）的生物，每 tick 冒一缕黑烟。
 *       受 {@code darkRealmSmokeParticles} 与 {@code particleEntity} 两个开关共同控制（原作同样套两层）。</li>
 * </ol>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class DarkRealmHooks {

    /** 原作传送落点高度。 */
    private static final double DARK_REALM_ARRIVAL_Y = 80.0D;

    private DarkRealmHooks() {}

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity living) || !(living.level() instanceof ServerLevel server)) {
            return;
        }
        if (living instanceof ServerPlayer player) {
            omotholBottomTransfer(player, server);
            return;
        }
        spawnDarkRealmSmoke(living, server);
    }

    /** 奥莫索掉到底 → 黑暗领域（原作 {@code AbyssalCraftEventHooks:237-244}）。返回是否真的送走了。 */
    public static boolean omotholBottomTransfer(ServerPlayer player, ServerLevel server) {
        if (!server.dimension().equals(ACDimensionIds.OMOTHOL) || player.getY() > 0.0D) {
            return false;
        }
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 255));
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20));
        ServerLevel darkRealm = server.getServer().getLevel(ACDimensionIds.DARK_REALM);
        if (darkRealm == null) {
            return false;
        }
        player.teleportTo(darkRealm,
                net.minecraft.util.Mth.floor(player.getX()), DARK_REALM_ARRIVAL_Y,
                net.minecraft.util.Mth.floor(player.getZ()),
                player.getYRot(), player.getXRot());
        return true;
    }

    /** 黑暗领域里非阴影生物冒黑烟（原作 {@code AbyssalCraftEventHooks:246-251} + {@code ParticleUtil#spawnShadowParticles}）。 */
    private static void spawnDarkRealmSmoke(LivingEntity living, ServerLevel server) {
        if (!ACConfig.darkRealmSmokeParticles() || !ACConfig.particleEntity()) {
            return;
        }
        if (!server.dimension().equals(ACDimensionIds.DARK_REALM)) {
            return;
        }
        if (living instanceof Player || ACEnchantmentHooks.isShadow(living)) {
            return;
        }
        double x = living.getX() + (living.getRandom().nextDouble() - 0.5D) * living.getBbWidth();
        double y = living.getY() + living.getRandom().nextDouble() * living.getBbHeight();
        double z = living.getZ() + (living.getRandom().nextDouble() - 0.5D) * living.getBbWidth();
        server.sendParticles(ParticleTypes.SMOKE, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    /** 供探针使用：判断某生物是否会因为身处黑暗领域而冒烟。 */
    public static boolean shouldSmoke(LivingEntity living) {
        if (!ACConfig.darkRealmSmokeParticles() || !ACConfig.particleEntity()) {
            return false;
        }
        if (!living.level().dimension().equals(ACDimensionIds.DARK_REALM)) {
            return false;
        }
        return !(living instanceof Player) && !ACEnchantmentHooks.isShadow(living);
    }

    /** 供探针使用：判断某玩家是否已满足「奥莫索掉底」。 */
    public static boolean belowOmothol(Player player, Level level) {
        return level.dimension().equals(ACDimensionIds.OMOTHOL) && player.getY() <= 0.0D;
    }
}
