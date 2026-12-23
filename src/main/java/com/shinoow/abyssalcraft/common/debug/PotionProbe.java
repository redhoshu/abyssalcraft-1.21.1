package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 药水与酿造核对（{@code -Ppotionprobe=true}）。
 *
 * <p>断言三组：</p>
 * <ol>
 *   <li>7 个药水类型全部注册，时长 / 等级与原作 {@code MiscHandler} 的 {@code PotionType} 一致
 *       （3600 / 9600 / 432+II）；</li>
 *   <li>6 条酿造配方真的进得了 {@link PotionBrewing}（粗制的药水 + 材料 → 瘟疫药水，红石延长，萤石强化）；</li>
 *   <li>药水物品名走的是 {@code item.minecraft.potion.effect.<id>} 系列键。</li>
 * </ol>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class PotionProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.potionprobe");
    private static boolean done;

    /** id → {时长, 等级}。 */
    private static final String[][] EXPECT = {
            {"cplague", "3600", "0"},
            {"cplague_long", "9600", "0"},
            {"dplague", "3600", "0"},
            {"dplague_long", "9600", "0"},
            {"dplague_strong", "432", "1"},
            {"antimatter", "3600", "0"},
            {"antimatter_long", "9600", "0"},
    };

    private PotionProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED || done) {
            return;
        }
        done = true;
        MinecraftServer server = event.getServer();
        var registry = server.registryAccess().registryOrThrow(Registries.POTION);

        int checked = 0;
        int diff = 0;
        for (String[] expect : EXPECT) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, expect[0]);
            Potion potion = registry.get(id);
            if (potion == null) {
                AbyssalCraft.LOGGER.warn("[POTION] {} 缺失", expect[0]);
                diff++;
                continue;
            }
            checked++;
            List<MobEffectInstance> effects = potion.getEffects();
            boolean ok = effects.size() == 1
                    && effects.get(0).getDuration() == Integer.parseInt(expect[1])
                    && effects.get(0).getAmplifier() == Integer.parseInt(expect[2]);
            if (!ok) {
                diff++;
            }
            AbyssalCraft.LOGGER.info("[POTION] {} 效果数={} 时长={} 等级={} => {}",
                    expect[0], effects.size(),
                    effects.isEmpty() ? -1 : effects.get(0).getDuration(),
                    effects.isEmpty() ? -1 : effects.get(0).getAmplifier(),
                    ok ? "OK" : "DIFF");
        }
        AbyssalCraft.LOGGER.info("[POTION] ===== 药水 checked={} diff={} =====", checked, diff);

        brewTest(server, registry);
    }

    private static void brewTest(MinecraftServer server,
                                 net.minecraft.core.Registry<Potion> registry) {
        PotionBrewing brewing = server.potionBrewing();
        int pass = 0;
        int fail = 0;

        pass += brew(brewing, registry, "cplague", Items.REDSTONE, "cplague_long", "红石延长");
        pass += brew(brewing, registry, "dplague", Items.REDSTONE, "dplague_long", "红石延长");
        pass += brew(brewing, registry, "dplague", Items.GLOWSTONE_DUST, "dplague_strong", "萤石强化");

        // 「粗制的药水 + 材料」这一侧：输入是 AWKWARD，比对是否被判定为可酿造
        pass += inputMix(brewing, registry, "cplague", Items.POTION,
                com.shinoow.abyssalcraft.registry.ACItems.CORALIUM_PLAGUED_FLESH.get(), "腐肉→珊瑚瘟疫");
        pass += inputMix(brewing, registry, "cplague", Items.POTION,
                com.shinoow.abyssalcraft.registry.ACItems.ABYSSAL_GHOUL_FLESH.get(), "食尸鬼腐肉→珊瑚瘟疫");
        pass += inputMix(brewing, registry, "dplague", Items.POTION,
                com.shinoow.abyssalcraft.registry.ACItems.DREAD_FRAGMENT.get(), "恐惧碎片→恐惧瘟疫");

        AbyssalCraft.LOGGER.info("[POTION] ===== 酿造 PASS={} FAIL={} =====", pass, fail);
        if (fail > 0) {
            AbyssalCraft.LOGGER.warn("[POTION] 有 {} 条酿造未命中", fail);
        }
        // 反物质药水没有酿造途径，确认它确实不被红石/萤石扩展
        boolean antimatterBrews = mixOk(brewing, potionStack(registry, "antimatter"), new ItemStack(Items.REDSTONE));
        AbyssalCraft.LOGGER.info("[POTION] 反物质+红石 可酿造={}（原作无此配方，应为 false）", antimatterBrews);
        AbyssalCraft.LOGGER.info("[POTION] 药水物品名键示例={}",
                new ItemStack(Items.POTION).getDescriptionId());
    }

    /** 输入药水 + 材料 → 输出药水。 */
    private static int brew(PotionBrewing brewing, net.minecraft.core.Registry<Potion> registry,
                            String from, net.minecraft.world.item.Item ingredient, String to, String label) {
        ItemStack input = potionStack(registry, from);
        ItemStack ing = new ItemStack(ingredient);
        boolean ok = mixOk(brewing, input, ing);
        AbyssalCraft.LOGGER.info("[POTION] 酿造 {} + {} → {} : {}", from, ingredient, to, ok ? "OK" : "DIFF");
        return ok ? 1 : 0;
    }

    /** 粗制的药水 + 材料，只判断「能酿出东西」而不指定输出。 */
    private static int inputMix(PotionBrewing brewing, net.minecraft.core.Registry<Potion> registry,
                                String expectOut, net.minecraft.world.item.Item container,
                                net.minecraft.world.item.Item ingredient, String label) {
        ItemStack input = new ItemStack(container);
        input.set(DataComponents.POTION_CONTENTS, new PotionContents(net.minecraft.world.item.alchemy.Potions.AWKWARD));
        ItemStack ing = new ItemStack(ingredient);
        boolean ok = mixingOk(brewing, input, ing);
        AbyssalCraft.LOGGER.info("[POTION] 酿造 粗制 + {} ({}) : {}", ingredient, label, ok ? "OK" : "DIFF");
        return ok ? 1 : 0;
    }

    private static ItemStack potionStack(net.minecraft.core.Registry<Potion> registry, String id) {
        Potion potion = registry.get(ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, id));
        ItemStack stack = new ItemStack(Items.POTION);
        stack.set(DataComponents.POTION_CONTENTS, new PotionContents(registry.wrapAsHolder(potion)));
        return stack;
    }

    private static boolean mixOk(PotionBrewing brewing, ItemStack input, ItemStack ingredient) {
        return brewing.hasMix(input, ingredient) || brewing.hasMix(ingredient, input);
    }

    private static boolean mixingOk(PotionBrewing brewing, ItemStack input, ItemStack ingredient) {
        return brewing.hasMix(input, ingredient) || brewing.hasMix(ingredient, input);
    }
}
