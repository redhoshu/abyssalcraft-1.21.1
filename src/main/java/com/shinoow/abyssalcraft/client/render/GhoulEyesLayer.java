package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shinoow.abyssalcraft.client.model.GhoulModel;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityGhoulBase;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** 发光眼层（原作 {@code LayerEyes}）：用眼睛贴图覆盖一层自发光。 */
public class GhoulEyesLayer<T extends EntityGhoulBase, M extends GhoulModel<T>> extends RenderLayer<T, M> {

    private static final int FULL_BRIGHT = EyesRenderTypes.FULL_BRIGHT;

    private final RenderType renderType;

    public GhoulEyesLayer(RenderLayerParent<T, M> parent, ResourceLocation texture) {
        super(parent);
        this.renderType = EyesRenderTypes.eyes(texture);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        VertexConsumer consumer = buffer.getBuffer(this.renderType);
        this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
    }
}


