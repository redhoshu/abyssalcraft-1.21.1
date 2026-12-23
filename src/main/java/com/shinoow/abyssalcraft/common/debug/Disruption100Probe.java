package com.shinoow.abyssalcraft.common.debug;

import java.util.ArrayList;
import java.util.List;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.energy.DeityType;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionHandler;
import com.shinoow.abyssalcraft.api.event.ACDisruptionEvent;
import com.shinoow.abyssalcraft.common.network.DisruptionPayload;

import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 扰乱事件 / 客户端通知包 / 注册表内容自检（{@code -Pdisruption100probe=true}）。
 *
 * <p>对齐的原作事实（{@code DisruptionHandler#generateDisruption}、
 * {@code ACEvents.DisruptionEvent}、{@code InternalMethodHandler#sendDisruption}、
 * {@code AbyssalCrafting} 第 541–569 行）：</p>
 * <ul>
 *   <li>先抽签，再 post 可取消事件，被取消就不执行效果；</li>
 *   <li>发包写在 if 之外，取消与否都发，且是 {@code sendToDimension}（整维度）；</li>
 *   <li>注册表 27 条，{@code DisruptionMonolith} 在原作里被注释掉、从未注册；</li>
 *   <li>{@code disruptionFromName} 允许带/不带 {@code ac.disruption.} 前缀。</li>
 * </ul>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class Disruption100Probe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.disruption100probe");

    private static int checked;
    private static int diff;
    private static boolean cancelNext;

    private Disruption100Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        BlockPos pos = level.getSharedSpawnPos();
        DisruptionHandler handler = DisruptionHandler.instance();

        // 1) 注册表规模与 Monolith
        check("注册条数=27", handler.getDisruptions().size() == 27, String.valueOf(handler.getDisruptions().size()));
        check("monolith 未注册（原作注释掉）", handler.disruptionFromName("monolith") == null, "null 期望");
        check("fire 带前缀可查", handler.disruptionFromName("ac.disruption.fire") != null, "非 null 期望");
        check("fire 不带前缀可查",
                handler.disruptionFromName("ac.disruption.fire") == handler.disruptionFromName("fire"), "同一对象");

        // 2) 事件字段透传 + 可取消
        DisruptionEntry fire = handler.disruptionFromName("fire");
        List<Player> none = new ArrayList<>();
        ACDisruptionEvent probeEvent = new ACDisruptionEvent(DeityType.SHUBNIGGURATH, level, pos, none, fire);
        check("事件 deity", probeEvent.getDeityType() == DeityType.SHUBNIGGURATH, "SHUBNIGGURATH");
        check("事件 pos", probeEvent.getPos().equals(pos), pos.toString());
        check("事件 disruption", probeEvent.getDisruption() == fire, "fire");
        check("事件初态未取消", !probeEvent.isCanceled(), "false");

        NeoForge.EVENT_BUS.addListener(Disruption100Probe::onDisruption);
        NeoForge.EVENT_BUS.post(new ACDisruptionEvent(null, level, pos, none, fire));
        check("不取消时事件未被取消", !lastCanceled, "false");
        cancelNext = true;
        NeoForge.EVENT_BUS.post(new ACDisruptionEvent(null, level, pos, none, fire));
        check("取消时事件被标记", lastCanceled, "true");
        cancelNext = false;

        // 3) 取消后效果不执行（单条自定义条目，抽签必然命中）
        int[] hits = new int[1];
        DisruptionEntry spy = new DisruptionEntry("probSpy", null) {
            @Override
            public void disrupt(ServerLevel lvl, BlockPos p, List<net.minecraft.server.level.ServerPlayer> players) {
                hits[0]++;
            }
        };
        handler.clearForTesting();
        handler.registerDisruption(spy);

        handler.generateDisruption(null, level, pos, new ArrayList<>());
        check("未取消 -> 执行一次", hits[0] == 1, String.valueOf(hits[0]));

        cancelNext = true;
        handler.generateDisruption(null, level, pos, new ArrayList<>());
        check("取消 -> 不执行", hits[0] == 1, String.valueOf(hits[0]));
        cancelNext = false;

        // 4) 客户端通知包编解码往返
        DisruptionPayload original = new DisruptionPayload("SHUBNIGGURATH", "fire", pos);
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        DisruptionPayload.STREAM_CODEC.encode(buf, original);
        DisruptionPayload decoded = DisruptionPayload.STREAM_CODEC.decode(buf);
        check("包 deity", original.deity().equals(decoded.deity()), decoded.deity());
        check("包 name", original.name().equals(decoded.name()), decoded.name());
        check("包 pos", original.pos().equals(decoded.pos()), decoded.pos().toString());
        check("包 type id", DisruptionPayload.TYPE.id().toString().equals("abyssalcraft:disruption"),
                DisruptionPayload.TYPE.id().toString());

        // 5) 恢复正式注册表，供后续逻辑使用
        handler.clearForTesting();
        com.shinoow.abyssalcraft.api.energy.disruption.Disruptions.init();
        check("恢复后条数=27", handler.getDisruptions().size() == 27,
                String.valueOf(handler.getDisruptions().size()));

        NeoForge.EVENT_BUS.unregister(Disruption100Probe.class);
        AbyssalCraft.LOGGER.info("[T100] checked={} diff={}", checked, diff);
        server.halt(false);
    }

    private static boolean lastCanceled;

    private static void onDisruption(ACDisruptionEvent event) {
        if (cancelNext) {
            event.setCanceled(true);
        }
        lastCanceled = event.isCanceled();
    }

    private static void check(String label, boolean ok, String actual) {
        checked++;
        if (!ok) {
            diff++;
            AbyssalCraft.LOGGER.warn("[T100] DIFF {} 实际={}", label, actual);
        }
    }
}
