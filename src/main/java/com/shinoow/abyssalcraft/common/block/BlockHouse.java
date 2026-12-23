package com.shinoow.abyssalcraft.common.block;

import com.shinoow.abyssalcraft.common.worldgen.ACStructureHouse;
import com.shinoow.abyssalcraft.registry.ACEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 「房子」方块（原作 {@code BlockHouse}，注册名 {@code abyssalcraft:engraver_on}）。
 * <p>
 * 它本身不是房子，而是一个「房子卷轴」：放下后右键，
 * <ul>
 *   <li>玩家处于珊瑚ium 瘟疫状态 → 生成 {@link ACStructureHouse} 那座 ethaxium 大殿，
 *       方块本身留在原地（原作没有抹掉它，可以反复用）；</li>
 *   <li>否则 90% 概率只提示一句「不在开发环境，取消结构生成测试」并把方块抹掉；</li>
 *   <li>否则 10% 概率就地拼一间没有门窗的 5×5 小屋（木板/圆石随机翻转）。</li>
 * </ul>
 * 三种分支、提示文案、方块布局全部照抄原作 {@code BlockHouse#onBlockActivated}。
 */
public class BlockHouse extends Block {

    /** 原作 {@code getBoundingBox}：0.2~0.8 的小方块。 */
    private static final VoxelShape SHAPE = Block.box(3.2D, 0.0D, 3.2D, 12.8D, 12.8D, 12.8D);

    public BlockHouse(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.SUCCESS;
        }
        // 珊瑚ium 化：生成真正的房子，方块留在原地（原作 Behavior 一致）
        if (player.hasEffect(ACEffects.CORALIUM_PLAGUE)) {
            ACStructureHouse.generate(server, pos);
            return InteractionResult.CONSUME;
        }
        RandomSource random = level.getRandom();
        if (random.nextFloat() > 0.1F) {
            player.displayClientMessage(
                    Component.literal("Not in a dev environment, aborting structure generation test."), false);
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            return InteractionResult.CONSUME;
        }
        boolean stuff = random.nextBoolean();
        player.displayClientMessage(Component.literal(stuff
                ? "Inverted house... still no windows or a door..."
                : "A house! Without windows! Nor a door!"), false);
        buildSmallHouse(level, pos, stuff);
        return InteractionResult.CONSUME;
    }

    /** 原作 {@code BlockHouse#onBlockActivated} 里那段手搓小屋，逐循环照抄。 */
    private static void buildSmallHouse(Level level, BlockPos pos, boolean stuff) {
        BlockState planks = (stuff ? Blocks.COBBLESTONE : Blocks.OAK_PLANKS).defaultBlockState();
        BlockState cobble = (stuff ? Blocks.OAK_PLANKS : Blocks.COBBLESTONE).defaultBlockState();
        BlockState stairs = (stuff ? Blocks.OAK_STAIRS : Blocks.STONE_STAIRS).defaultBlockState()
                .setValue(StairBlock.FACING, Direction.NORTH);
        BlockState log = (stuff ? Blocks.STONE : Blocks.OAK_LOG).defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        level.setBlock(pos, air, 2);
        level.setBlock(new BlockPos(x, y, z - 1), stairs, 2);
        for (int i = 0; i <= 4; i++) {
            for (int j = 0; j <= 4; j++) {
                level.setBlock(new BlockPos(x - 2 + i, y, z - (2 + j)), cobble, 2);
            }
        }
        for (int i = 0; i <= 2; i++) {
            level.setBlock(new BlockPos(x - 1, y + 1 + i, z - 2), planks, 2);
            level.setBlock(new BlockPos(x + 1, y + 1 + i, z - 2), planks, 2);
            for (int j = 0; j <= 2; j++) {
                level.setBlock(new BlockPos(x - 1 + j, y + 1 + i, z - 6), planks, 2);
            }
        }
        for (int i = 0; i <= 4; i++) {
            for (int j = 0; j <= 2; j++) {
                level.setBlock(new BlockPos(x - 2, y + 1 + j, z - 2 - i), planks, 2);
                level.setBlock(new BlockPos(x + 2, y + 1 + j, z - 2 - i), planks, 2);
            }
        }
        level.setBlock(new BlockPos(x, y + 3, z - 2), planks, 2);
        for (int i = 0; i <= 4; i++) {
            level.setBlock(new BlockPos(x - 2, y + 4, z - 2 - i), log, 2);
            level.setBlock(new BlockPos(x + 2, y + 4, z - 2 - i), log, 2);
        }
        for (int i = 0; i <= 2; i++) {
            for (int j = 0; j <= 1; j++) {
                level.setBlock(new BlockPos(x - 1 + i, y + 4, z - (2 + j * 4)), log, 2);
            }
        }
        for (int i = 0; i <= 2; i++) {
            for (int j = 0; j <= 2; j++) {
                level.setBlock(new BlockPos(x - 1 + i, y + 4, z - (3 + j)), planks, 2);
            }
        }
        for (int i = 0; i <= 2; i++) {
            for (int j = 0; j <= 1; j++) {
                level.setBlock(new BlockPos(x - 2, y + 1 + i, z - (2 + j * 4)), cobble, 2);
                level.setBlock(new BlockPos(x + 2, y + 1 + i, z - (2 + j * 4)), cobble, 2);
            }
        }
    }

    /** 方块物品放下时也保留这个方块（原作没有特殊放置逻辑）。 */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState();
    }
}
