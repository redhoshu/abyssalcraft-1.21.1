package com.shinoow.abyssalcraft.api.energy;

/**
 * 可存储潜在能量（PE）的容器。
 * <p>
 * 对应原作 {@code api/energy/IEnergyContainer} 的 1.21.1 版本：
 * 接口语义保持一致（float 存量、int 容量、add 返回溢出量），
 * 但把 {@code PEUtils} 里的默认实现内联进来，避免原版静态工具类的强耦合。
 */
public interface IEnergyContainer {

    /** 当前存储的潜在能量。 */
    float getContainedEnergy();

    /** 容量上限。 */
    int getMaxEnergy();

    /** 直接设置存量（会被夹到 0..容量）。 */
    void setEnergy(float energy);

    /**
     * 加入能量。
     *
     * @return 装不下的溢出量
     */
    default float addEnergy(float energy) {
        if (energy <= 0) {
            return 0;
        }
        float space = getMaxEnergy() - getContainedEnergy();
        float accepted = Math.min(space, energy);
        setEnergy(getContainedEnergy() + accepted);
        return energy - accepted;
    }

    /**
     * 抽取能量。
     *
     * @return 实际抽走的量
     */
    default float consumeEnergy(float energy) {
        if (energy <= 0) {
            return 0;
        }
        float taken = Math.min(getContainedEnergy(), energy);
        setEnergy(getContainedEnergy() - taken);
        return taken;
    }

    /** 是否还能接收（有剩余空间且允许外部输入）。 */
    default boolean canAcceptPE() {
        return getContainedEnergy() < getMaxEnergy();
    }

    /** 是否还有可输出的能量。 */
    default boolean canTransferPE() {
        return getContainedEnergy() > 0;
    }
}
