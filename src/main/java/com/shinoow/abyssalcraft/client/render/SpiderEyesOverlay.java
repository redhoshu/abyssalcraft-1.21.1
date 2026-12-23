package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiSpider;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** 反蜘蛛的发光眼层（原作 {@code LayerEyes} + {@code anti/spider_eyes.png}）。 */
public class SpiderEyesOverlay extends RenderLayer<EntityAntiSpider, SpiderModel<EntityAntiSpider>> {

    private static final int FULL_BRIGHT = EyesRenderTypes.FULL_BRIGHT;
    private static final ResourceLocation EYES =
            ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "textures/model/anti/spider_eyes.png");
    private static final RenderType RENDER_TYPE = EyesRenderTypes.eyes(EYES);

    public SpiderEyesOverlay(RenderLayerParent<EntityAntiSpider, SpiderModel<EntityAntiSpider>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, EntityAntiSpider entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        VertexConsumer consumer = buffer.getBuffer(RENDER_TYPE);
        this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
    }
}

