package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 食物数值与食用效果核对（{@code -Pfoodprobe=true}）。
 *
 * <p>原作三套食物类的 nutrition / saturation 与 onFoodEaten 效果逐条断言：先核 FoodProperties，
 * 再用假玩家真的吃一口，把挂上的效果拼成 effect:duration:amplifier 串比对。假玩家名字不匹配原作的
 * 两个彩蛋名，所以走的是「非珊瑚眷属」分支。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class FoodProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.foodprobe");
    private static boolean done;

    /** id 营养 饱和修正 期望效果串 */
    private static final String[][] EXPECT = {
            {"corflesh", "2", "0.1", "hunger:600:1|coralium_plague:600:0|nausea:600:0"},
            {"abyssal_ghoul_flesh", "2", "0.1", "hunger:600:1|coralium_plague:600:0|nausea:600:0"},
            {"anticorflesh", "0", "0.0", "saturation:600:1|regeneration:600:0"},
            {"anti_ghoul_flesh", "0", "0.0", "saturation:600:1|regeneration:600:0"},
            {"ghoul_flesh", "2", "0.1", "hunger:600:1|nausea:600:0"},
            {"dreaded_ghoul_flesh", "2", "0.1", "hunger:600:1|dread_plague:600:0|nausea:600:0"},
            {"omotholflesh", "3", "0.3",
                    "weakness:100:0|hunger:400:1|nausea:300:0|blindness:40:0|night_vision:40:0"},
            {"shadow_ghoul_flesh", "2", "0.1",
                    "hunger:600:1|nausea:600:0|blindness:600:0|night_vision:600:0"},
            {"antiflesh", "0", "0.0", "saturation:600:1"},
            {"antispidereye", "0", "0.0", "regeneration:400:0"},
            {"antibeef", "0", "0.0", "hunger:600:1"},
            {"antipork", "0", "0.0", "hunger:600:1"},
            {"antichicken", "0", "0.0", "hunger:600:1"},
            {"generic_meat", "4", "0.4", ""},
            {"cooked_generic_meat", "9", "0.9", ""},
    };

    private FoodProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED || done) {
            return;
        }
        done = true;
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        var fake = FakePlayerFactory.getMinecraft(level);

        int checked = 0;
        int diff = 0;
        for (String[] expect : EXPECT) {
            String id = expect[0];
            Item item = BuiltInRegistries.ITEM.get(
                    ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, id));
            ItemStack probeStack = new ItemStack(item);
            FoodProperties food = probeStack.get(DataComponents.FOOD);
            if (food == null) {
                AbyssalCraft.LOGGER.warn("[FOOD] {} 没有食物属性", id);
                diff++;
                continue;
            }
            checked++;
            int nutrition = food.nutrition();
            // FoodProperties#saturation() 返回「营养 × 修正 × 2」的实际值，原作构造参数是修正值
            float saturation = food.saturation();
            float modifier = nutrition == 0 ? 0.0F : saturation / (nutrition * 2.0F);
            boolean statsOk = nutrition == Integer.parseInt(expect[1])
                    && Math.abs(modifier - Float.parseFloat(expect[2])) < 1.0E-3F;

            fake.removeAllEffects();
            ItemStack eaten = new ItemStack(item);
            eaten.finishUsingItem(level, fake);
            List<String> got = new ArrayList<>();
            for (MobEffectInstance instance : fake.getActiveEffects()) {
                got.add(effectId(instance) + ":" + instance.getDuration() + ":" + instance.getAmplifier());
            }
            got.sort(String::compareTo);
            String gotStr = String.join("|", got);
            List<String> want = new ArrayList<>();
            if (!expect[3].isEmpty()) {
                want.addAll(Arrays.asList(expect[3].split("\\|")));
            }
            want.sort(String::compareTo);
            String wantStr = String.join("|", want);
            boolean effectsOk = gotStr.equals(wantStr);
            if (!statsOk || !effectsOk) {
                diff++;
            }
            AbyssalCraft.LOGGER.info("[FOOD] {} 营养={} 饱和={} 效果=[{}] => {}",
                    id, nutrition, saturation, gotStr, statsOk && effectsOk ? "OK" : "DIFF");
            if (!effectsOk) {
                AbyssalCraft.LOGGER.warn("[FOOD] {} 期望效果=[{}]", id, wantStr);
            }
        }
        AbyssalCraft.LOGGER.info("[FOOD] ===== 食物 checked={} diff={} =====", checked, diff);

        boolean wolfFood = BuiltInRegistries.ITEM.wrapAsHolder(BuiltInRegistries.ITEM.get(
                        ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "generic_meat")))
                .is(net.minecraft.tags.ItemTags.WOLF_FOOD);
        AbyssalCraft.LOGGER.info("[FOOD] generic_meat 在 #minecraft:wolf_food = {}", wolfFood);
    }

    private static String effectId(MobEffectInstance instance) {
        if (instance.getEffect().is(com.shinoow.abyssalcraft.registry.ACEffects.CORALIUM_PLAGUE)) {
            return "coralium_plague";
        }
        if (instance.getEffect().is(com.shinoow.abyssalcraft.registry.ACEffects.DREAD_PLAGUE)) {
            return "dread_plague";
        }
        return BuiltInRegistries.MOB_EFFECT.getKey(instance.getEffect().value()).getPath().toLowerCase(Locale.ROOT);
    }
}
