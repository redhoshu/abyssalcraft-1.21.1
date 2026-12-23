package com.shinoow.abyssalcraft.api.energy.structure;

import com.shinoow.abyssalcraft.api.energy.AmplifierType;
import com.shinoow.abyssalcraft.api.knowledge.IResearchItem;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 能量之地（原作 {@code IPlaceOfPower}）。
 * <p>
 * 「能量之地」是能安全产出 PE 的多方块结构：中心变成 {@code multi_block} 主方块，
 * 四周的雕像/操纵器作为组件获得增幅。
 */
public interface IPlaceOfPower {

    /** 结构标识，同时用于存档与渲染查找。 */
    ResourceLocation getId();

    /** 名称键，形如 {@code ac.structure.<path>}。 */
    default String getUnlocalizedName() {
        return "ac.structure." + getId().getPath();
    }

    /** 描述键，形如 {@code ac.structure.<path>.description}。 */
    default String getDescriptionKey() {
        return getUnlocalizedName() + ".description";
    }

    /** 所需材料键，形如 {@code ac.structure.<path>.blocks}。 */
    default String getRequiredBlocksKey() {
        return getUnlocalizedName() + ".blocks";
    }

    /** 需要的死灵之书等级。 */
    default int getBookType() {
        return 0;
    }

    @Nullable
    IResearchItem getResearchItem();

    /** 检查当前摆放是否构成该结构（不动世界）。 */
    boolean canConstruct(Level level, BlockPos pos, Player player);

    /** 成型：中心替换为 multi_block，并登记组件。 */
    void construct(ServerLevel level, BlockPos pos);

    /** 复查结构是否仍然成立（拆方块后调用）。 */
    boolean validate(Level level, BlockPos pos);

    /** 对结构内组件提供的增幅。 */
    float getAmplifier(AmplifierType type);

    /** 环境效果间隔（tick），0 表示无。 */
    default int getAmbientEffectCooldown() {
        return 0;
    }

    default void triggerAmbientEffect(ServerLevel level, BlockPos pos) {}
}
