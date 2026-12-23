package com.shinoow.abyssalcraft.common.worldgen;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 世界生成特征注册表（M10 结构）。
 */
public final class ACWorldFeatures {

    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, AbyssalCraft.MOD_ID);

    /** 环形神龛。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> CIRCULAR_SHRINE =
            FEATURES.register("circular_shrine", ACDarklandsStructures.CircularShrine::new);
    /** 环形神龛（立柱）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> CIRCULAR_SHRINE_COLUMNS =
            FEATURES.register("circular_shrine_columns", ACDarklandsStructures.CircularShrineColumns::new);
    /** 高架神龛。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> ELEVATED_SHRINE =
            FEATURES.register("elevated_shrine", ACDarklandsStructures.ElevatedShrine::new);
    /** 大型高架神龛。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> ELEVATED_SHRINE_LARGE =
            FEATURES.register("elevated_shrine_large", ACDarklandsStructures.ElevatedShrineLarge::new);
    /** 仪式场。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> RITUAL_GROUNDS =
            FEATURES.register("ritual_grounds", ACDarklandsStructures.RitualGrounds::new);
    /** 仪式场（立柱）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> RITUAL_GROUNDS_COLUMNS =
            FEATURES.register("ritual_grounds_columns", ACDarklandsStructures.RitualGroundsColumns::new);

    /** 墓地（小型）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> GRAVEYARD_SMALL =
            FEATURES.register("graveyard_small", () -> new ACLegacyStructure.Graveyard());
    /** 墓地（中型）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> GRAVEYARD_MEDIUM =
            FEATURES.register("graveyard_medium", () -> new ACLegacyStructure.Graveyard(1));
    /** 墓地（大型）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> GRAVEYARD_LARGE =
            FEATURES.register("graveyard_large", () -> new ACLegacyStructure.Graveyard(2));
    /** 暗黑神龛。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> DARK_SHRINE =
            FEATURES.register("dark_shrine", ACLegacyStructure.DarkShrine::new);
    /** 修格斯坑。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> SHOGGOTH_LAIR =
            FEATURES.register("shoggoth_lair", ACLegacyStructure.ShoggothLair::new);

    /** 查加罗斯巢穴。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> CHAGAROTH_LAIR =
            FEATURES.register("chagaroth_lair", () -> new ACLegacyMultiPartStructure.ChagarothLair());
    /** 查加罗斯巢穴入口。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> CHAGAROTH_ENTRANCE =
            FEATURES.register("chagaroth_entrance", () -> new ACLegacyMultiPartStructure.ChagarothEntrance());
    /** 扎哈尔神殿。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> JZAHAR_TEMPLE =
            FEATURES.register("jzahar_temple", () -> new ACLegacyMultiPartStructure.JzaharTemple());
    /** 奥莫托城建筑。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> OMOTHOL_BUILDING =
            FEATURES.register("omothol_building", () -> new ACLegacyMultiPartStructure.OmotholBuilding());
    /** 奥莫托城大神殿。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> OMOTHOL_TEMPLE =
            FEATURES.register("omothol_temple", () -> new ACLegacyMultiPartStructure.OmotholTemple());
    /** 奥莫托城高塔。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> OMOTHOL_TOWER =
            FEATURES.register("omothol_tower", () -> new ACLegacyMultiPartStructure.OmotholTower());
    /** 奥莫托城仓库。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> OMOTHOL_STORAGE =
            FEATURES.register("omothol_storage", () -> new ACLegacyMultiPartStructure.OmotholStorage());
    /** 深渊废墟。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> ABYRUIN =
            FEATURES.register("abyruin", () -> new ACLegacyStructure.Abyruin());
    /** 深渊石笋（原作 WorldGenAbyssalStalagmite）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> ABYSSAL_STALAGMITE =
            FEATURES.register("abyssal_stalagmite", ACLegacyTerrain.AbyssalStalagmite::new);
    /** 恐惧之地石笋（原作 WorldGenDreadlandsStalagmite）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> DREADLANDS_STALAGMITE =
            FEATURES.register("dreadlands_stalagmite", ACLegacyTerrain.DreadlandsStalagmite::new);
    /** 液态珊瑚湖（原作深渊沼泽 1/6 的 WorldGenAbyLake(liquid_coralium)）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> LIQUID_CORALIUM_LAKE =
            FEATURES.register("liquid_coralium_lake", ACLegacyTerrain.LiquidCoraliumLake::new);
    /** 深渊石湖（原作深渊荒原 15% 的 WorldGenAbyLake(abyssal_stone)）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> ABYSSAL_STONE_LAKE =
            FEATURES.register("abyssal_stone_lake", ACLegacyTerrain.AbyssalStoneLake::new);
    /** 液态反物质湖（原作珊瑚侵染沼泽 10% 的 WorldGenAntimatterLake）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> ANTIMATTER_LAKE =
            FEATURES.register("antimatter_lake", ACLegacyTerrain.AntimatterLake::new);
    /** 锁链。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> CHAINS =
            FEATURES.register("chains", () -> new ACLegacyGenerators.Chains());
    /** 黑暗之地橡树。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> DARKLANDS_OAK_TREE =
            FEATURES.register("darklands_oak_tree", ACLegacyGenerators.DarklandsOakTree::new);
    /** 恐惧之木。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> DREADWOOD_TREE =
            FEATURES.register("dreadwood_tree", ACLegacyGenerators.DreadwoodTree::new);
    /** 死树。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> DEAD_TREE =
            FEATURES.register("dead_tree", ACLegacyGenerators.DeadTree::new);
    /** 暗地小屋（一号）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> HOUSE1 =
            FEATURES.register("house1", ACLegacyStructure.House1::new);
    /** 暗地小屋（二号）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> HOUSE2 =
            FEATURES.register("house2", ACLegacyStructure.House2::new);
    /** 圣裔小殿（塔式，原作 ACscion1）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> SCION1 =
            FEATURES.register("scion1", ACLegacyGenerators.Scion1::new);
    /** 圣裔小殿（模板，原作 ACscion2）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> SCION2 =
            FEATURES.register("scion2", ACLegacyStructure.Scion2::new);

    // ---------------------------------------------------------------- 结构派发器（原作 DarklandsStructureGenerator 的五次骰子）
    /** 黑暗之地：全集（11 种）一次骰子。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> DARKLANDS_GEN_ANY =
            FEATURES.register("darklands_gen_any", () -> new ACStructureDispatch(0));
    /** 黑暗之地：神龛组（5 种）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> DARKLANDS_GEN_SHRINES =
            FEATURES.register("darklands_gen_shrines", () -> new ACStructureDispatch(1));
    /** 黑暗之地：仪式场组（2 种）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> DARKLANDS_GEN_RITUALS =
            FEATURES.register("darklands_gen_rituals", () -> new ACStructureDispatch(2));
    /** 黑暗之地：小屋组（2 种）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> DARKLANDS_GEN_HOUSES =
            FEATURES.register("darklands_gen_houses", () -> new ACStructureDispatch(3));
    /** 黑暗之地：杂项组（2 种）。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> DARKLANDS_GEN_MISC =
            FEATURES.register("darklands_gen_misc", () -> new ACStructureDispatch(4));
    /** 主世界神龛：按配置比例抽神龛 / 仪式场。 */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> OVERWORLD_SHRINE_DISPATCH =
            FEATURES.register("overworld_shrine_dispatch", () -> new ACStructureDispatch(5));

    /** 通用矿脉特征：原作的 `generate_*_ore` 系列全靠这一个特征 + 各自的 JSON 参数复刻。 */
    public static final DeferredHolder<Feature<?>, Feature<ACOreConfig>> ORE_VEINS =
            FEATURES.register("ore_veins", ACOreVeinFeature::new);

    private ACWorldFeatures() {
    }

    public static void register(IEventBus modBus) {
        FEATURES.register(modBus);
    }
}
