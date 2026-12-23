package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.item.ItemAntidote;
import com.shinoow.abyssalcraft.registry.ACEffects;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 反物质效果与解药自检（{@code -Peffectprobe=true}）。
 *
 * <p>三个用例：① 普通僵尸挂反物质 → 被打死后转成反物质僵尸；
 * ② 穿埃萨修胸甲的玩家挂反物质 → 不掉血；③ 挂着珊瑚瘟疫的玩家喝珊瑚解药 →
 * 瘟疫消失、解药效果挂上、剩余次数从 10 变 9。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class EffectProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.effectprobe");

    private static int startedTick = -1;
    private static int phase = -1;
    private static boolean planted;
    private static ServerLevel level;
    private static FakePlayer fake;
    private static Zombie zombie;
    private static int antiBefore;

    private EffectProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (ENABLED) {
            startedTick = event.getServer().getTickCount();
        }
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        MinecraftServer server = event.getServer();
        int t = server.getTickCount() - startedTick;
        level = server.overworld();
        if (t < 60 || phase == 2) {
            return;
        }
        if (phase < 0) {
            phase = 0;
            plant();
            return;
        }
        if (phase == 0 && t >= 140) {
            phase = 1;
            verifyAntimatter(server);
            return;
        }
        if (phase == 1) {
            phase = 2;
            verifyAntidote();
            server.halt(false);
        }
    }

    private static void plant() {
        BlockPos spawn = level.getSharedSpawnPos();
        BlockPos zombiePos = new BlockPos((spawn.getX() >> 4 << 4) + 8, spawn.getY(), (spawn.getZ() >> 4 << 4) + 10);
        antiBefore = countAntiZombies(zombiePos);
        zombie = EntityType.ZOMBIE.create(level);
        if (zombie != null) {
            zombie.moveTo(zombiePos.getX() + 0.5D, zombiePos.getY(), zombiePos.getZ() + 0.5D, 0.0F, 0.0F);
            zombie.setPersistenceRequired();
            level.addFreshEntity(zombie);
            zombie.addEffect(new MobEffectInstance(ACEffects.ANTIMATTER, 100));
        } else {
            AbyssalCraft.LOGGER.error("[EFFECT] 僵尸生成失败");
        }

        fake = FakePlayerFactory.getMinecraft(level);
        fake.moveTo(zombiePos.getX() + 0.5D, zombiePos.getY(), zombiePos.getZ() + 3.5D, 0.0F, 0.0F);
        level.addFreshEntity(fake);
        fake.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ACItems.ETHAXIUM_CHESTPLATE.get()));
        fake.setHealth(fake.getMaxHealth());
        fake.addEffect(new MobEffectInstance(ACEffects.ANTIMATTER, 100));
        AbyssalCraft.LOGGER.info("[EFFECT] 布场 僵尸={} 反物质僵尸(前)={} 假人血量={}/{}",
                zombie == null ? "null" : zombie.blockPosition(), antiBefore, fake.getHealth(), fake.getMaxHealth());
    }

    private static void verifyAntimatter(MinecraftServer server) {
        boolean zombieGone = zombie == null || zombie.isRemoved() || zombie.isDeadOrDying();
        int antiNow = countAntiZombies(zombie == null ? level.getSharedSpawnPos() : zombie.blockPosition());
        boolean converted = antiNow > antiBefore;
        boolean immune = fake.getHealth() >= fake.getMaxHealth() - 0.001F;
        AbyssalCraft.LOGGER.info("[EFFECT] 反物质 僵尸已死={} 反物质僵尸={}（原 {}→{}） 胸甲免疫血量={}/{} => {}",
                zombieGone, converted, antiBefore, antiNow, fake.getHealth(), fake.getMaxHealth(),
                zombieGone && converted && immune ? "OK" : "BAD");

        // 清掉假人身上的反物质，进入解药用例
        fake.removeEffect(ACEffects.ANTIMATTER);
    }

    private static void verifyAntidote() {
        fake.addEffect(new MobEffectInstance(ACEffects.CORALIUM_PLAGUE, 400, 0));
        boolean hadPlague = fake.hasEffect(ACEffects.CORALIUM_PLAGUE);

        ItemStack antidote = new ItemStack(ACItems.CORALIUM_ANTIDOTE.get());
        int before = ItemAntidote.contents(antidote);
        ItemStack result = antidote.getItem().finishUsingItem(antidote, level, fake);
        int after = ItemAntidote.contents(result);
        boolean plagueGone = !fake.hasEffect(ACEffects.CORALIUM_PLAGUE);
        boolean marked = fake.hasEffect(ACEffects.CORALIUM_ANTIDOTE);
        boolean counted = before == 10 && after == 9;
        AbyssalCraft.LOGGER.info("[EFFECT] 解药 挂瘟疫={} 喝后瘟疫={} 解药标记={} 剩余次数 {}→{} => {}",
                hadPlague, !plagueGone, marked, before, after,
                hadPlague && plagueGone && marked && counted ? "OK" : "BAD");
    }

    private static int countAntiZombies(BlockPos center) {
        List<com.shinoow.abyssalcraft.common.entity.anti.EntityAntiZombie> found = level.getEntities(
                ACEntities.ANTI_ZOMBIE.get(),
                new net.minecraft.world.phys.AABB(center).inflate(24.0D), LivingEntity::isAlive);
        return found.size();
    }
}
