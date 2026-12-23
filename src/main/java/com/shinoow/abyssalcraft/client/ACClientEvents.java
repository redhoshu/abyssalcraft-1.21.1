package com.shinoow.abyssalcraft.client;

import com.shinoow.abyssalcraft.client.particle.PEStreamParticle;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

/** 客户端小事件：对齐原作 {@code AbyssalCraftClientEventHooks#onEntityJoin} 的粒子上限归零。 */
@EventBusSubscriber(modid = "abyssalcraft", value = Dist.CLIENT)
public final class ACClientEvents {

    private ACClientEvents() {
    }

    @SubscribeEvent
    public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        PEStreamParticle.resetLiveCount();
    }
}
