package com.shinoow.abyssalcraft.common.network;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** 网络通道：书内刻录台 / 石板 / 水晶袋 / 扰乱通知。 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class ACNetwork {

    private ACNetwork() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(OpenSpellbookPayload.TYPE, OpenSpellbookPayload.STREAM_CODEC,
                OpenSpellbookPayload::handle);
        registrar.playToServer(TabletActionPayload.TYPE, TabletActionPayload.STREAM_CODEC,
                TabletActionPayload::handle);
        registrar.playToServer(CageCapturePayload.TYPE, CageCapturePayload.STREAM_CODEC,
                CageCapturePayload::handle);
        // 扰乱发生时的客户端通知（原作 sendDisruption -> DisruptionMessage，发整个维度）。
        registrar.playToClient(DisruptionPayload.TYPE, DisruptionPayload.STREAM_CODEC,
                DisruptionPayload::handle);
    }
}
