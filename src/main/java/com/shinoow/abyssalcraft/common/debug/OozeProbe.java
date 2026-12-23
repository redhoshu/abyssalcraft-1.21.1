package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 修格斯软泥自检（{@code -Pooeprobe=true}）。
 *
 * <p>软泥是那种"看着能踩、实际参数全偏"的方块：碰撞箱差一层、见不见光都干、失去支撑不消失、
 * 踩上去减速方式不对、护甲耐久乱掉。这条探针把 1.12.2 {@code BlockShoggothOoze} 的每条规则
 * 在真实世界里跑一遍。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class OozeProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.ooeprobe");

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
            checkShapes();
            checkPlacement(level);
            checkSupport(level);
            checkDrying(level);
            checkTrample(level);
        } catch (Throwable t) {
            AbyssalCraft.LOGGER.error("[OOZE] 探针异常", t);
            ++fail;
        }

        AbyssalCraft.LOGGER.info("[OOZE] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
        event.getServer().halt(false);
    }

    // ------------------------------------------------------------ 形状

    private static void checkShapes() {
        Block ooze = ACBlocks.SHOGGOTH_OOZE.get();
        for (int layers = 1; layers <= 8; layers++) {
            BlockState state = ooze.defaultBlockState().setValue(
                    com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS, layers);
            net.minecraft.world.phys.shapes.VoxelShape shape = state.getShape(null, null);
            net.minecraft.world.phys.shapes.VoxelShape collision = state.getCollisionShape(null, null);
            double shapeH = shape.isEmpty() ? 0.0D : shape.max(Direction.Axis.Y);
            double collisionH = collision.isEmpty() ? 0.0D : collision.max(Direction.Axis.Y);
            double wantShape = layers * 0.125D;
            double wantCollision = (layers - 1) * 0.125D;
            check("shape_l" + layers, Math.abs(shapeH - wantShape) < 1.0E-4D,
                    "外观高 " + shapeH + "（应 " + wantShape + "）");
            check("collision_l" + layers, Math.abs(collisionH - wantCollision) < 1.0E-4D,
                    "碰撞高 " + collisionH + "（应 " + wantCollision + "，比外观薄一层）");
            boolean passable = state.isPathfindable(PathComputationType.LAND);
            check("passable_l" + layers, passable == (layers < 5),
                    "层 " + layers + " 可穿行=" + passable + "（原作 <5 层可穿）");
        }
    }

    // ------------------------------------------------------------ 放置

    private static void checkPlacement(ServerLevel level) {
        FakePlayer player = FakePlayerFactory.getMinecraft(level);
        ItemStack oozeStack = new ItemStack(ACBlocks.SHOGGOTH_OOZE.get());
        ItemStack stoneStack = new ItemStack(Items.STONE);
        Block ooze = ACBlocks.SHOGGOTH_OOZE.get();

        BlockPos pos = new BlockPos(8, 120, 8);
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());

        BlockPlaceContext emptyHand = ctx(level, player, ItemStack.EMPTY, pos);
        BlockPlaceContext withOoze = ctx(level, player, oozeStack, pos);

        // 1 层：谁都能顶掉（原作 isReplaceable）
        level.setBlockAndUpdate(pos, ooze.defaultBlockState());
        check("replace_l1_stone", level.getBlockState(pos).canBeReplaced(emptyHand),
                "1 层软泥可被普通方块顶掉");
        check("replace_l1_ooze", level.getBlockState(pos).canBeReplaced(withOoze),
                "1 层软泥可继续叠");

        // 3 层：空手顶不掉，拿软泥能叠
        level.setBlockAndUpdate(pos, ooze.defaultBlockState().setValue(
                com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS, 3));
        check("replace_l3_stone", !level.getBlockState(pos).canBeReplaced(emptyHand),
                "3 层软泥不能被普通方块直接顶掉");
        check("replace_l3_ooze", level.getBlockState(pos).canBeReplaced(withOoze),
                "3 层软泥可继续叠");

        // 8 层：不能再叠
        level.setBlockAndUpdate(pos, ooze.defaultBlockState().setValue(
                com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS, 8));
        check("replace_l8_ooze", !level.getBlockState(pos).canBeReplaced(withOoze),
                "8 层已满，不能再叠");

        // 叠层后层数 +1（原作 ItemShoggothOoze#canPlaceBlockOnSide）
        level.setBlockAndUpdate(pos, ooze.defaultBlockState().setValue(
                com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS, 3));
        BlockState placed = ooze.getStateForPlacement(ctx(level, player, oozeStack, pos));
        check("stack_adds_layer", placed != null && placed.is(ooze)
                        && placed.getValue(com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS) == 4,
                "往 3 层上放 → " + (placed == null ? "null" : placed.getValue(
                        com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS) + " 层"));

        // 空地上放 → 1 层
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        BlockState fresh = ooze.getStateForPlacement(ctx(level, player, oozeStack, pos));
        check("place_fresh_one_layer", fresh != null && fresh.getValue(
                com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS) == 1,
                "空地放置层数 " + (fresh == null ? "null" : fresh.getValue(
                        com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS)));

        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
    }

    // ------------------------------------------------------------ 支撑

    private static void checkSupport(ServerLevel level) {
        Block ooze = ACBlocks.SHOGGOTH_OOZE.get();
        BlockState one = ooze.defaultBlockState();
        BlockPos pos = new BlockPos(12, 120, 12);

        check("support_stone", survives(level, pos, Blocks.STONE.defaultBlockState(), one), "石头可支撑");
        check("support_biomass", !survives(level, pos,
                ACBlocks.SHOGGOTH_BIOMASS.get().defaultBlockState(), one), "修格斯生物质不能支撑");
        check("support_monolith", !survives(level, pos,
                ACBlocks.MONOLITHSTONE.get().defaultBlockState(), one), "独石不能支撑");
        check("support_leaves", survives(level, pos, Blocks.OAK_LEAVES.defaultBlockState(), one), "树叶可支撑");
        check("support_glass", !survives(level, pos, Blocks.GLASS.defaultBlockState(), one), "玻璃不能支撑");
        check("support_ooze8", survives(level, pos, ooze.defaultBlockState().setValue(
                        com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS, 8), one),
                "8 层软泥可支撑");
        check("support_ooze4", !survives(level, pos, ooze.defaultBlockState().setValue(
                        com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS, 4), one),
                "4 层软泥不能支撑");

        // 失去支撑：不足 8 层直接消失
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, one.setValue(
                com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS, 3));
        level.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
        check("drop_when_unsupported", level.getBlockState(pos).isAir(),
                "抽掉底座后 3 层软泥 → " + level.getBlockState(pos).getBlock());

        // 8 层软泥有豁免（原作 neighborChanged 只处理 <8 层）
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, one.setValue(
                com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS, 8));
        level.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
        check("keep_l8_when_unsupported", level.getBlockState(pos).is(ooze),
                "抽掉底座后 8 层软泥 → " + level.getBlockState(pos).getBlock());
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
    }

    private static boolean survives(ServerLevel level, BlockPos pos, BlockState below, BlockState ooze) {
        level.setBlockAndUpdate(pos.below(), below);
        boolean ok = ooze.canSurvive(level, pos);
        level.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
        return ok;
    }

    // ------------------------------------------------------------ 干涸

    private static void checkDrying(ServerLevel level) {
        Block ooze = ACBlocks.SHOGGOTH_OOZE.get();
        BlockPos pos = new BlockPos(16, 120, 16);
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());

        check("expire_config_on", com.shinoow.abyssalcraft.config.ACConfig.flag(
                com.shinoow.abyssalcraft.config.ACConfig.OOZE_EXPIRATION), "oozeExpiration 配置默认开启");

        // 见光：8 层干涸成主世界地表（泥土）
        level.setDayTime(6000L);
        level.setBlockAndUpdate(pos, ooze.defaultBlockState().setValue(
                com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS, 8));
        int brightness = level.getMaxLocalRawBrightness(pos.above());
        RandomSource random = RandomSource.create(4257L);
        for (int i = 0; i < 4000; i++) {
            BlockState now = level.getBlockState(pos);
            if (!now.is(ooze)) {
                break;
            }
            now.randomTick(level, pos, random);
        }
        check("dry_l8_to_dirt", level.getBlockState(pos).is(Blocks.DIRT),
                "亮度 " + brightness + " 下 8 层软泥 → " + level.getBlockState(pos).getBlock());

        // 见光：多层逐层减，最后消失
        level.setBlockAndUpdate(pos, ooze.defaultBlockState().setValue(
                com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS, 3));
        random = RandomSource.create(991L);
        boolean sawLower = false;
        for (int i = 0; i < 4000; i++) {
            BlockState now = level.getBlockState(pos);
            if (!now.is(ooze)) {
                break;
            }
            now.randomTick(level, pos, random);
            BlockState after = level.getBlockState(pos);
            if (after.is(ooze) && after.getValue(
                    com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS) < 3) {
                sawLower = true;
            }
        }
        check("dry_layers_step_down", sawLower, "3 层软泥逐层减过");
        check("dry_l1_gone", level.getBlockState(pos).isAir(),
                "见光软泥最终 → " + level.getBlockState(pos).getBlock());

        // 不见光：换到地下（挖出一格，四周本来就是实心，天空光天然为 0）→ 不干
        BlockPos dark = new BlockPos(24, -50, 24);
        level.setBlockAndUpdate(dark.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(dark.above(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(dark, ooze.defaultBlockState().setValue(
                com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS, 8));
        int darkBrightness = level.getMaxLocalRawBrightness(dark.above());
        random = RandomSource.create(4257L);
        for (int i = 0; i < 4000; i++) {
            BlockState now = level.getBlockState(dark);
            if (!now.is(ooze)) {
                break;
            }
            now.randomTick(level, dark, random);
        }
        check("no_dry_in_dark", level.getBlockState(dark).is(ooze),
                "亮度 " + darkBrightness + " 下 4000 次随机刻仍是 " + level.getBlockState(dark).getBlock());
        level.setBlockAndUpdate(dark, Blocks.AIR.defaultBlockState());

        level.setDayTime(6000L);
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
    }

    // ------------------------------------------------------------ 踩踏

    private static void checkTrample(ServerLevel level) {
        BlockState ooze8 = ACBlocks.SHOGGOTH_OOZE.get().defaultBlockState().setValue(
                com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS, 8);
        BlockPos pos = new BlockPos(20, 120, 20);
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, ooze8);

        Zombie zombie = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
        if (zombie == null) {
            check("trample_spawn", false, "僵尸创建失败");
            return;
        }
        zombie.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(zombie);

        zombie.setDeltaMovement(0.5D, 0.0D, 0.5D);
        ooze8.entityInside(level, pos, zombie);
        Vec3 motion = zombie.getDeltaMovement();
        check("trample_slow_horizontal", Math.abs(motion.x - 0.2D) < 1.0E-6D
                        && Math.abs(motion.z - 0.2D) < 1.0E-6D,
                "水平速度 0.5 → " + motion.x + " / " + motion.z + "（原作 ×0.4）");

        ItemStack diamondLegs = new ItemStack(Items.DIAMOND_LEGGINGS);
        zombie.setItemSlot(EquipmentSlot.LEGS, diamondLegs);
        zombie.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
        zombie.tickCount = 60;
        ooze8.entityInside(level, pos, zombie);
        int legsDamage = diamondLegs.getDamageValue();
        check("trample_legs_60", legsDamage == 1, "护腿 60 tick 掉 " + legsDamage + " 点耐久");

        zombie.tickCount = 40;
        ItemStack diamondBoots = zombie.getItemBySlot(EquipmentSlot.FEET);
        int bootsBefore = diamondBoots.getDamageValue();
        ooze8.entityInside(level, pos, zombie);
        check("trample_boots_40", diamondBoots.getDamageValue() - bootsBefore == 1,
                "靴子 40 tick 掉 " + (diamondBoots.getDamageValue() - bootsBefore) + " 点耐久");

        // 埃萨修姆豁免
        ItemStack ethaxiumLegs = new ItemStack(ACItems.ETHAXIUM_LEGGINGS.get());
        ItemStack ethaxiumBoots = new ItemStack(ACItems.ETHAXIUM_BOOTS.get());
        zombie.setItemSlot(EquipmentSlot.LEGS, ethaxiumLegs);
        zombie.setItemSlot(EquipmentSlot.FEET, ethaxiumBoots);
        zombie.tickCount = 60;
        ooze8.entityInside(level, pos, zombie);
        zombie.tickCount = 40;
        ooze8.entityInside(level, pos, zombie);
        check("trample_ethaxium_immune",
                ethaxiumLegs.getDamageValue() == 0 && ethaxiumBoots.getDamageValue() == 0,
                "埃萨修姆护腿/" + "靴子耐久 " + ethaxiumLegs.getDamageValue() + "/"
                        + ethaxiumBoots.getDamageValue());

        zombie.discard();
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
    }

    // ------------------------------------------------------------ 工具

    private static BlockPlaceContext ctx(ServerLevel level, FakePlayer player, ItemStack stack, BlockPos pos) {
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        return new BlockPlaceContext(new UseOnContext(level, player, InteractionHand.MAIN_HAND, stack, hit));
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            ++pass;
        } else {
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[OOZE] {} {} {}", name, ok ? "PASS" : "FAIL", detail);
    }

    private OozeProbe() {}
}
