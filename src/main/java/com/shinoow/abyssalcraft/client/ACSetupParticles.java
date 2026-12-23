package com.shinoow.abyssalcraft.client;

import com.shinoow.abyssalcraft.client.particle.BlueFlameParticle;
import com.shinoow.abyssalcraft.client.particle.PEStreamParticle;
import com.shinoow.abyssalcraft.registry.ACParticles;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/** 客户端粒子工厂注册（原作 {@code ClientProxy#spawnParticle("BlueFlame", ...)} 的对应实现）。 */
public final class ACSetupParticles {

    private ACSetupParticles() {
    }

    public static void register(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ACParticles.BLUE_FLAME.get(), BlueFlameParticle.Provider::new);
        event.registerSpriteSet(ACParticles.PE_STREAM.get(), PEStreamParticle.Provider::new);
    }
}
