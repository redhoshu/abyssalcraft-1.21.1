package com.shinoow.abyssalcraft.common.energy;

import net.minecraft.util.StringRepresentable;

/**
 * PE 机器种类（四个维度的能量网络共用）。
 */
public enum PeDeviceKind implements StringRepresentable {
    /** 能量基座：存 PE，放在上面的 PE 物品按 20/tick 充电（原作 TileEntityEnergyPedestal）。 */
    PEDESTAL("pedestal", 5_000, 0.0F),
    /**
     * 能量收集器：原作容量 1000，<b>自身不产 PE</b>（{@code TileEntityEnergyCollector} 连
     * {@code ITickable} 都没实现），全靠雕像（能量操纵器）按 {@code PEUtils.transferPEToCollectors} 灌进来。
     */
    COLLECTOR("collector", 1_000, 0.0F),
    /** 能量中继器：原作容量 500，每 20 tick 从背面抽 10、每 40 tick 往正面推 20。 */
    RELAY("relay", 500, 0.0F),
    /** 能量容器：大容量储存。 */
    CONTAINER("container", 100_000, 0.0F);

    public static final com.mojang.serialization.Codec<PeDeviceKind> CODEC =
            StringRepresentable.fromEnum(PeDeviceKind::values);

    private final String name;
    private final int capacity;
    private final float generation;

    PeDeviceKind(String name, int capacity, float generation) {
        this.name = name;
        this.capacity = capacity;
        this.generation = generation;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public int capacity() {
        return capacity;
    }

    /** 每 tick 自产 PE（仅收集器非零）。 */
    public float generation() {
        return generation;
    }
}
