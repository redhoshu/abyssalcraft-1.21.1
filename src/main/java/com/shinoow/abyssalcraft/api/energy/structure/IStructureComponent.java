package com.shinoow.abyssalcraft.api.energy.structure;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;

/**
 * 能量之地里的组件方块实体（原作 {@code IStructureComponent}）。
 * <p>
 * 组件自己不知道结构在哪，由主方块在 {@code validate} 时把基准位置写进来。
 */
public interface IStructureComponent {

    boolean isInMultiblock();

    void setInMultiblock(boolean value);

    @Nullable
    BlockPos getBasePosition();

    void setBasePosition(@Nullable BlockPos pos);
}
