package com.shinoow.abyssalcraft.common.debug;

import java.lang.reflect.Method;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.demon.EntityEvilAnimal;
import com.shinoow.abyssalcraft.common.entity.demon.EntityEvilSheep;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACSounds;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.IShearable;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 56 批自检（{@code -Psoundprobe=true}）：实体音效与「邪恶动物剪毛」。
 * <p>
 * 这一批补的是原作里很明显、但本仓此前整族缺失的东西：恶魔/邪恶动物和一批反物质动物
 * **完全没声音**（没有 ambient / hurt / death，也没有脚步声），邪恶动物也不能用剪刀剪。
 * 探针直接建实体、用反射读 {@code getAmbientSound/getHurtSound/getDeathSound/getSoundVolume}，
 * 与写死的原作期望值比对。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class SoundProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.soundprobe");

    private static int pass;
    private static int fail;

    private SoundProbe() {
    }

    private record Case(EntityType<?> type, String amb, String hurt, String death) {}

    private static String id(SoundEvent e) {
        return e == null ? "null" : e.getLocation().toString();
    }

    private static String van(String path) {
        return "minecraft:" + path;
    }

    private static String ac(String path) {
        return AbyssalCraft.MOD_ID + ":" + path;
    }

    private static String itemId(ItemStack stack) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    private static void check(String label, String expected, String actual) {
        if (expected.equals(actual)) {
            pass++;
            AbyssalCraft.LOGGER.info("[SOUND] [PASS] {} = {}", label, actual);
        } else {
            fail++;
            AbyssalCraft.LOGGER.error("[SOUND] [FAIL] {} 期望 {} 实际 {}", label, expected, actual);
        }
    }

    private static void check(String label, boolean ok, String detail) {
        if (ok) {
            pass++;
            AbyssalCraft.LOGGER.info("[SOUND] [PASS] {} ({})", label, detail);
        } else {
            fail++;
            AbyssalCraft.LOGGER.error("[SOUND] [FAIL] {} ({})", label, detail);
        }
    }

    /** 反射调用实体上的 protected 方法（沿继承链找）。 */
    private static Object call(Object target, String name, Class<?> paramType, Object arg) {
        Class<?> c = target.getClass();
        while (c != null) {
            try {
                Method m = c.getDeclaredMethod(name, paramType == null ? new Class<?>[0] : new Class<?>[] {paramType});
                m.setAccessible(true);
                return paramType == null ? m.invoke(target) : m.invoke(target, arg);
            } catch (NoSuchMethodException ignored) {
                c = c.getSuperclass();
            } catch (Exception ex) {
                return null;
            }
        }
        return null;
    }

    private static String soundOf(Mob mob, String method, DamageSource source) {
        Object r = call(mob, method, source == null ? null : DamageSource.class, source);
        return id(r instanceof SoundEvent se ? se : null);
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        DamageSource generic = level.damageSources().generic();

        AbyssalCraft.LOGGER.info("[SOUND] ===== 实体音效 / 剪毛自检 =====");

        String ghastHurt = van("entity.ghast.hurt");
        Case[] cases = new Case[] {
                // 邪恶动物：普通动物音 + 挨打是恶魂
                new Case(ACEntities.EVIL_CHICKEN.get(), van("entity.chicken.ambient"), ghastHurt, van("entity.chicken.death")),
                new Case(ACEntities.EVIL_COW.get(), van("entity.cow.ambient"), ghastHurt, van("entity.cow.death")),
                new Case(ACEntities.EVIL_PIG.get(), van("entity.pig.ambient"), ghastHurt, van("entity.pig.death")),
                new Case(ACEntities.EVIL_SHEEP.get(), van("entity.sheep.ambient"), ghastHurt, van("entity.sheep.death")),
                // 恶魔动物：同上（音调另外断言 0.2）
                new Case(ACEntities.DEMON_CHICKEN.get(), van("entity.chicken.ambient"), ghastHurt, van("entity.chicken.death")),
                new Case(ACEntities.DEMON_COW.get(), van("entity.cow.ambient"), ghastHurt, van("entity.cow.death")),
                new Case(ACEntities.DEMON_PIG.get(), van("entity.pig.ambient"), ghastHurt, van("entity.pig.death")),
                new Case(ACEntities.DEMON_SHEEP.get(), van("entity.sheep.ambient"), ghastHurt, van("entity.sheep.death")),
                // 反物质动物：普通动物的全套三个音
                new Case(ACEntities.ANTI_CHICKEN.get(), van("entity.chicken.ambient"), van("entity.chicken.hurt"), van("entity.chicken.death")),
                new Case(ACEntities.ANTI_COW.get(), van("entity.cow.ambient"), van("entity.cow.hurt"), van("entity.cow.death")),
                new Case(ACEntities.ANTI_PIG.get(), van("entity.pig.ambient"), van("entity.pig.hurt"), van("entity.pig.death")),
                // 反苦力怕：没有 ambient，只有挨打/死亡
                new Case(ACEntities.ANTI_CREEPER.get(), "null", van("entity.creeper.hurt"), van("entity.creeper.death")),
                // 反玩家：只有挨打音（模组自定义）
                new Case(ACEntities.ANTI_PLAYER.get(), "null", ac("antiplayer.hurt"), van("entity.hostile.death")),
                // 查加罗斯之子：恐惧小怪三件套
                new Case(ACEntities.CHAGAROTH_SPAWN.get(), ac("dreadspawn.idle"), ac("dreadspawn.hit"), ac("dreadspawn.death")),
                // 末影龙小兵：末影龙两个音，没有独立死亡音
                new Case(ACEntities.DRAGON_MINION.get(), van("entity.ender_dragon.ambient"), van("entity.ender_dragon.hurt"), van("entity.hostile.death")),
                // 扎哈尔：烈焰人叫 + 末影龙挨打 + 凋灵死亡
                new Case(ACEntities.JZAHAR.get(), van("entity.blaze.ambient"), van("entity.ender_dragon.hurt"), van("entity.wither.death")),
                // 萨克索斯：烈焰人叫/挨打 + 自己的死亡音
                new Case(ACEntities.SACTHOTH.get(), van("entity.blaze.ambient"), van("entity.blaze.hurt"), ac("sacthoth.death")),
        };

        for (Case c : cases) {
            Mob mob = (Mob) c.type().create(level);
            if (mob == null) {
                fail++;
                AbyssalCraft.LOGGER.error("[SOUND] [FAIL] 无法创建实体 {}", c.type());
                continue;
            }
            String name = c.type().toShortString();
            check(name + ".ambient", c.amb(), soundOf(mob, "getAmbientSound", null));
            check(name + ".hurt", c.hurt(), soundOf(mob, "getHurtSound", generic));
            check(name + ".death", c.death(), soundOf(mob, "getDeathSound", null));
        }

        // Demon 音调固定 0.2
        for (EntityType<?> t : new EntityType<?>[] {ACEntities.DEMON_CHICKEN.get(), ACEntities.DEMON_COW.get(),
                ACEntities.DEMON_PIG.get(), ACEntities.DEMON_SHEEP.get()}) {
            Mob mob = (Mob) t.create(level);
            if (mob == null) {
                continue;
            }
            Object pitch = call(mob, "getVoicePitch", null, null);
            check(t.toShortString() + ".pitch", String.valueOf(0.2F), String.valueOf(pitch));
        }

        // 牛类音量 0.4（邪恶牛 / 恶魔牛 / 反牛）
        for (EntityType<?> t : new EntityType<?>[] {ACEntities.EVIL_COW.get(), ACEntities.DEMON_COW.get(),
                ACEntities.ANTI_COW.get()}) {
            Mob mob = (Mob) t.create(level);
            if (mob == null) {
                continue;
            }
            Object vol = call(mob, "getSoundVolume", null, null);
            check(t.toShortString() + ".volume", String.valueOf(0.4F), String.valueOf(vol));
        }

        // 邪恶动物可剪：IShearable + 掉的东西对得上
        String[][] shears = new String[][] {
                {"evil_chicken", "feather"},
                {"evil_cow", "leather"},
                {"evil_pig", "porkchop"},
                {"evil_sheep", "white_wool"},
        };
        EntityType<?>[] evilTypes = new EntityType<?>[] {ACEntities.EVIL_CHICKEN.get(), ACEntities.EVIL_COW.get(),
                ACEntities.EVIL_PIG.get(), ACEntities.EVIL_SHEEP.get()};
        for (int i = 0; i < evilTypes.length; i++) {
            Mob mob = (Mob) evilTypes[i].create(level);
            if (mob == null) {
                continue;
            }
            check("evil." + shears[i][0] + ".isShearable", mob instanceof IShearable,
                    mob.getClass().getSimpleName() + " instanceof IShearable=" + (mob instanceof IShearable));
            if (mob instanceof EntityEvilAnimal evil) {
                ItemStack drop = evil.getShearingDrop();
                String itemId = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(drop.getItem()).toString();
                check("evil." + shears[i][0] + ".shearingDrop", van(shears[i][1]), itemId);
            }
        }

        // 邪恶羊记仇后剪下来变成腐肉
        if (ACEntities.EVIL_SHEEP.get().create(level) instanceof EntityEvilSheep sheep) {
            check("evil_sheep.dropBeforeKill", van("white_wool"), itemId(sheep.getShearingDrop()));
            try {
                var uuidField = EntityEvilSheep.class.getDeclaredField("killedPlayerUUID");
                var nameField = EntityEvilSheep.class.getDeclaredField("killedPlayerName");
                uuidField.setAccessible(true);
                nameField.setAccessible(true);
                uuidField.set(sheep, java.util.UUID.randomUUID());
                nameField.set(sheep, "Steve");
                check("evil_sheep.dropAfterKill", van("rotten_flesh"), itemId(sheep.getShearingDrop()));
            } catch (Exception ex) {
                fail++;
                AbyssalCraft.LOGGER.error("[SOUND] [FAIL] 邪恶羊记仇字段反射失败: {}", ex.toString());
            }
        }

        // 反玩家副本的名字倒写规则（原作 invert）
        check("deathHooks.invert(Steve)", "Evets",
                com.shinoow.abyssalcraft.common.event.ACDeathHooks.invert("Steve"));
        check("deathHooks.invert(Shinoow)", "Woonihs",
                com.shinoow.abyssalcraft.common.event.ACDeathHooks.invert("Shinoow"));

        AbyssalCraft.LOGGER.info("[SOUND] [SUMMARY] PASS={} FAIL={}", pass, fail);
    }
}
