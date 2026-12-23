package com.shinoow.abyssalcraft.common.worldgen;

import com.shinoow.abyssalcraft.config.ACConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.List;

/**
 * 结构抽取派发器，1:1 复刻原作 {@code DarklandsStructureGenerator}。
 *
 * <p>原作的生成是「一个区块里滚 5 次骰子」：神龛组、仪式场组、小屋组、杂项组、全集各一次，
 * 每次先随机抽一个具体结构，再 {@code nextFloat() < 0.03} 才真的盖。1.21 数据驱动只能一个一个
 * placed_feature 挂上去，于是每种结构都会各自抽一次，密度直接翻了几十倍（这就是"建筑刷新率太高"的根因）。
 *
 * <p>这里把「抽哪个 + 3% 判定」收回代码，每个 group 对应原作的一次骰子：
 * <ul>
 *   <li>0 = 全集（11 种）</li>
 *   <li>1 = 神龛组（5 种）</li>
 *   <li>2 = 仪式场组（2 种）</li>
 *   <li>3 = 小屋组（2 种）</li>
 *   <li>4 = 杂项组（2 种）</li>
 *   <li>5 = 主世界神龛（按 {@code darkShrineSpawnRate} / {@code darkRitualGroundsSpawnRate} 比例）</li>
 * </ul>
 */
public class ACStructureDispatch extends Feature<NoneFeatureConfiguration> {

    /** 原作 {@code generateStructures(..., 0.03F)} 里的那一档概率。 */
    private static final float DARKLANDS_CHANCE = 0.03F;

    private final int group;

    public ACStructureDispatch(int group) {
        super(NoneFeatureConfiguration.CODEC);
        this.group = group;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return switch (group) {
            case 5 -> placeOverworld(context);
            default -> placeDarklands(context);
        };
    }

    /** 黑暗之地：五组骰子，每组都是「先抽结构，再 3% 判定」。 */
    private boolean placeDarklands(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ACConfig.generateDarklandsStructures()) {
            return false;
        }
        List<Feature<NoneFeatureConfiguration>> pool = pool(group);
        if (pool.isEmpty()) {
            return false;
        }
        RandomSource rand = context.random();
        Feature<NoneFeatureConfiguration> chosen = pool.get(rand.nextInt(pool.size()));
        if (rand.nextFloat() >= DARKLANDS_CHANCE) {
            return false;
        }
        return chosen.place(context);
    }

    /**
     * 主世界神龛：原作 {@code DarklandsStructureGenerator#generateStructures} 的 else 分支。
     * 先按 {@code darkShrineSpawnRate} 抽神龛，没成就按 {@code darkRitualGroundsSpawnRate} 抽仪式场，
     * 还不行再补一次神龛抽（原作那个 {@code !generated} 的回退）。
     */
    private boolean placeOverworld(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ACConfig.generateDarklandsStructures()) {
            return false;
        }
        RandomSource rand = context.random();
        boolean generated = false;

        int shrineRate = Math.max(1, ACConfig.darkShrineSpawnRate());
        int ritualRate = Math.max(1, ACConfig.darkRitualGroundsSpawnRate());

        if (rand.nextInt(shrineRate) == 0) {
            generated = shrines().get(rand.nextInt(shrines().size())).place(context);
        }
        if (!generated && rand.nextInt(ritualRate) == 0) {
            generated = rituals().get(rand.nextInt(rituals().size())).place(context);
        }
        if (!generated && rand.nextInt(shrineRate) == 0) {
            generated = ACWorldFeatures.DARK_SHRINE.get().place(context);
        }
        return generated;
    }

    private static List<Feature<NoneFeatureConfiguration>> pool(int group) {
        return switch (group) {
            case 1 -> shrines();
            case 2 -> rituals();
            case 3 -> List.of(ACWorldFeatures.HOUSE1.get(), ACWorldFeatures.HOUSE2.get());
            case 4 -> List.of(ACWorldFeatures.SCION1.get(), ACWorldFeatures.SCION2.get());
            default -> List.of(
                    ACWorldFeatures.HOUSE1.get(),
                    ACWorldFeatures.HOUSE2.get(),
                    ACWorldFeatures.SCION1.get(),
                    ACWorldFeatures.SCION2.get(),
                    ACWorldFeatures.RITUAL_GROUNDS.get(),
                    ACWorldFeatures.CIRCULAR_SHRINE.get(),
                    ACWorldFeatures.CIRCULAR_SHRINE_COLUMNS.get(),
                    ACWorldFeatures.RITUAL_GROUNDS_COLUMNS.get(),
                    ACWorldFeatures.ELEVATED_SHRINE.get(),
                    ACWorldFeatures.ELEVATED_SHRINE_LARGE.get(),
                    ACWorldFeatures.DARK_SHRINE.get());
        };
    }

    private static List<Feature<NoneFeatureConfiguration>> shrines() {
        return List.of(
                ACWorldFeatures.CIRCULAR_SHRINE.get(),
                ACWorldFeatures.CIRCULAR_SHRINE_COLUMNS.get(),
                ACWorldFeatures.ELEVATED_SHRINE.get(),
                ACWorldFeatures.ELEVATED_SHRINE_LARGE.get(),
                ACWorldFeatures.DARK_SHRINE.get());
    }

    private static List<Feature<NoneFeatureConfiguration>> rituals() {
        return List.of(
                ACWorldFeatures.RITUAL_GROUNDS.get(),
                ACWorldFeatures.RITUAL_GROUNDS_COLUMNS.get());
    }

    /** 供探针使用：给定 group 抽中的结构名（不放置）。 */
    public String debugPickName(RandomSource rand) {
        List<Feature<NoneFeatureConfiguration>> pool = pool(group);
        return pool.get(rand.nextInt(pool.size())).toString();
    }

    /** 供探针使用：某个坐标是否在可生成范围内（贴地检查交给具体结构）。 */
    public boolean debugGroundOk(WorldGenLevel level, BlockPos pos) {
        return !level.getBlockState(pos.below()).isAir();
    }
}
