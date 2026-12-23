package com.shinoow.abyssalcraft.api.dimension;

import java.util.HashSet;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

/**
 * 单个维度的传送门数据（原作 {@code api/dimension/DimensionData}）。
 * <p>
 * 原作以 {@code int} 维度 id 为主键；1.21 没有数字维度 id，这里换成 {@link ResourceLocation}，
 * 其余字段（颜色、钥匙等级、可连维度、传送门可能生成的生物、传送门贴图覆写）保持一致。
 */
public class DimensionData {

    private int r, g, b;
    private int gatewayKey;
    private final ResourceLocation id;
    private final Set<ResourceLocation> connectedDimensions;
    private EntityType<?> mobType;
    private final ResourceLocation overlay;

    private DimensionData(Builder builder) {
        this.id = builder.id;
        this.r = builder.r;
        this.g = builder.g;
        this.b = builder.b;
        this.gatewayKey = builder.gatewayKey;
        this.connectedDimensions = builder.connectedDimensions;
        this.mobType = builder.mobType;
        this.overlay = builder.overlay;
    }

    /** 红色分量。 */
    public int getR() {
        return r;
    }

    /** 绿色分量。 */
    public int getG() {
        return g;
    }

    /** 蓝色分量。 */
    public int getB() {
        return b;
    }

    /** 改传送门边框颜色；任一分量传 -1 表示该分量不变（同原作）。 */
    public void changeColor(int r, int g, int b) {
        if (r >= 0) {
            this.r = r;
        }
        if (g >= 0) {
            this.g = g;
        }
        if (b >= 0) {
            this.b = b;
        }
    }

    public ResourceLocation getId() {
        return id;
    }

    /**
     * 需要的界门钥匙等级：0 = 界门钥匙、1 = 恐惧之地灌注钥匙、2 = 奥穆索锻造钥匙、3 = 银钥匙。
     */
    public int getGatewayKey() {
        return gatewayKey;
    }

    public void setGatewayKey(int key) {
        this.gatewayKey = key;
    }

    /** 本维度连通的维度；两边互相连通才能开门，空集合表示不限制。 */
    public Set<ResourceLocation> getConnectedDimensions() {
        return connectedDimensions;
    }

    /** 传送门偶尔生成的生物，可为空。 */
    @Nullable
    public EntityType<?> getMobType() {
        return mobType;
    }

    public void setMobType(@Nullable EntityType<?> type) {
        this.mobType = type;
    }

    /** 传送门贴图覆写，可为空。 */
    @Nullable
    public ResourceLocation getOverlay() {
        return overlay;
    }

    public static class Builder {

        private final ResourceLocation id;
        private int r = 1, g = 1, b = 1;
        private int gatewayKey;
        private final Set<ResourceLocation> connectedDimensions = new HashSet<>();
        private EntityType<?> mobType;
        private ResourceLocation overlay;

        public Builder(ResourceLocation id) {
            this.id = id;
        }

        /** 传送门颜色，各分量 0–255。 */
        public Builder setColor(int r, int g, int b) {
            this.r = r;
            this.g = g;
            this.b = b;
            return this;
        }

        public Builder setGatewayKey(int gatewayKey) {
            this.gatewayKey = gatewayKey;
            return this;
        }

        /** 添加一个连通维度；一个都不加表示该维度不限制。 */
        public Builder addConnectedDimension(ResourceLocation id) {
            connectedDimensions.add(id);
            return this;
        }

        public Builder setMob(EntityType<?> mobType) {
            this.mobType = mobType;
            return this;
        }

        public Builder setOverlay(ResourceLocation overlay) {
            this.overlay = overlay;
            return this;
        }

        public DimensionData build() {
            return new DimensionData(this);
        }
    }
}
