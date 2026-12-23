package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shinoow.abyssalcraft.client.model.GhoulModel;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityShadowGhoul;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

/**
 * 暗影食尸鬼渲染器（原作 {@code RenderShadowGhoul}）：
 * 本体不直接画，改由 {@link ShadowBodyLayer} 按自身亮度做半透明叠加。
 */
public class ShadowGhoulRenderer extends GhoulRenderer<EntityShadowGhoul> {

    public ShadowGhoulRenderer(EntityRendererProvider.Context context) {
        super(context, entity -> SHADOW_GHOUL, SHADOW_GHOUL_EYES);
        this.addLayer(new ShadowBodyLayer(this));
    }

    @Override
    protected boolean isBodyVisible(EntityShadowGhoul entity) {
        return false;
    }

    /** 半透明本体层：alpha = 实体亮度，和原作 GlStateManager.color 的做法一致。 */
    static class ShadowBodyLayer extends RenderLayer<EntityShadowGhoul, GhoulModel<EntityShadowGhoul>> {

        private final RenderType renderType = RenderType.entityTranslucent(SHADOW_GHOUL);

        ShadowBodyLayer(RenderLayerParent<EntityShadowGhoul, GhoulModel<EntityShadowGhoul>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, EntityShadowGhoul entity,
                           float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                           float netHeadYaw, float headPitch) {
            // 原作取实体的 lightmap 亮度当 alpha；1.21 改为按所在位置亮度换算，暗处更透明
            float light = entity.level().getMaxLocalRawBrightness(entity.blockPosition()) / 15.0F;
            int alpha = Mth.clamp((int) ((0.35F + 0.65F * light) * 255.0F), 60, 255);
            VertexConsumer consumer = buffer.getBuffer(this.renderType);
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight,
                    OverlayTexture.NO_OVERLAY, (alpha << 24) | 0xFFFFFF);
        }
    }
}
