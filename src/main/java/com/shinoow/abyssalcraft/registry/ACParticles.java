package com.shinoow.abyssalcraft.registry;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 自定义粒子（原作唯一一个自绘粒子：{@code BlueFlameParticle}，贴图 {@code particles/blueflame}）。
 * <p>祭坛作法时四角、灵魂祭坛开启时、仪式基座上都用它。</p>
 */
public final class ACParticles {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, AbyssalCraft.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BLUE_FLAME =
            PARTICLE_TYPES.register("blue_flame", () -> new SimpleParticleType(false));

    /** 能量流（原作 {@code PEStreamParticleFX}，四种颜色随机）。 */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PE_STREAM =
            PARTICLE_TYPES.register("pe_stream", () -> new SimpleParticleType(false));

    private ACParticles() {
    }

    public static void register(IEventBus modBus) {
        PARTICLE_TYPES.register(modBus);
    }
}
