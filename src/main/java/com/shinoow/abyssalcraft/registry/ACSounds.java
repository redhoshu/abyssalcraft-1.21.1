package com.shinoow.abyssalcraft.registry;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 音效注册表。
 * <p>
 * 原版音效集中在 {@code lib/ACSounds}，{@code sounds.json} 的键形如 {@code abyssalcraft:ghoul.normal.idle}。
 * 1.21.1 用 {@link SoundEvent#createVariableRangeEvent(ResourceLocation)} 构造，音频文件与 sounds.json 一并沿用原名。
 */
public final class ACSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, AbyssalCraft.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> GHOUL_AMBIENT = register("ghoul.normal.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> GHOUL_HURT = register("ghoul.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> GHOUL_DEATH = register("ghoul.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> GHOUL_PETE_AMBIENT = register("ghoul.pete.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> GHOUL_WILSON_AMBIENT = register("ghoul.wilson.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> GHOUL_ORANGE_AMBIENT = register("ghoul.orange.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ABYSSAL_ZOMBIE_AMBIENT = register("abyssalzombie.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ABYSSAL_ZOMBIE_HURT = register("abyssalzombie.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> ABYSSAL_ZOMBIE_DEATH = register("abyssalzombie.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHADOW_HURT = register("shadow.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHADOW_DEATH = register("shadow.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREADGUARD_AMBIENT = register("dreadguard.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREADGUARD_HURT = register("dreadguard.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREADGUARD_DEATH = register("dreadguard.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREADGUARD_BARF = register("dreadguard.barf");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREADSPAWN_AMBIENT = register("dreadspawn.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREADSPAWN_HURT = register("dreadspawn.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREADSPAWN_DEATH = register("dreadspawn.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHOGGOTH_AMBIENT = register("shoggoth.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHOGGOTH_HURT = register("shoggoth.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHOGGOTH_DEATH = register("shoggoth.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> REMNANT_SCREAM = register("remnant.scream");
    public static final DeferredHolder<SoundEvent, SoundEvent> REMNANT_YES = register("remnant.yes");
    public static final DeferredHolder<SoundEvent, SoundEvent> REMNANT_NO = register("remnant.no");
    public static final DeferredHolder<SoundEvent, SoundEvent> REMNANT_CHANT = register("remnant.priest.chant");

    // 以下为原作 sounds.json 的其余 20 个事件，1:1 补齐（J'zahar、萨库托斯、修格斯附加动作、吟唱、指南针等）
    public static final DeferredHolder<SoundEvent, SoundEvent> SACTOTH_DEATH = register("sacthoth.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHOGGOTH_STEP = register("shoggoth.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHOGGOTH_SHOOT = register("shoggoth.shoot");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHOGGOTH_CONSUME = register("shoggoth.consume");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHOGGOTH_BIRTH = register("shoggoth.birth");
    public static final DeferredHolder<SoundEvent, SoundEvent> JZAHAR_CHARGE = register("jzahar.charge");
    public static final DeferredHolder<SoundEvent, SoundEvent> JZAHAR_BLAST = register("jzahar.blast");
    public static final DeferredHolder<SoundEvent, SoundEvent> JZAHAR_SHOUT = register("jzahar.shout");
    public static final DeferredHolder<SoundEvent, SoundEvent> JZAHAR_EARTHQUAKE = register("jzahar.earthquake");
    public static final DeferredHolder<SoundEvent, SoundEvent> JZAHAR_IMPLOSION = register("jzahar.implosion");
    public static final DeferredHolder<SoundEvent, SoundEvent> JZAHAR_BLACK_HOLE = register("jzahar.black_hole");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHANT_CTHULHU = register("chant.cthulhu");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHANT_YOG_SOTHOTH_1 = register("chant.yog_sothoth_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHANT_YOG_SOTHOTH_2 = register("chant.yog_sothoth_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHANT_HASTUR_1 = register("chant.hastur_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHANT_HASTUR_2 = register("chant.hastur_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHANT_SLEEPING = register("chant.sleeping");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHANT_CTHUGHA = register("chant.cthugha");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANTIPLAYER_HURT = register("antiplayer.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> MISC_COMPASS = register("misc.compass");

    private ACSounds() {}

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, name)));
    }

    public static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }
}
