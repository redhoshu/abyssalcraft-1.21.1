package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * 通用发光眼层（原作 {@code LayerEyes} 的人形版）：用眼睛贴图整层自发光覆盖。
 * 贴图可按实体变化（深渊僵尸的 shinoow 彩蛋要换旧版眼睛），RenderType 缓存起来避免每帧重建。
 */
public class EyesOverlayLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {

    private static final int FULL_BRIGHT = EyesRenderTypes.FULL_BRIGHT;

    private final Function<T, ResourceLocation> texture;
    private final Map<ResourceLocation, RenderType> cache = new HashMap<>();

    public EyesOverlayLayer(RenderLayerParent<T, M> parent, Function<T, ResourceLocation> texture) {
        super(parent);
        this.texture = texture;
    }

    public EyesOverlayLayer(RenderLayerParent<T, M> parent, ResourceLocation texture) {
        this(parent, entity -> texture);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        ResourceLocation location = this.texture.apply(entity);
        RenderType renderType = this.cache.computeIfAbsent(location, EyesRenderTypes::eyes);
        VertexConsumer consumer = buffer.getBuffer(renderType);
        this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
    }
}

