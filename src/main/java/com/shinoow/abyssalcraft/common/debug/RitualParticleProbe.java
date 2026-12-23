package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.ritual.NecronomiconRitual;
import com.shinoow.abyssalcraft.api.ritual.RitualParticle;
import com.shinoow.abyssalcraft.api.ritual.RitualRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.util.List;

/**
 * 第 39 批探针：仪式粒子类型是否逐条对齐原作那 15 处 {@code setRitualParticle}，
 * 以及两个自绘粒子（blue_flame / pe_stream）是否注册成功。
 * 启动参数 {@code -Pritualparticleprobe=true}。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class RitualParticleProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.ritualparticleprobe");
    private static int pass = 0;
    private static int fail = 0;

    private RitualParticleProbe() {
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            pass++;
            System.out.println("[PASS] " + name + (detail.isEmpty() ? "" : " -> " + detail));
        } else {
            fail++;
            System.out.println("[FAIL] " + name + (detail.isEmpty() ? "" : " -> " + detail));
        }
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        System.out.println("[RITUALPARTICLE] 开始核对仪式粒子映射");

        // 枚举顺序与原作 EnumRitualParticle 一致
        check("enum_order", List.of(RitualParticle.values()).equals(List.of(
                        RitualParticle.NONE, RitualParticle.ITEM, RitualParticle.SMOKE,
                        RitualParticle.ITEM_SMOKE_COMBO, RitualParticle.SMOKE_PILLARS,
                        RitualParticle.SPRINKLER, RitualParticle.PE_STREAM, RitualParticle.GLYPHS)),
                String.valueOf(java.util.Arrays.toString(RitualParticle.values())));

        MinecraftServer server = event.getServer();
        var particleRegistry = server.registryAccess().registryOrThrow(Registries.PARTICLE_TYPE);
        check("blue_flame_registered", particleRegistry.containsKey(ResourceLocation.fromNamespaceAndPath("abyssalcraft", "blue_flame")), "");
        check("pe_stream_registered", particleRegistry.containsKey(ResourceLocation.fromNamespaceAndPath("abyssalcraft", "pe_stream")), "");

        // 原作 NecronomiconTransformationRitual.setRitualParticle(PE_STREAM)
        expect("ethaxium", RitualParticle.PE_STREAM);
        // 原作 NecronomiconSummonRitual.setRitualParticle(SMOKE_PILLARS)
        expect("summonAsorah", RitualParticle.SMOKE_PILLARS);
        expect("summonSacthoth", RitualParticle.SMOKE_PILLARS);
        // 原作 NecronomiconEnchantmentRitual.setRitualParticle(GLYPHS)
        expect("massEnchantment", RitualParticle.GLYPHS);
        // 原作 NecronomiconHouseRitual.setRitualParticle(SPRINKLER)
        expect("house", RitualParticle.SPRINKLER);
        // 原作 corruption / curing / purging / infesting / weather 用 PE_STREAM
        expect("corruption", RitualParticle.PE_STREAM);
        expect("curing", RitualParticle.PE_STREAM);
        expect("purging", RitualParticle.PE_STREAM);
        expect("infesting", RitualParticle.PE_STREAM);
        expect("weather", RitualParticle.PE_STREAM);
        // 原作 portal / breeding / dreadSpawn / resurrection 用 SMOKE_PILLARS
        expect("portal", RitualParticle.SMOKE_PILLARS);
        expect("breeding", RitualParticle.SMOKE_PILLARS);
        expect("dreadSpawn", RitualParticle.SMOKE_PILLARS);
        expect("resurrection", RitualParticle.SMOKE_PILLARS);
        // 灌注仪式（NecronomiconInfusionRitual 构造器默认）→ ITEM_SMOKE_COMBO
        expect("powerStone", RitualParticle.ITEM_SMOKE_COMBO);
        expect("spiritAltar", RitualParticle.ITEM_SMOKE_COMBO);
        expect("transmutationGem", RitualParticle.ITEM_SMOKE_COMBO);
        expect("silverKey", RitualParticle.ITEM_SMOKE_COMBO);
        // 没被 special 覆盖的（卷轴类等）保持默认 ITEM
        expect("basicScroll", RitualParticle.ITEM);
        expect("lesserScroll", RitualParticle.ITEM);
        expect("minerScroll", RitualParticle.ITEM);
        expect("freedomScroll", RitualParticle.ITEM);

        System.out.println("[SUMMARY] 仪式粒子映射核对：PASS=" + pass + " FAIL=" + fail);
        server.halt(false);
    }

    private static void expect(String ritualId, RitualParticle expected) {
        NecronomiconRitual ritual = RitualRegistry.instance()
                .getById(ResourceLocation.fromNamespaceAndPath("abyssalcraft", lower(ritualId)));
        if (ritual == null) {
            check("particle_" + ritualId, false, "仪式不存在");
            return;
        }
        RitualParticle actual = ritual.getRitualParticle();
        check("particle_" + ritualId, actual == expected, "期望 " + expected + "，实际 " + actual);
    }

    private static String lower(String s) {
        return s.toLowerCase(java.util.Locale.ROOT);
    }
}
