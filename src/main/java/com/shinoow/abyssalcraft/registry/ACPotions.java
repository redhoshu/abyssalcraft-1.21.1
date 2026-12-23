package com.shinoow.abyssalcraft.registry;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 药水类型（原作 {@code MiscHandler} 里 7 个 {@code PotionType}）。
 *
 * <p>原作以 {@code PotionType} 注册，普通/延长/强化三个变体的时长与等级分别写死在构造参数里；1.21 改为
 * {@link Potion} 注册表项，效果与时长一一对应：</p>
 *
 * <ul>
 *   <li>{@code cplague} 珊瑚瘟疫 3600 tick</li>
 *   <li>{@code cplague_long} 珊瑚瘟疫 9600 tick（红石延长）</li>
 *   <li>{@code dplague} 恐惧瘟疫 3600 tick</li>
 *   <li>{@code dplague_long} 恐惧瘟疫 9600 tick（红石延长）</li>
 *   <li>{@code dplague_strong} 恐惧瘟疫 432 tick、等级 II（萤石强化）</li>
 *   <li>{@code antimatter} 反物质 3600 tick</li>
 *   <li>{@code antimatter_long} 反物质 9600 tick（红石延长）</li>
 * </ul>
 *
 * <p>药水颜色不需要单独指定：1.21 的 {@code PotionContents} 直接取效果自身的颜色，而三个效果的颜色
 * 已经按原作 {@code ACClientVars} 的 {@code 0x00FFFF} / {@code 0xAD1313} / {@code 0xFFFFFF} 设好。</p>
 */
public final class ACPotions {

    public static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(Registries.POTION, AbyssalCraft.MOD_ID);

    public static final DeferredHolder<Potion, Potion> CPLAGUE =
            potion("cplague", ACEffects.CORALIUM_PLAGUE, 3600, 0);
    public static final DeferredHolder<Potion, Potion> CPLAGUE_LONG =
            potion("cplague_long", ACEffects.CORALIUM_PLAGUE, 9600, 0);
    public static final DeferredHolder<Potion, Potion> DPLAGUE =
            potion("dplague", ACEffects.DREAD_PLAGUE, 3600, 0);
    public static final DeferredHolder<Potion, Potion> DPLAGUE_LONG =
            potion("dplague_long", ACEffects.DREAD_PLAGUE, 9600, 0);
    public static final DeferredHolder<Potion, Potion> DPLAGUE_STRONG =
            potion("dplague_strong", ACEffects.DREAD_PLAGUE, 432, 1);
    public static final DeferredHolder<Potion, Potion> ANTIMATTER =
            potion("antimatter", ACEffects.ANTIMATTER, 3600, 0);
    public static final DeferredHolder<Potion, Potion> ANTIMATTER_LONG =
            potion("antimatter_long", ACEffects.ANTIMATTER, 9600, 0);

    private ACPotions() {}

    private static DeferredHolder<Potion, Potion> potion(String name, Holder<MobEffect> effect,
                                                         int duration, int amplifier) {
        return POTIONS.register(name,
                () -> new Potion(name, new MobEffectInstance(effect, duration, amplifier)));
    }

    public static void register(IEventBus bus) {
        POTIONS.register(bus);
    }
}
