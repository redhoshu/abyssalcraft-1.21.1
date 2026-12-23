package com.shinoow.abyssalcraft.api.energy.structure;

import com.shinoow.abyssalcraft.api.energy.AmplifierType;
import javax.annotation.Nullable;

/**
 * 可作为能量之地「主方块」的方块实体（原作 {@code IStructureBase}）。
 */
public interface IStructureBase {

    @Nullable
    IPlaceOfPower getMultiblock();

    void setMultiblock(@Nullable IPlaceOfPower multiblock);

    /** 转发主方块的增幅数值，没有结构时返回 0。 */
    default float getAmplifier(AmplifierType type) {
        IPlaceOfPower place = getMultiblock();
        return place == null ? 0.0F : place.getAmplifier(type);
    }
}
