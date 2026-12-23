package com.shinoow.abyssalcraft.common.worldgen;

import com.shinoow.abyssalcraft.config.ACConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * 通用矿脉特征（{@code abyssalcraft:ore_veins}）。
 *
 * <p>1.12 的 {@code WorldGenMinable} 是「随机方向 + 椭球连通体」的随机游走，本类按 1.12 的原算法照搬：
 * 先摇一条随机方向的轴线，再沿线铺若干球形截面，只有落在椭球内的目标方块会被替换。
 * 这样每个 {@code generate_*} 开关只需要两份 JSON（configured + placed）就能 1:1 复刻原作的
 * 「条数 / 大小 / 高度 / 替换目标 / 维度」五要素。
 *
 * <p>开关不在数据里读（1.21 的数据文件读不到 mod 配置），所以放在 {@link #allowed} 里按名字分派。
 */
public class ACOreVeinFeature extends Feature<ACOreConfig> {

    public ACOreVeinFeature() {
        super(ACOreConfig.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<ACOreConfig> context) {
        ACOreConfig config = context.config();
        if (!allowed(config, context)) {
            return false;
        }
        RandomSource random = context.random();
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();

        int veins = config.minVeins() + (config.maxVeins() > config.minVeins()
                ? random.nextInt(config.maxVeins() - config.minVeins() + 1) : 0);
        boolean placed = false;
        for (int vein = 0; vein < veins; vein++) {
            int x = origin.getX() + random.nextInt(16);
            int z = origin.getZ() + random.nextInt(16);
            int span = config.maxY() - config.minY();
            int y = config.minY() + (span > 0 ? random.nextInt(span + 1) : 0);
            int size = config.minSize() + (config.maxSize() > config.minSize()
                    ? random.nextInt(config.maxSize() - config.minSize() + 1) : 0);
            placed |= placeVein(level, random, config, new BlockPos(x, y, z), size);
        }
        return placed;
    }

    /** 一条矿脉：{@code size <= 0} 时退化成「单方块替换」。 */
    private static boolean placeVein(WorldGenLevel level, RandomSource random, ACOreConfig config,
                                     BlockPos pos, int size) {
        if (size <= 0) {
            return tryPlace(level, config, pos);
        }
        float angle = random.nextFloat() * (float) Math.PI;
        double x1 = pos.getX() + 8 + Math.sin(angle) * size / 8.0D;
        double x2 = pos.getX() + 8 - Math.sin(angle) * size / 8.0D;
        double z1 = pos.getZ() + 8 + Math.cos(angle) * size / 8.0D;
        double z2 = pos.getZ() + 8 - Math.cos(angle) * size / 8.0D;
        double y1 = pos.getY() + random.nextInt(3) - 2;
        double y2 = pos.getY() + random.nextInt(3) - 2;

        boolean placed = false;
        for (int step = 0; step < size; step++) {
            float t = (float) step / (float) size;
            double cx = x1 + (x2 - x1) * t;
            double cy = y1 + (y2 - y1) * t;
            double cz = z1 + (z2 - z1) * t;
            double radius = (Math.sin(Math.PI * t) + 1.0D) * random.nextDouble() * size / 16.0D;
            double rx = radius + 1.0D;
            double ry = radius + 1.0D;
            int minX = (int) Math.floor(cx - rx);
            int maxX = (int) Math.ceil(cx + rx);
            int minY = (int) Math.floor(cy - ry);
            int maxY = (int) Math.ceil(cy + ry);
            int minZ = (int) Math.floor(cz - rx);
            int maxZ = (int) Math.ceil(cz + rx);
            for (int bx = minX; bx <= maxX; bx++) {
                for (int by = minY; by <= maxY; by++) {
                    for (int bz = minZ; bz <= maxZ; bz++) {
                        double dx = (bx + 0.5D - cx) / rx;
                        double dy = (by + 0.5D - cy) / ry;
                        double dz = (bz + 0.5D - cz) / rx;
                        if (dx * dx + dy * dy + dz * dz < 1.0D) {
                            placed |= tryPlace(level, config, new BlockPos(bx, by, bz));
                        }
                    }
                }
            }
        }
        return placed;
    }

    private static boolean tryPlace(WorldGenLevel level, ACOreConfig config, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        for (BlockState target : config.targets()) {
            if (state == target) {
                level.setBlock(pos, config.ore(), 2);
                return true;
            }
        }
        return false;
    }

    /** 开关 + 维度过滤。 */
    private static boolean allowed(ACOreConfig config, FeaturePlaceContext<ACOreConfig> context) {
        if (!config.dimension().isEmpty()) {
            String dimension = context.level().getLevel().dimension().location().toString();
            if (!config.dimension().equals(dimension)) {
                return false;
            }
        }
        return gate(config.gate());
    }

    /** 把 {@code generate_*} 名字分派到对应配置项；未知名字一律放行。 */
    public static boolean gate(String name) {
        return switch (name) {
            case "generate_coralium_ore" -> ACConfig.flag(ACConfig.GENERATE_CORALIUM_ORE);
            case "generate_nitre_ore" -> ACConfig.flag(ACConfig.GENERATE_NITRE_ORE);
            case "generate_abyssalnite_ore" -> ACConfig.flag(ACConfig.GENERATE_ABYSSALNITE_ORE);
            case "generate_abyssal_coralium_ore" -> ACConfig.flag(ACConfig.GENERATE_ABYSSAL_CORALIUM_ORE);
            case "generate_liquified_coralium_ore" -> ACConfig.flag(ACConfig.GENERATE_LIQUIFIED_CORALIUM_ORE);
            case "generate_abyssal_nitre_ore" -> ACConfig.flag(ACConfig.GENERATE_ABYSSAL_NITRE_ORE);
            case "generate_abyssal_iron_ore" -> ACConfig.flag(ACConfig.GENERATE_ABYSSAL_IRON_ORE);
            case "generate_abyssal_gold_ore" -> ACConfig.flag(ACConfig.GENERATE_ABYSSAL_GOLD_ORE);
            case "generate_abyssal_diamond_ore" -> ACConfig.flag(ACConfig.GENERATE_ABYSSAL_DIAMOND_ORE);
            case "generate_pearlescent_coralium_ore" -> ACConfig.flag(ACConfig.GENERATE_PEARLESCENT_CORALIUM_ORE);
            case "generate_dreaded_abyssalnite_ore" -> ACConfig.flag(ACConfig.GENERATE_DREADED_ABYSSALNITE_ORE);
            case "generate_dreadlands_abyssalnite_ore" -> ACConfig.flag(ACConfig.GENERATE_DREADLANDS_ABYSSALNITE_ORE);
            default -> true;
        };
    }
}
