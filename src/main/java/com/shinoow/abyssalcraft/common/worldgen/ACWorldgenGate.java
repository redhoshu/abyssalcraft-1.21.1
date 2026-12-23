package com.shinoow.abyssalcraft.common.worldgen;

import com.shinoow.abyssalcraft.config.ACConfig;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * 世界生成开关闸门。
 *
 * <p>原作的世界生成是代码驱动，所以 {@code generateXXX} 系列配置项直接在主世界/维度生成器里生效。
 * 1.21 改成数据驱动的 placed_feature 之后，JSON 读不到配置，于是把「这个结构要不要长」这一步
 * 收回到 Feature 的 {@code place()} 入口，用本类统一判定，语义与原作一致。</p>
 *
 * <p>只负责**开关**；概率仍由 placed_feature 的 {@code rarity_filter} 控制。</p>
 */
public final class ACWorldgenGate {

    private ACWorldgenGate() {}

    /** 该 Feature 是否被配置允许生成。 */
    public static boolean allowed(Feature<?> feature) {
        // ---------------- 黑暗之地系（含神龛 / 仪式场 / 高台神龛 / 小屋 / 圣裔 / 巢穴 / 神殿）
        if (feature instanceof ACDarklandsStructures.Base
                || feature instanceof ACLegacyStructure.DarklandsGroundStructure
                || feature instanceof ACLegacyStructure.DarkShrine
                || feature instanceof ACLegacyMultiPartStructure.ChagarothLair
                || feature instanceof ACLegacyMultiPartStructure.ChagarothEntrance
                || feature instanceof ACLegacyMultiPartStructure.JzaharTemple) {
            return ACConfig.flag(ACConfig.GENERATE_DARKLANDS_STRUCTURES);
        }
        // ---------------- 奥莫索尔城
        if (feature instanceof ACLegacyMultiPartStructure.OmotholBuilding
                || feature instanceof ACLegacyMultiPartStructure.OmotholTemple
                || feature instanceof ACLegacyMultiPartStructure.OmotholTower
                || feature instanceof ACLegacyMultiPartStructure.OmotholStorage) {
            return ACConfig.flag(ACConfig.GENERATE_OMOTHOL_STRUCTURES);
        }
        // ---------------- 墓地
        if (feature instanceof ACLegacyStructure.Graveyard) {
            return ACConfig.flag(ACConfig.GENERATE_GRAVEYARDS);
        }
        // ---------------- 修格斯坑
        if (feature instanceof ACLegacyStructure.ShoggothLair) {
            return ACConfig.flag(ACConfig.GENERATE_SHOGGOTH_LAIRS);
        }
        // ---------------- 深渊荒原废墟 / 石笋 / 湖泊
        if (feature instanceof ACLegacyStructure.Abyruin) {
            return ACConfig.flag(ACConfig.GENERATE_ABYSSAL_WASTELAND_RUINS);
        }
        if (feature instanceof ACLegacyTerrain.DreadlandsStalagmite) {
            return ACConfig.flag(ACConfig.GENERATE_DREADLANDS_STALAGMITE);
        }
        if (feature instanceof ACLegacyTerrain.LiquidCoraliumLake) {
            return ACConfig.flag(ACConfig.GENERATE_CORALIUM_LAKE);
        }
        return true;
    }
}
