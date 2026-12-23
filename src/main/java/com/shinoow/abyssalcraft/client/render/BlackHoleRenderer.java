package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.shinoow.abyssalcraft.common.entity.misc.EntityBlackHole;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * 黑洞渲染，1:1 对应原作 {@code RenderBlackHole}：
 * <ul>
 *   <li>永远面向玩家的 4×4 广告牌（scale = 2）；</li>
 *   <li>贴图 {@code textures/model/black_hole.png}；</li>
 *   <li>绕 Z 轴每 tick 转 2°，并用 {@code sin(ticks / 10) * 0.05} 做 X/Y 轻微抖动。</li>
 * </ul>
 */
public class BlackHoleRenderer extends EntityRenderer<EntityBlackHole> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("abyssalcraft", "textures/model/black_hole.png");

    public BlackHoleRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(EntityBlackHole entity, float entityYaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int packedLight) {
        float ticks = entity.tickCount + partialTick;
        float wobble = ticks / 10.0F;
        float wobbleX = (float) (Math.sin(wobble) * 0.05F) + 1.0F;
        float wobbleY = (float) (Math.sin(wobble) * -0.05F) + 1.0F;

        pose.pushPose();
        pose.translate(0.0D, 0.5D, 0.0D);
        pose.scale(wobbleX, wobbleY, 1.0F);
        pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
        pose.mulPose(Axis.ZP.rotationDegrees(ticks * 2.0F));

        float scale = 2.0F;
        Matrix4f matrix = pose.last().pose();
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
        consumer.addVertex(matrix, -scale, -scale, 0.0F).setColor(255, 255, 255, 255)
                .setUv(0.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight)
                .setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, -scale, scale, 0.0F).setColor(255, 255, 255, 255)
                .setUv(0.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight)
                .setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, scale, scale, 0.0F).setColor(255, 255, 255, 255)
                .setUv(1.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight)
                .setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, scale, -scale, 0.0F).setColor(255, 255, 255, 255)
                .setUv(1.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight)
                .setNormal(0.0F, 0.0F, 1.0F);

        pose.popPose();
        super.render(entity, entityYaw, partialTick, pose, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityBlackHole entity) {
        return TEXTURE;
    }
}
