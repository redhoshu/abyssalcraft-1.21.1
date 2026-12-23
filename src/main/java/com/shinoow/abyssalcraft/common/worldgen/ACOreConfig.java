package com.shinoow.abyssalcraft.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * 通用「矿脉」特征配置，用来把原作散落在 {@code AbyssalCraftWorldGenerator} 与各群系
 * {@code decorate()} 里的硬编码矿脉参数搬到 JSON 里。
 *
 * <p>一条配置 = 一个群系 / 一个维度的一套矿脉规则：
 * <ul>
 *   <li>{@code ore}：长出来的矿石方块；</li>
 *   <li>{@code targets}：允许被替换的基岩方块（原作各群系的 {@code Predicate<IBlockState>}）；</li>
 *   <li>{@code min_veins}/{@code max_veins}：每区块尝试条数（相等即固定条数）；</li>
 *   <li>{@code min_size}/{@code max_size}：单条矿脉大小；{@code 0} 表示「单方块替换」模式
 *       （原作珊瑚侵染沼泽把铁/煤直接点成珊瑚矿那种）；</li>
 *   <li>{@code min_y}/{@code max_y}：生成高度区间（含端点）；</li>
 *   <li>{@code dimension}：限定维度 id，空串表示不限；</li>
 *   <li>{@code gate}：对应的 {@code generate_*} 配置项名，空串表示不受开关控制。</li>
 * </ul>
 */
public record ACOreConfig(BlockState ore, List<BlockState> targets,
                          int minVeins, int maxVeins, int minSize, int maxSize,
                          int minY, int maxY, String dimension, String gate)
        implements FeatureConfiguration {

    public static final Codec<ACOreConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockState.CODEC.fieldOf("ore").forGetter(ACOreConfig::ore),
            BlockState.CODEC.listOf().fieldOf("targets").forGetter(ACOreConfig::targets),
            Codec.INT.optionalFieldOf("min_veins", 1).forGetter(ACOreConfig::minVeins),
            Codec.INT.optionalFieldOf("max_veins", 1).forGetter(ACOreConfig::maxVeins),
            Codec.INT.optionalFieldOf("min_size", 1).forGetter(ACOreConfig::minSize),
            Codec.INT.optionalFieldOf("max_size", 1).forGetter(ACOreConfig::maxSize),
            Codec.INT.optionalFieldOf("min_y", 0).forGetter(ACOreConfig::minY),
            Codec.INT.optionalFieldOf("max_y", 63).forGetter(ACOreConfig::maxY),
            Codec.STRING.optionalFieldOf("dimension", "").forGetter(ACOreConfig::dimension),
            Codec.STRING.optionalFieldOf("gate", "").forGetter(ACOreConfig::gate)
    ).apply(instance, ACOreConfig::new));
}
