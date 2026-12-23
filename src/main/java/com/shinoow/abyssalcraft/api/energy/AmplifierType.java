package com.shinoow.abyssalcraft.api.energy;

/**
 * 增幅类型（原作 {@code EnergyEnum.AmplifierType}）。
 * <p>
 * 「能量之地」多方块结构可以给结构内的雕像/操纵器提供这三类加成。
 */
public enum AmplifierType {

    /** 作用范围。 */
    RANGE("range"),
    /** 持续时间。 */
    DURATION("duration"),
    /** 输出功率。 */
    POWER("power");

    private final String unlocalizedName;

    AmplifierType(String unlocalizedName) {
        this.unlocalizedName = unlocalizedName;
    }

    public String getUnlocalizedName() {
        return unlocalizedName;
    }
}
