package com.shinoow.abyssalcraft.common.block;

import com.shinoow.abyssalcraft.api.entity.ICoraliumEntity;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEffects;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;

/**
 * 液态珊瑚方块（原作 {@code BlockCLiquid}）。
 * <p>
 * 1:1 对照原作 {@code BlockCLiquid:63-158} 的核心三件事：
 * <ol>
 *   <li><b>转化</b>（{@code displaceIfPossible}，受 {@code shouldSpread} 控制，荒原维度内无条件）：
 *       相邻的其它液体变成液态珊瑚；石头/砖/圆石/矿石按类别换成荒原对应方块；</li>
 *   <li><b>海洋保护</b>（{@code canDisplace} + {@code onBlockAdded}，受 {@code destroyOcean} 控制）：
 *       海洋群系里不吞圆石，落在海洋里的液态珊瑚直接变成圆石；</li>
 *   <li><b>接触</b>（{@code onEntityCollision}）：非珊瑚生物、且没中珊瑚瘟疫的，挂珊瑚瘟疫 200 tick。</li>
 * </ol>
 *
 * <p>差异说明（必须记录）：原作靠 1.12 的 {@code BlockFluidClassic#displaceIfPossible} 在流体流动时转化，
 * 1.21 的 {@link LiquidBlock} 没有对应钩子，所以这里用"源方块每 tick 检查六邻"实现同样的结果；
 * 转化名单用 1.12 的 OreDictionary 语义手工映射到 1.21 的原版方块与标签（见静态表）。
 */
public class BlockLiquidCoralium extends LiquidBlock {

    /** 石头类 → 荒原石。 */
    private static final Block[] STONES = {
            Blocks.STONE, Blocks.GRANITE, Blocks.POLISHED_GRANITE, Blocks.DIORITE, Blocks.POLISHED_DIORITE,
            Blocks.ANDESITE, Blocks.POLISHED_ANDESITE, Blocks.SANDSTONE, Blocks.SMOOTH_SANDSTONE,
            Blocks.NETHERRACK, Blocks.END_STONE
    };

    /** 砖类 → 荒原石砖。 */
    private static final Block[] BRICKS = {
            Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS,
            Blocks.NETHER_BRICKS, Blocks.RED_NETHER_BRICKS, Blocks.END_STONE_BRICKS
    };

    /** 圆石类 → 荒原圆石。 */
    private static final Block[] COBBLES = {
            Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE
    };

    private static Map<Block, Block> transmutations;

