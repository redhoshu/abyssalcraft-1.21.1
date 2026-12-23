package com.shinoow.abyssalcraft.common.worldgen;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * J'zahar 神殿（原作 {@code StructureJzaharTemple}，1:1 移植放置逻辑）。
 * <p>
 * 原作用 7 张 32×32 模板拼一座 3×3 缺一角的大殿，顺序与偏移逐个照搬：
 * <pre>
 * pos = 起点向下找到第一格非空气，再 add(-4, -2, -1)
 * front_right  @ pos.west(32)      front_middle @ pos      front_left  @ pos.east(32)
 * pos = pos.south(32)
 * middle_right @ pos.west(32)      middle_middle @ pos     middle_left @ pos.east(32)
 * pos = pos.south(32).west(9)
 * back         @ pos
 * </pre>
 * 模板里 J'zahar 的生成位在原作是 {@code BlockJzaharSpawner}；本仓模板存的是原版刷怪笼，
 * 所以放置后把范围内的 {@code minecraft:spawner} 原地换成 {@code abyssalcraft:jzahar_spawner}，
 * 效果与原创一致（玩家靠近 12 格且非创造模式时刷出 J'zahar）。
 */
public final class ACJzaharTemple {

    /** 存档里用来记「这座神殿已经放过了」的键。 */
    public static final String MEMORY_KEY = "jzahartemple";

    private ACJzaharTemple() {
    }

    /** 原作 {@code StructureJzaharTemple#generate}。返回 false 表示地形太低、放不下。 */
    public static boolean generate(ServerLevel level, BlockPos start) {
        BlockPos pos = start;
        while (level.isEmptyBlock(pos) && pos.getY() > 2) {
            pos = pos.below();
        }
        if (pos.getY() <= 1) {
            return false;
        }
        pos = pos.offset(-4, -2, -1);

        place(level, pos.west(32), "front_right");
        place(level, pos, "front_middle");
        place(level, pos.east(32), "front_left");

        pos = pos.south(32);

        place(level, pos.west(32), "middle_right");
        place(level, pos, "middle_middle");
        place(level, pos.east(32), "middle_left");

        pos = pos.south(32).west(9);

        place(level, pos, "back");

        return true;
    }

    /** 把一片区域里的原版刷怪笼换成 J'zahar 生成方块（先用 {@link #generate} 放好模板再调）。 */
    public static int convertSpawners(ServerLevel level, BlockPos from, BlockPos to) {
        int converted = 0;
        BlockState jzaharSpawner = ACBlocks.JZAHAR_SPAWNER.get().defaultBlockState();
        for (BlockPos cursor : BlockPos.betweenClosed(from, to)) {
            if (level.getBlockState(cursor).is(Blocks.SPAWNER)) {
                level.setBlock(cursor, jzaharSpawner, 2);
                ++converted;
            }
        }
        return converted;
    }

    private static void place(ServerLevel level, BlockPos pos, String name) {
        StructureTemplate template = template(level, name);
        if (template == null) {
            AbyssalCraft.LOGGER.warn("[JZAHAR] 神殿模板缺失：temple/jzahartemple_{}", name);
            return;
        }
        StructurePlaceSettings settings = new StructurePlaceSettings();
        template.placeInWorld(level, pos, pos, settings, level.getRandom(), 2);
        var size = template.getSize();
        convertSpawners(level, pos, pos.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1));
    }

    @Nullable
    private static StructureTemplate template(ServerLevel level, String name) {
        return level.getStructureManager()
                .get(ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "temple/jzahartemple_" + name))
                .orElse(null);
    }
}
