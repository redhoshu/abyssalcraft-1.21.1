package com.shinoow.abyssalcraft.client.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 开发期卷轴施法实测：真的走一遍「服务端收到右键包 → ItemScroll#use → 蓄力 → finishUsingItem → 施法」。
 * <p>
 * 用真实网络包而不用直接调方法，才能验证玩家按键到底会不会触发；用例覆盖三种情形：
 * 瞬发型（floating）、蓄力型（invisibility）、蓄力型 + 方块目标（mining）。
 * 日志关键字 {@code [SPELLTEST]}。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.CLIENT)
public final class SpellProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.spellprobe");

    private static int ticks = -1;
    private static boolean prepared;
    private static boolean finished;
    private static BlockPos watch;
    private static boolean watchWasSolid;

    private SpellProbe() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!ENABLED) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.player.connection == null) {
            return;
        }
        if (!prepared) {
            mc.player.connection.sendCommand("gamerule doDaylightCycle false");
            mc.player.connection.sendCommand("gamerule doWeatherCycle false");
            mc.player.connection.sendCommand("time set 6000");
            mc.player.connection.sendCommand("weather clear");
            mc.player.connection.sendCommand("kill @e[type=!player]");
            mc.player.connection.sendCommand("gamemode survival");
            prepared = true;
        }
        if (finished) {
            return;
        }
        ticks++;

        if (ticks == 60) {
            mc.player.connection.sendCommand("ac spell scroll floating");
            mc.player.connection.sendCommand("acpe fillhand 20000");
        } else if (ticks == 66) {
            swingAndUse(mc);
            AbyssalCraft.LOGGER.info("[SPELLTEST] floating sent (instant)");
        } else if (ticks == 90) {
            boolean lev = mc.player.hasEffect(MobEffects.LEVITATION);
            AbyssalCraft.LOGGER.info("[SPELLTEST] floating => levitation={} res={}", lev, lev ? "PASS" : "FAIL");
            mc.player.connection.sendCommand("ac spell scroll invisibility");
            mc.player.connection.sendCommand("acpe fillhand 20000");
        } else if (ticks == 96) {
            swingAndUse(mc);
            AbyssalCraft.LOGGER.info("[SPELLTEST] invisibility sent (charging)");
        } else if (ticks == 190) {
            boolean inv = mc.player.hasEffect(MobEffects.INVISIBILITY);
            AbyssalCraft.LOGGER.info("[SPELLTEST] invisibility => effect={} res={}", inv, inv ? "PASS" : "FAIL");
            mc.player.connection.sendCommand("ac spell scroll mining");
            mc.player.connection.sendCommand("acpe fillhand 20000");
            mc.player.setXRot(90.0F);
        } else if (ticks == 196) {
            watch = mc.player.blockPosition().below(2).immutable();
            watchWasSolid = !mc.level.getBlockState(watch).isAir();
            swingAndUse(mc);
            AbyssalCraft.LOGGER.info("[SPELLTEST] mining sent at {} solidBefore={}", watch, watchWasSolid);
        } else if (ticks == 290) {
            boolean nowAir = mc.level.getBlockState(watch).isAir();
            AbyssalCraft.LOGGER.info("[SPELLTEST] mining => blockNowAir={} solidBefore={} res={}",
                    nowAir, watchWasSolid, (watchWasSolid && nowAir) ? "PASS" : "FAIL");
            AbyssalCraft.LOGGER.info("[SPELLTEST] done");
            finished = true;
            mc.stop();
        }
    }

    /** 发真实的右键使用包（服务端会走 ItemScroll#use）。 */
    private static void swingAndUse(Minecraft mc) {
        mc.player.connection.send(new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, 0,
                mc.player.getYRot(), mc.player.getXRot()));
        mc.player.swing(InteractionHand.MAIN_HAND);
    }
}
