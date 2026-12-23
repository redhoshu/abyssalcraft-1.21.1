package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import com.shinoow.abyssalcraft.common.entity.demon.EntityDemonPig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 拟态火焰 + 恶魔动物放火自检（{@code -Pmimicprobe=true}）。
 *
 * <p>原作 {@code BlockMimicFire} 是"改了三行的火"：tickRate=1、下雨立刻灭、扩散整段卡 20% 概率。
 * 配上 {@code EntityDemonAnimal} 的铺火、浇水浇灭、打火石点燃、CanBurn 存档，这一整套在本科
 * 之前完全不存在（配置项空接）。这条探针逐条跑一遍。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class MimicFireProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.mimicprobe");

    private static int pass;
    private static int fail;
    private static int startedTick = -1;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        startedTick = event.getServer().getTickCount();
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        if (event.getServer().getTickCount() - startedTick < 40) {
            return;
        }
        startedTick = -1;
        ServerLevel level = event.getServer().overworld();
        try {
            checkBlock(level);
            checkDemonAnimal(level);
        } catch (Throwable t) {
            AbyssalCraft.LOGGER.error("[MIMIC] 探针异常", t);
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[MIMIC] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
        event.getServer().halt(false);
    }

    // ------------------------------------------------------------ 方块

    private static void checkBlock(ServerLevel level) {
        var block = ACBlocks.MIMIC_FIRE.get();
        check("registered", block != null, "mimic_fire 已注册");
        check("is_fire_block", block instanceof FireBlock, "继承 FireBlock（火焰伤害/点燃/形状都沿用它）");

        BlockState fire = block.defaultBlockState();
        check("has_age", fire.hasProperty(FireBlock.AGE), "带 AGE 属性，默认 " + fire.getValue(FireBlock.AGE));

        BlockPos pos = new BlockPos(4, 120, 4);
        level.setDayTime(6000L);
        level.setRainLevel(0.0F);
        level.setWeatherParameters(6000, 0, false, false);

        // 支撑：石头可站，悬空不行
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        check("survive_on_stone", fire.canSurvive(level, pos), "石头上有支撑");
        level.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
        check("no_survive_floating", !fire.canSurvive(level, pos), "悬空无支撑");

        // 无支撑时 tick 一次就消失
        level.setBlockAndUpdate(pos, fire);
        ((com.shinoow.abyssalcraft.common.block.BlockMimicFire) block).probeTick(fire, level, pos, level.random);
        check("drop_when_unsupported", level.getBlockState(pos).isAir(),
                "无支撑 tick 后 → " + level.getBlockState(pos).getBlock());

        // 下雨立刻灭（原作 canDie）
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        level.setWeatherParameters(6000, 6000, true, false);
        level.setRainLevel(1.0F);
        level.setBlockAndUpdate(pos, fire);
        boolean rainingAt = level.isRaining() && level.isRainingAt(pos);
        ((com.shinoow.abyssalcraft.common.block.BlockMimicFire) block).probeTick(fire, level, pos, level.random);
        check("rain_extinguishes", level.getBlockState(pos).isAir(),
                "下雨（" + rainingAt + "）tick 后 → " + level.getBlockState(pos).getBlock());
        level.setRainLevel(0.0F);
        level.setWeatherParameters(6000, 0, false, false);

        // 干燥天气不会被直接灭
        level.setBlockAndUpdate(pos, fire);
        ((com.shinoow.abyssalcraft.common.block.BlockMimicFire) block).probeTick(fire, level, pos, level.random);
        check("dry_stays", level.getBlockState(pos).is(block), "晴天 tick 后仍在");

        // 会自己排下一次 tick（tickRate 1~10）
        boolean scheduled = level.getBlockTicks().hasScheduledTick(pos, block);
        check("reschedules", scheduled, "tick 里重新排了自己");

        // 能烧到旁边的木板（原作 20% 概率门，400 次足够）
        level.setBlockAndUpdate(pos.below(), Blocks.NETHERRACK.defaultBlockState());
        BlockPos wood = pos.east();
        level.setBlockAndUpdate(wood, Blocks.OAK_PLANKS.defaultBlockState());
        level.setBlockAndUpdate(pos, fire);
        boolean spread = false;
        for (int i = 0; i < 400; i++) {
            BlockState now = level.getBlockState(pos);
            if (now.is(block)) {
                ((com.shinoow.abyssalcraft.common.block.BlockMimicFire) block).probeTick(now, level, pos, level.random);
            }
            BlockState other = level.getBlockState(wood);
            if (other.is(block) || other.is(Blocks.FIRE) || other.isAir()) {
                spread = true;
                break;
            }
        }
        check("spreads_to_planks", spread, "木板 → " + level.getBlockState(wood).getBlock());

        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(wood, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
    }

    // ------------------------------------------------------------ 恶魔动物

    private static void checkDemonAnimal(ServerLevel level) {
        boolean configSet = false;
        try {
            ACConfig.DEMON_ANIMAL_FIRE.set(Boolean.TRUE);
            configSet = ACConfig.demonAnimalFire();
        } catch (Throwable ignored) {
            // 配置写不进去就按默认值跑（默认关，会直接判失败）
        }
        check("config_demon_animal_fire", configSet, "运行期把 demonAnimalFire 打开=" + configSet);
        check("config_mimic_fire", ACConfig.mimicFire(),
                "mimicFire 默认=" + ACConfig.MIMIC_FIRE.get());

        level.setDayTime(6000L);
        level.setRainLevel(0.0F);
        level.setWeatherParameters(6000, 0, false, false);
        BlockPos pos = new BlockPos(8, 120, 8);
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());

        EntityDemonPig pig = (EntityDemonPig) ACEntities.DEMON_PIG.get().create(level);
        if (pig == null) {
            check("pig_spawn", false, "猪创建失败");
            return;
        }
        pig.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(pig);

        // 默认不烧
        check("default_not_burning", !pig.canBurn(), "刚生成 canBurn=" + pig.canBurn());
        for (int i = 0; i < 5; i++) {
            pig.tick();
        }
        check("no_fire_while_not_burning", !level.getBlockState(pos).is(ACBlocks.MIMIC_FIRE.get()),
                "没点燃时脚下 " + level.getBlockState(pos).getBlock());

        // 打火石点燃
        FakePlayer player = FakePlayerFactory.getMinecraft(level);
        ItemStack flint = new ItemStack(Items.FLINT_AND_STEEL);
        player.setItemInHand(InteractionHand.MAIN_HAND, flint);
        var result = pig.mobInteract(player, InteractionHand.MAIN_HAND);
        check("flint_lights_it", pig.canBurn() && result.consumesAction(),
                "打火石结果=" + result + "，canBurn=" + pig.canBurn());
        check("flint_takes_damage", flint.getDamageValue() == 1, "打火石耐久 -" + flint.getDamageValue());

        // 铺的是拟态火焰
        pig.tick();
        BlockState placed = level.getBlockState(pos);
        check("places_mimic_fire", placed.is(ACBlocks.MIMIC_FIRE.get()),
                "铺出来的是 " + placed.getBlock());

        // NBT 往返
        CompoundTag tag = new CompoundTag();
        pig.saveWithoutId(tag);
        EntityDemonPig copy = (EntityDemonPig) ACEntities.DEMON_PIG.get().create(level);
        if (copy != null) {
            copy.load(tag);
            check("nbt_canburn_roundtrip", copy.canBurn() == pig.canBurn(),
                    "存档前 " + pig.canBurn() + " → 读回 " + copy.canBurn());
            copy.discard();
        }
        // 进水浇灭
        level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
        pig.tick();
        check("water_puts_it_out", !pig.canBurn(), "泡水后 canBurn=" + pig.canBurn());
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());


        pig.discard();
        level.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            ++pass;
        } else {
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[MIMIC] {} {} {}", name, ok ? "PASS" : "FAIL", detail);
    }

    private MimicFireProbe() {}
}
