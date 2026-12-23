package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.armor.ArmorPotionEffects;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.projectile.Arrow;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 第 20 批自检：护甲药水效果 + 修格斯弹射物免疫（{@code -Parmorprobe=true}）。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class ArmorPotionProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.armorprobe");

    private static int pass;
    private static int fail;
    private static int startedTick = -1;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (ENABLED) {
            startedTick = event.getServer().getTickCount();
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0 || event.getServer().getTickCount() - startedTick < 40) {
            return;
        }
        startedTick = -1;
        ServerLevel level = event.getServer().overworld();
        try {
            checkDepths(level);
            checkDreadium(level);
            checkAbyssalnite(level);
            checkEthaxium(level);
            checkSwitch(level);
            checkShoggothProjectile(level);
            checkAntiliquid(level);
            checkLiquidCoralium(level);
            checkPlague(level);
        } catch (Throwable t) {
            AbyssalCraft.LOGGER.error("[ARMOR] 探针异常", t);
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[ARMOR] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
        event.getServer().halt(false);
    }

    private static void checkDepths(ServerLevel level) {
        Player p = fresh(level);
        equip(p, ACItems.DEPTHS_HELMET.get(), ACItems.DEPTHS_CHESTPLATE.get(),
                ACItems.DEPTHS_LEGGINGS.get(), ACItems.DEPTHS_BOOTS.get());
        ArmorPotionEffects.applyFor(p);
        check("depths_water_breathing", has(p, MobEffects.WATER_BREATHING, 0));
        check("depths_night_vision", has(p, MobEffects.NIGHT_VISION, 0));
        check("depths_resistance", has(p, MobEffects.DAMAGE_RESISTANCE, 0));
        check("depths_jump_1", has(p, MobEffects.JUMP, 1));
        check("depths_speed_1", has(p, MobEffects.MOVEMENT_SPEED, 1));
    }

    private static void checkDreadium(ServerLevel level) {
        Player p = fresh(level);
        equip(p, ACItems.DREADIUM_SAMURAI_HELMET.get(), ACItems.DREADIUM_SAMURAI_CHESTPLATE.get(),
                ACItems.DREADIUM_SAMURAI_LEGGINGS.get(), ACItems.DREADIUM_SAMURAI_BOOTS.get());
        ArmorPotionEffects.applyFor(p);
        check("dread_night_vision", has(p, MobEffects.NIGHT_VISION, 0));
        check("dread_resistance", has(p, MobEffects.DAMAGE_RESISTANCE, 0));
        check("dread_strength", has(p, MobEffects.DAMAGE_BOOST, 0));
        check("dread_fire_res_1", has(p, MobEffects.FIRE_RESISTANCE, 1));
        check("dread_speed_1", has(p, MobEffects.MOVEMENT_SPEED, 1));
    }

    private static void checkAbyssalnite(ServerLevel level) {
        Player p = fresh(level);
        equip(p, ACItems.ABYSSALNITE_HELMET.get(), null, null, ACItems.ABYSSALNITE_BOOTS.get());
        ArmorPotionEffects.applyFor(p);
        check("abyssalnite_water_breathing", has(p, MobEffects.WATER_BREATHING, 0));
        check("abyssalnite_speed_0", has(p, MobEffects.MOVEMENT_SPEED, 0));
        check("abyssalnite_no_resistance", !p.hasEffect(MobEffects.DAMAGE_RESISTANCE));
    }

    private static void checkEthaxium(ServerLevel level) {
        Player p = fresh(level);
        equip(p, ACItems.ETHAXIUM_HELMET.get(), ACItems.ETHAXIUM_CHESTPLATE.get(),
                ACItems.ETHAXIUM_LEGGINGS.get(), ACItems.ETHAXIUM_BOOTS.get());
        p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 0));
        p.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 0));
        p.setRemainingFireTicks(100);
        ArmorPotionEffects.applyFor(p);
        check("ethaxium_hunger_cleared", !p.hasEffect(MobEffects.HUNGER));
        check("ethaxium_poison_cleared", !p.hasEffect(MobEffects.POISON));
        check("ethaxium_fire_res_2", has(p, MobEffects.FIRE_RESISTANCE, 2));
    }

    private static void checkSwitch(ServerLevel level) {
        ACConfig.ARMOR_POTION_EFFECTS.set(false);
        Player p = fresh(level);
        equip(p, ACItems.DEPTHS_HELMET.get(), ACItems.DEPTHS_CHESTPLATE.get(),
                ACItems.DEPTHS_LEGGINGS.get(), ACItems.DEPTHS_BOOTS.get());
        ArmorPotionEffects.applyFor(p);
        check("switch_off_no_effects", !p.hasEffect(MobEffects.WATER_BREATHING)
                && !p.hasEffect(MobEffects.DAMAGE_RESISTANCE));
        ACConfig.ARMOR_POTION_EFFECTS.set(true);
    }

    private static void checkShoggothProjectile(ServerLevel level) {
        BlockPos pos = level.getSharedSpawnPos().offset(40, 2, 40);
        level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
        var shoggoth = ACEntities.SHOGGOTH.get().create(level);
        if (shoggoth == null) {
            check("shoggoth_created", false);
            return;
        }
        shoggoth.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(shoggoth);
        float before = shoggoth.getHealth();
        Arrow arrow = new Arrow(level, pos.getX(), pos.getY() + 1, pos.getZ(), new ItemStack(Items.ARROW), null);
        boolean hurtImmune = shoggoth.hurt(level.damageSources().arrow(arrow, null), 5.0F);
        check("shoggoth_projectile_immune", !hurtImmune && shoggoth.getHealth() == before);

        ACConfig.NO_PROJECTILE_DAMAGE_IMMUNITY.set(true);
        boolean hurtNow = shoggoth.hurt(level.damageSources().arrow(arrow, null), 5.0F);
        check("shoggoth_projectile_when_disabled", hurtNow && shoggoth.getHealth() < before);
        ACConfig.NO_PROJECTILE_DAMAGE_IMMUNITY.set(false);
    }

    private static void checkAntiliquid(ServerLevel level) {
        Player p = fresh(level);
        com.shinoow.abyssalcraft.common.block.AntiwaterBlock.applyContact(level, p);
        boolean all = p.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && p.hasEffect(MobEffects.BLINDNESS)
                && p.hasEffect(MobEffects.WEAKNESS) && p.hasEffect(MobEffects.HUNGER)
                && p.hasEffect(MobEffects.NIGHT_VISION);
        check("antiliquid_five_effects", all);

        net.minecraft.world.entity.item.ItemEntity item = new net.minecraft.world.entity.item.ItemEntity(
                level, p.getX(), p.getY(), p.getZ(), new ItemStack(Items.STONE));
        level.addFreshEntity(item);
        com.shinoow.abyssalcraft.common.block.AntiwaterBlock.applyContact(level, item);
        check("antiliquid_item_discarded", item.isRemoved());
    }
    private static void tickLiquid(ServerLevel level, BlockPos pos) {
        ((com.shinoow.abyssalcraft.common.block.BlockLiquidCoralium)
                com.shinoow.abyssalcraft.registry.ACBlocks.LIQUID_CORALIUM.get()).tickTransmute(level, pos);
    }
    private static void checkLiquidCoralium(ServerLevel level) {
        // 海洋保护开着时，放在海洋群系的液态珊瑚会当场变圆石，掩盖后续转化；这里临时放开
        com.shinoow.abyssalcraft.config.ACConfig.OCEANIC_CORALIUM_POLLUTION.set(true);
        BlockPos pos = level.getSharedSpawnPos().offset(60, 20, 60);
        level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    level.setBlockAndUpdate(pos.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                }
            }
        }

        // 石头 → 荒原石
        level.setBlockAndUpdate(pos, com.shinoow.abyssalcraft.registry.ACBlocks.LIQUID_CORALIUM.get().defaultBlockState());
        BlockPos stonePos = pos.offset(0, 1, 0);
        level.setBlockAndUpdate(stonePos, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        tickLiquid(level, pos);
        check("coralium_stone_to_abyssal_stone", level.getBlockState(stonePos)
                .is(com.shinoow.abyssalcraft.registry.ACBlocks.ABYSSAL_STONE.get()));

        // 圆石 → 荒原圆石
        BlockPos cobblePos = pos.offset(1, 0, 0);
        level.setBlockAndUpdate(cobblePos, net.minecraft.world.level.block.Blocks.COBBLESTONE.defaultBlockState());
        tickLiquid(level, pos);
        check("coralium_cobble_to_abyssal_cobble", level.getBlockState(cobblePos)
                .is(com.shinoow.abyssalcraft.registry.ACBlocks.ABYSSAL_COBBLESTONE.get()));

        // 青金石矿 → 荒原硝石矿
        BlockPos lapisPos = pos.offset(0, 0, 1);
        level.setBlockAndUpdate(lapisPos, net.minecraft.world.level.block.Blocks.LAPIS_ORE.defaultBlockState());
        tickLiquid(level, pos);
        check("coralium_lapis_to_nitre", level.getBlockState(lapisPos)
                .is(com.shinoow.abyssalcraft.registry.ACBlocks.ABYSSAL_NITRE_ORE.get()));

        // 水 → 液态珊瑚
        BlockPos waterPos = pos.offset(-1, 0, 0);
        level.setBlockAndUpdate(waterPos, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState());
        tickLiquid(level, pos);
        check("coralium_water_to_coralium", level.getBlockState(waterPos)
                .is(com.shinoow.abyssalcraft.registry.ACBlocks.LIQUID_CORALIUM.get()));

        // 关掉 shouldSpread 后不再转化
        com.shinoow.abyssalcraft.config.ACConfig.LIQUID_CORALIUM_TRANSMUTATION.set(false);
        BlockPos stonePos2 = pos.offset(0, -1, 0);
        level.setBlockAndUpdate(stonePos2, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        tickLiquid(level, pos);
        check("coralium_switch_off", level.getBlockState(stonePos2)
                .is(net.minecraft.world.level.block.Blocks.STONE));
        com.shinoow.abyssalcraft.config.ACConfig.LIQUID_CORALIUM_TRANSMUTATION.set(true);
        com.shinoow.abyssalcraft.config.ACConfig.OCEANIC_CORALIUM_POLLUTION.set(false);
    }
    private static void checkPlague(ServerLevel level) {
        BlockPos base = level.getSharedSpawnPos().offset(6, 2, 12);
        level.getChunk(base.getX() >> 4, base.getZ() >> 4);

        // 液态珊瑚给非珊瑚生物挂珊瑚瘟疫
        Player p = fresh(level);
        p.moveTo(base.getX() + 0.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
        com.shinoow.abyssalcraft.common.block.BlockLiquidCoralium.applyCoraliumContact(p);
        check("coralium_plague_on_contact",
                p.hasEffect(com.shinoow.abyssalcraft.registry.ACEffects.CORALIUM_PLAGUE));

        // 护甲清瘟疫：珊瑚板甲头盔
        equip(p, ACItems.PLATED_CORALIUM_HELMET.get(), null, null, null);
        ArmorPotionEffects.applyFor(p);
        check("armor_clears_coralium_plague",
                !p.hasEffect(com.shinoow.abyssalcraft.registry.ACEffects.CORALIUM_PLAGUE));

        // 瘟疫扩散（关掉药水云 → 必走人传人分支）
        com.shinoow.abyssalcraft.config.ACConfig.NO_PLAGUE_POTION_CLOUDS.set(true);
        var pig1 = net.minecraft.world.entity.EntityType.PIG.create(level);
        var pig2 = net.minecraft.world.entity.EntityType.PIG.create(level);
        if (pig1 != null && pig2 != null) {
            pig1.moveTo(base.getX() + 0.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
            pig2.moveTo(base.getX() + 2.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(pig1);
            level.addFreshEntity(pig2);
            pig1.addEffect(new MobEffectInstance(
                    com.shinoow.abyssalcraft.registry.ACEffects.CORALIUM_PLAGUE, 400));
            pig1.hurt(level.damageSources().genericKill(), 1000.0F);
            check("plague_spreads_on_death", pig2.hasEffect(
                    com.shinoow.abyssalcraft.registry.ACEffects.CORALIUM_PLAGUE));
            pig2.discard();
        } else {
            check("plague_spreads_on_death", false);
        }
        com.shinoow.abyssalcraft.config.ACConfig.NO_PLAGUE_POTION_CLOUDS.set(false);
    }
    private static Player fresh(ServerLevel level) {
        BlockPos spawn = level.getSharedSpawnPos();
        level.getChunk(spawn.getX() >> 4, spawn.getZ() >> 4);
        FakePlayer p = FakePlayerFactory.getMinecraft(level);
        p.removeAllEffects();
        p.setRemainingFireTicks(0);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                p.setItemSlot(slot, ItemStack.EMPTY);
            }
        }
        for (ItemStack st : p.getInventory().items) {
            st.setCount(0);
        }
        p.moveTo(spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D, 0.0F, 0.0F);
        return p;
    }

    private static void equip(Player p, Item head, Item chest, Item legs, Item feet) {
        set(p, EquipmentSlot.HEAD, head);
        set(p, EquipmentSlot.CHEST, chest);
        set(p, EquipmentSlot.LEGS, legs);
        set(p, EquipmentSlot.FEET, feet);
    }

    private static void set(Player p, EquipmentSlot slot, Item item) {
        p.setItemSlot(slot, item == null ? ItemStack.EMPTY : new ItemStack(item));
    }

    private static boolean has(Player p, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, int amp) {
        MobEffectInstance inst = p.getEffect(effect);
        return inst != null && inst.getAmplifier() == amp;
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            ++pass;
            AbyssalCraft.LOGGER.info("[ARMOR][PASS] {}", name);
        } else {
            ++fail;
            AbyssalCraft.LOGGER.error("[ARMOR][FAIL] {}", name);
        }
    }

    private ArmorPotionProbe() {}
}