    public BlockLiquidCoralium(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    /** 原作 {@code isBlacklisted}：已经属于荒原的方块不再转化。 */
    private static boolean isBlacklisted(Block block) {
        return block == ACBlocks.ABYSSAL_ABYSSALNITE_ORE.get()
                || block == ACBlocks.ABYSSAL_COBBLESTONE.get()
                || block == ACBlocks.ABYSSAL_STONE.get()
                || block == ACBlocks.ABYSSAL_CORALIUM_ORE.get()
                || block == ACBlocks.ABYSSAL_DIAMOND_ORE.get()
                || block == ACBlocks.ABYSSAL_GOLD_ORE.get()
                || block == ACBlocks.ABYSSAL_IRON_ORE.get()
                || block == ACBlocks.ABYSSAL_NITRE_ORE.get()
                || block == ACBlocks.ABYSSAL_STONE_BRICK.get()
                || block == ACBlocks.CHISELED_ABYSSAL_STONE_BRICK.get()
                || block == ACBlocks.CRACKED_ABYSSAL_STONE_BRICK.get()
                || block == ACBlocks.CORALIUM_STONE.get()
                || block == ACBlocks.LIQUIFIED_CORALIUM_ORE.get();
    }

    /** 1.12 OreDictionary 名单 → 1.21 方块映射（同类归并，语义保持"这类东西变那类东西"）。 */
    private static Map<Block, Block> table() {
        if (transmutations != null) {
            return transmutations;
        }
        Map<Block, Block> map = new IdentityHashMap<>();

        // dusts：硝石（无对应物，荒原硝石矿由 saltpeter 语义承接）、青金石、红石、煤 → 荒原硝石矿 / 珊瑚矿石
        map.put(Blocks.LAPIS_ORE, ACBlocks.ABYSSAL_NITRE_ORE.get());
        map.put(Blocks.DEEPSLATE_LAPIS_ORE, ACBlocks.ABYSSAL_NITRE_ORE.get());
        map.put(Blocks.REDSTONE_ORE, ACBlocks.ABYSSAL_NITRE_ORE.get());
        map.put(Blocks.DEEPSLATE_REDSTONE_ORE, ACBlocks.ABYSSAL_NITRE_ORE.get());
        map.put(Blocks.COAL_ORE, ACBlocks.ABYSSAL_NITRE_ORE.get());
        map.put(Blocks.DEEPSLATE_COAL_ORE, ACBlocks.ABYSSAL_NITRE_ORE.get());

        // metalloids：铁 → 荒原铁矿，金 → 荒原金矿，深渊石矿 → 荒原深渊石矿，其余金属 → 珊瑚矿石
        map.put(Blocks.IRON_ORE, ACBlocks.ABYSSAL_IRON_ORE.get());
        map.put(Blocks.DEEPSLATE_IRON_ORE, ACBlocks.ABYSSAL_IRON_ORE.get());
        map.put(Blocks.GOLD_ORE, ACBlocks.ABYSSAL_GOLD_ORE.get());
        map.put(Blocks.DEEPSLATE_GOLD_ORE, ACBlocks.ABYSSAL_GOLD_ORE.get());
        map.put(Blocks.COPPER_ORE, ACBlocks.ABYSSAL_CORALIUM_ORE.get());
        map.put(Blocks.DEEPSLATE_COPPER_ORE, ACBlocks.ABYSSAL_CORALIUM_ORE.get());
        map.put(ACBlocks.ABYSSALNITE_ORE.get(), ACBlocks.ABYSSAL_ABYSSALNITE_ORE.get());

        // gems：钻石 → 荒原钻石矿，其余宝石 → 珍珠珊瑚矿石
        map.put(Blocks.DIAMOND_ORE, ACBlocks.ABYSSAL_DIAMOND_ORE.get());
        map.put(Blocks.DEEPSLATE_DIAMOND_ORE, ACBlocks.ABYSSAL_DIAMOND_ORE.get());
        map.put(Blocks.EMERALD_ORE, ACBlocks.PEARLESCENT_CORALIUM_ORE.get());
        map.put(Blocks.DEEPSLATE_EMERALD_ORE, ACBlocks.PEARLESCENT_CORALIUM_ORE.get());
        map.put(Blocks.NETHER_QUARTZ_ORE, ACBlocks.PEARLESCENT_CORALIUM_ORE.get());

        // stones → 荒原石
        for (Block stone : STONES) {
            map.put(stone, ACBlocks.ABYSSAL_STONE.get());
        }
        for (Block acStone : new Block[]{ACBlocks.DARKSTONE.get(), ACBlocks.DREADSTONE.get(),
                ACBlocks.ELYSIAN_STONE.get()}) {
            map.put(acStone, ACBlocks.ABYSSAL_STONE.get());
        }

        // bricks → 荒原石砖
        for (Block brick : BRICKS) {
            map.put(brick, ACBlocks.ABYSSAL_STONE_BRICK.get());
        }
        for (Block acBrick : new Block[]{ACBlocks.DARKSTONE_BRICK.get(), ACBlocks.DREADSTONE_BRICK.get(),
                ACBlocks.ELYSIAN_STONE_BRICK.get()}) {
            map.put(acBrick, ACBlocks.ABYSSAL_STONE_BRICK.get());
        }

        // cobble → 荒原圆石
        for (Block cobble : COBBLES) {
            map.put(cobble, ACBlocks.ABYSSAL_COBBLESTONE.get());
        }
        for (Block acCobble : new Block[]{ACBlocks.DARKSTONE_COBBLESTONE.get(), ACBlocks.DREADSTONE_COBBLESTONE.get(),
                ACBlocks.ELYSIAN_COBBLESTONE.get(), ACBlocks.CORALIUM_COBBLESTONE.get()}) {
            map.put(acCobble, ACBlocks.ABYSSAL_COBBLESTONE.get());
        }

        transmutations = map;
        return map;
    }

    private static boolean inOcean(Level level, BlockPos pos) {
        return level.getBiome(pos).is(BiomeTags.IS_OCEAN);
    }

    /**
     * 方块被放下的瞬间：海洋里且不允许污染海洋时，自己立刻变圆石（原作 {@code onBlockAdded}）。
     */
    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level.isClientSide) {
            return;
        }
        if (!ACConfig.oceanicCoraliumPollution() && inOcean(level, pos)) {
            level.setBlockAndUpdate(pos, Blocks.COBBLESTONE.defaultBlockState());
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getFluidState().isSource()) {
            super.randomTick(state, level, pos, random);
            return;
        }
        // 荒原维度内无条件转化；其余维度看 shouldSpread
        boolean wasteland = level.dimension().location().equals(
                ResourceLocation.fromNamespaceAndPath("abyssalcraft", "abyssal_wasteland"));
        boolean spread = wasteland || ACConfig.liquidCoraliumTransmutation();
        if (spread) {
            transmute(level, pos);
        }
        super.randomTick(state, level, pos, random);
    }

    /** 供探针/调试直接驱动一次六邻转化（{@code randomTick} 是 protected）。 */
    public void tickTransmute(ServerLevel level, BlockPos pos) {
        if (!level.getBlockState(pos).getFluidState().isSource()) {
            return;
        }
        boolean wasteland = level.dimension().location().equals(
                ResourceLocation.fromNamespaceAndPath("abyssalcraft", "abyssal_wasteland"));
        if (wasteland || ACConfig.liquidCoraliumTransmutation()) {
            transmute(level, pos);
        }
    }

    /** 六邻转化：液体互换 + 类别映射（原作 {@code displaceIfPossible}）。 */
    private void transmute(ServerLevel level, BlockPos pos) {
        boolean protectOcean = !ACConfig.oceanicCoraliumPollution();
        for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            BlockState neighborState = level.getBlockState(neighbor);
            Block neighborBlock = neighborState.getBlock();

            // 别的液体（岩浆、水）→ 液态珊瑚；反物质液体不转化
            FluidState fluid = level.getFluidState(neighbor);
            if (fluid.isEmpty()) {
                // 非液体才走方块映射
            } else if (neighborBlock != this
                    && neighborBlock != ACBlocks.LIQUID_ANTIMATTER.get()) {
                // 原作 {@code breakLogic}：自己上方压着别的液体时，把那层液体也吞掉
                if (direction != net.minecraft.core.Direction.UP || ACConfig.liquidCoraliumPhysics()) {
                    level.setBlockAndUpdate(neighbor, this.defaultBlockState());
                    continue;
                }
            }

            if (isBlacklisted(neighborBlock)) {
                continue;
            }
            Block target = table().get(neighborBlock);
            if (target == null) {
                continue;
            }
            // 海洋保护：海洋里不吞圆石（原作 canDisplace 那一条）
            if (protectOcean && inOcean(level, neighbor)
                    && (neighborBlock == Blocks.COBBLESTONE || neighborBlock == Blocks.MOSSY_COBBLESTONE)) {
                continue;
            }
            level.setBlockAndUpdate(neighbor, target.defaultBlockState());
        }
    }

    /** 接触判定抽成静态方法，便于探针直接驱动（{@code entityInside} 是 protected）。 */
    public static void applyCoraliumContact(LivingEntity living) {
        // 原作 isEntityCoralium（接口 + Eldritch + 配置免疫/携带表）与“已中瘟疫”双重过滤，统一走 ACPlague
        if (!living.hasEffect(ACEffects.CORALIUM_PLAGUE)) {
            com.shinoow.abyssalcraft.common.entity.ACPlague.coralium(living, 200);
        }
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && entity instanceof LivingEntity living) {
            applyCoraliumContact(living);
        }
        super.entityInside(state, level, pos, entity);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }
}
