package com.shinoow.abyssalcraft.common.worldgen;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * 「房子」结构（原作 {@code StructureHouse}，3060 个方块的 ethaxium / 暗石砖大殿）。
 * <p>
 * 原作把每个方块写死在 Java 里，坐标以触发点 {@code (i, j, k)} 为基准，范围
 * {@code x ∈ [i-9, i+8]}、{@code y ∈ [j, j+5]}、{@code z ∈ [k-23, k-1]}
 * （不含触发点本身，所以方块不会被自己覆盖）。本仓把同一份结构存成模板
 * {@code abyssalcraft:overworld/structure_house}，按同样的原点偏移摆放。
 */
public final class ACStructureHouse {

    private static final String TEMPLATE = "overworld/structure_house";
    /** 原作第一个方块在 {@code (i - 9, j + 0, k - 23)}。 */
    public static final int OFFSET_X = -9;
    public static final int OFFSET_Y = 0;
    public static final int OFFSET_Z = -23;

    private ACStructureHouse() {
    }

    public static boolean generate(ServerLevel level, BlockPos pos) {
        StructureTemplate template = level.getStructureManager()
                .get(ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, TEMPLATE))
                .orElse(null);
        if (template == null) {
            AbyssalCraft.LOGGER.warn("[HOUSE] 模板缺失：{}", TEMPLATE);
            return false;
        }
        BlockPos origin = pos.offset(OFFSET_X, OFFSET_Y, OFFSET_Z);
        template.placeInWorld(level, origin, origin, new StructurePlaceSettings(), level.getRandom(), 2);
        return true;
    }
}
