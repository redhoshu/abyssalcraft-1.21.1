package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.block.BlockLiquidCoralium;
import com.shinoow.abyssalcraft.common.entity.EntityAbyssalZombie;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityDepthsGhoul;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACEffects;
import com.shinoow.abyssalcraft.registry.ACEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 42 批自检：三条「原作有、本仓缺」的配置行为接线——
 * 深渊僵尸/深层食尸鬼命中感染（{@code shouldInfect}）、液态珊瑚吞掉上方液体（{@code breakLogic}）。
 */
@EventBusSubscriber(modid = "abyssalcraft")
public final class PlagueInfectProbe {

    private static int pass;
    private static int fail;

    private PlagueInfectProbe() {
    }

    private static void expect(String name, boolean ok, String detail) {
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
        if (!Boolean.getBoolean("abyssalcraft.infectprobe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        System.out.println("[INFECT] ===== 第 42 批：感染 / 液态珊瑚 breakLogic =====");

        // ---------- 1. 深渊僵尸：配置关 → 不感染；配置开 → 感染 ----------
        EntityAbyssalZombie zombie = ACEntities.ABYSSAL_ZOMBIE.get().create(level);
        Pig pig = EntityType.PIG.create(level);
        if (zombie == null || pig == null) {
            expect("zombie_or_pig_created", false, "");
            summary();
            server.halt(false);
            return;
        }
        BlockPos base = new BlockPos(0, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, 0, 0) + 2, 0);
        zombie.moveTo(base.getX() + 0.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(zombie);

        boolean spreadDefault = ACConfig.CORALIUM_PLAGUE_SPREADING.get();
        ACConfig.CORALIUM_PLAGUE_SPREADING.set(false);
        pig.moveTo(base.getX() + 1.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(pig);
        zombie.doHurtTarget(pig);
        expect("zombie_no_infect_when_config_off", !pig.hasEffect(ACEffects.CORALIUM_PLAGUE),
                "hurt=" + (pig.getHealth() < 10.0F));

        pig.removeAllEffects();
        pig.setHealth(pig.getMaxHealth());
        pig.invulnerableTime = 0;   // 同一 tick 内连击要清无敌帧，否则第二下打空
        ACConfig.CORALIUM_PLAGUE_SPREADING.set(true);
        boolean zombieHit = zombie.doHurtTarget(pig);
        System.out.println("[DBG] zombieHit=" + zombieHit + " hp=" + pig.getHealth() + "/" + pig.getMaxHealth()
                + " alive=" + pig.isAlive() + " config=" + ACConfig.CORALIUM_PLAGUE_SPREADING.get()
                + " class=" + zombie.getClass().getName());
        expect("zombie_infects_when_config_on", pig.hasEffect(ACEffects.CORALIUM_PLAGUE),
                String.valueOf(pig.getEffect(ACEffects.CORALIUM_PLAGUE)));
        ACConfig.CORALIUM_PLAGUE_SPREADING.set(spreadDefault);

        // 珊瑚生物免疫（用真正的珊瑚生物：珊瑚鱿鱼）
        var squid = ACEntities.CORALIUM_SQUID.get().create(level);
        if (squid != null) {
            squid.moveTo(base.getX() + 2.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(squid);
            com.shinoow.abyssalcraft.common.entity.ACPlague.coralium(squid, 100);
            expect("coralium_plague_skips_coralium_entity", !squid.hasEffect(ACEffects.CORALIUM_PLAGUE),
                    "squid_effect=" + squid.hasEffect(ACEffects.CORALIUM_PLAGUE));
            squid.discard();
        }

        // Eldritch 一类（修格斯）同样免疫珊瑚瘟疫（原作 isEntityEldritch）
        var shoggoth = ACEntities.SHOGGOTH.get().create(level);
        if (shoggoth != null) {
            shoggoth.moveTo(base.getX() + 5.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(shoggoth);
            com.shinoow.abyssalcraft.common.entity.ACPlague.coralium(shoggoth, 100);
            expect("coralium_plague_skips_eldritch", !shoggoth.hasEffect(ACEffects.CORALIUM_PLAGUE),
                    "shoggoth_effect=" + shoggoth.hasEffect(ACEffects.CORALIUM_PLAGUE));
            shoggoth.discard();
        }

        // 配置免疫表：把 minecraft:pig 写进恐惧瘟疫免疫表，猪就不该被挂瘟疫
        var listedPig = EntityType.PIG.create(level);
        if (listedPig != null) {
            listedPig.moveTo(base.getX() + 6.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(listedPig);
            var originalList = new java.util.ArrayList<String>(ACConfig.strings(ACConfig.DREAD_PLAGUE_IMMUNITY_LIST));
            ACConfig.DREAD_PLAGUE_IMMUNITY_LIST.set(java.util.List.of("minecraft:pig"));
            com.shinoow.abyssalcraft.common.entity.ACPlague.dread(listedPig, 100);
            boolean skipped = !listedPig.hasEffect(ACEffects.DREAD_PLAGUE);
            ACConfig.DREAD_PLAGUE_IMMUNITY_LIST.set(originalList);
            com.shinoow.abyssalcraft.common.entity.ACPlague.dread(listedPig, 100);
            boolean appliedAfterReset = listedPig.hasEffect(ACEffects.DREAD_PLAGUE);
            expect("dread_plague_respects_config_immunity_list", skipped && appliedAfterReset,
                    "skipped=" + skipped + " applied_after_reset=" + appliedAfterReset);
            listedPig.discard();
        }

        // 液态珊瑚接触：普通生物中招、珊瑚生物不中招（原作 BlockCLiquid#onEntityCollision）
        var contactPig = EntityType.PIG.create(level);
        if (contactPig != null) {
            contactPig.moveTo(base.getX() + 7.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(contactPig);
            BlockLiquidCoralium.applyCoraliumContact(contactPig);
            boolean pigGot = contactPig.hasEffect(ACEffects.CORALIUM_PLAGUE);
            contactPig.discard();
            var contactSquid = ACEntities.CORALIUM_SQUID.get().create(level);
            boolean squidSkipped = true;
            if (contactSquid != null) {
                contactSquid.moveTo(base.getX() + 8.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
                level.addFreshEntity(contactSquid);
                BlockLiquidCoralium.applyCoraliumContact(contactSquid);
                squidSkipped = !contactSquid.hasEffect(ACEffects.CORALIUM_PLAGUE);
                contactSquid.discard();
            }
            expect("liquid_coralium_contact", pigGot && squidSkipped,
                    "pig=" + pigGot + " squid_skipped=" + squidSkipped);
        }

        // ---------- 2. 深层食尸鬼 onAttacking ----------
        EntityDepthsGhoul ghoul = ACEntities.DEPTHS_GHOUL.get().create(level);
        if (ghoul != null) {
            ghoul.moveTo(base.getX() + 3.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(ghoul);
            Pig pig2 = EntityType.PIG.create(level);
            if (pig2 != null) {
                pig2.moveTo(base.getX() + 4.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
                level.addFreshEntity(pig2);
                ACConfig.CORALIUM_PLAGUE_SPREADING.set(true);
                ghoul.onAttacking(pig2);
                expect("ghoul_infects_when_config_on", pig2.hasEffect(ACEffects.CORALIUM_PLAGUE), "");
                pig2.removeAllEffects();
                ACConfig.CORALIUM_PLAGUE_SPREADING.set(false);
                ghoul.onAttacking(pig2);
                expect("ghoul_no_infect_when_config_off", !pig2.hasEffect(ACEffects.CORALIUM_PLAGUE), "");
                ACConfig.CORALIUM_PLAGUE_SPREADING.set(spreadDefault);
                pig2.discard();
            }
            ghoul.discard();
        }

        // ---------- 3. 液态珊瑚：breakLogic 关 → 上方水不动；开 → 上方水被吞 ----------
        // 用 flag=2（只改方块、不触发邻居流体更新）保证摆出来的是干净的「液态珊瑚 + 上方一格水」
        BlockPos pool = new BlockPos(40, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, 40, 40) + 1, 40);
        level.setBlock(pool.below(), Blocks.STONE.defaultBlockState(), 2);
        level.setBlock(pool.above(2), Blocks.STONE.defaultBlockState(), 2);
        boolean physicsDefault = ACConfig.LIQUID_CORALIUM_PHYSICS.get();
        BlockLiquidCoralium liquid = ACBlocks.LIQUID_CORALIUM.get();

        ACConfig.LIQUID_CORALIUM_PHYSICS.set(false);
        level.setBlock(pool, liquid.defaultBlockState(), 2);
        level.setBlock(pool.above(), Blocks.WATER.defaultBlockState(), 2);
        liquid.tickTransmute(level, pool);
        expect("liquid_keeps_water_above_when_breaklogic_off",
                level.getBlockState(pool.above()).is(Blocks.WATER),
                level.getBlockState(pool).toString() + " / " + level.getBlockState(pool.above()).toString());

        level.setBlock(pool, liquid.defaultBlockState(), 2);
        level.setBlock(pool.above(), Blocks.WATER.defaultBlockState(), 2);
        ACConfig.LIQUID_CORALIUM_PHYSICS.set(true);
        System.out.println("[DBG] physics=" + ACConfig.LIQUID_CORALIUM_PHYSICS.get()
                + " source=" + level.getBlockState(pool).getFluidState().isSource()
                + " block=" + level.getBlockState(pool));
        liquid.tickTransmute(level, pool);
        expect("liquid_swallows_water_above_when_breaklogic_on",
                level.getBlockState(pool.above()).is(liquid),
                level.getBlockState(pool.above()).toString());
        ACConfig.LIQUID_CORALIUM_PHYSICS.set(physicsDefault);

        // ---------- 4. 近战命中登记：doHurtTarget 必须返回 true 且确实掉血 ----------
        var meleeZombie = ACEntities.ABYSSAL_ZOMBIE.get().create(level);
        var meleeTarget = EntityType.IRON_GOLEM.create(level);
        if (meleeZombie != null && meleeTarget != null) {
            meleeZombie.moveTo(base.getX() + 9.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
            meleeTarget.moveTo(base.getX() + 10.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(meleeZombie);
            level.addFreshEntity(meleeTarget);
            float before = meleeTarget.getHealth();
            meleeTarget.invulnerableTime = 0;
            boolean hit = meleeZombie.doHurtTarget(meleeTarget);
            float after = meleeTarget.getHealth();
            expect("melee_hit_registers", hit && after < before,
                    "returned=" + hit + " " + before + "->" + after);
            if (hit) {
                meleeTarget.setHealth(meleeTarget.getMaxHealth());
                meleeTarget.invulnerableTime = 0;
                float before2 = meleeTarget.getHealth();
                boolean hit2 = meleeZombie.doHurtTarget(meleeTarget);
                expect("melee_second_hit_registers", hit2 && meleeTarget.getHealth() < before2,
                        "returned=" + hit2 + " " + before2 + "->" + meleeTarget.getHealth());
            }
            meleeZombie.discard();
            meleeTarget.discard();
        }

        summary();
        server.halt(false);
    }

    private static void summary() {
        System.out.println("[SUMMARY] PASS=" + pass + " FAIL=" + fail);
        System.out.println("[INFECT] ===== 结束 =====");
    }
}
