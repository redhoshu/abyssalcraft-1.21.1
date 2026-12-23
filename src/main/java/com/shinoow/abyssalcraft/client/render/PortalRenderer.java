package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.dimension.DimensionData;
import com.shinoow.abyssalcraft.api.dimension.DimensionDataRegistry;
import com.shinoow.abyssalcraft.common.entity.misc.EntityPortal;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * 门户渲染（原作 {@code client/render/entity/RenderPortal}）：一张始终朝向镜头的黑洞贴图，
 * 缓慢自转 + 呼吸式缩放，并按目标维度的 {@link DimensionData} 染色。
 * <p>
 * 原作的几个细节都在这里对齐：
 * <ul>
 *   <li>开启动画是 <b>30</b> tick 从 0 缩到 1（{@code ticksExisted <= 30}），不是 20；</li>
 *   <li>呼吸缩放是 {@code wobbleX = sin(t/10)*0.05 + 1}、{@code wobbleY = -sin(t/10)*0.05 + 1}
 *       两个**独立**的轴，然后整体再乘 {@code (1, 1.5, 1)} 拉长；</li>
 *   <li>贴图先按维度 RGB 着色（{@code data.getR()/255} 等），漆黑维度（暗界 0,0,0）就是全黑；</li>
 *   <li>维度数据带 {@code overlay} 时（奥莫索尔的门），再以纯白叠一张上去。</li>
 * </ul>
 */
public class PortalRenderer extends EntityRenderer<EntityPortal> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "textures/model/black_hole.png");

    public PortalRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityPortal entity) {
        return TEXTURE;
    }

    @Override
    public void render(EntityPortal entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        float age = entity.tickCount + partialTick;
        // 原作 getEntityTexture 之外的第一段：出生 30 tick 内按比例长大
        float open = entity.tickCount <= 30 ? Math.max(0.05F, age / 30.0F) : 1.0F;
        float wobble = (entity.clientTicks + partialTick) / 10.0F;
        float wobbleX = (float) Math.sin(wobble) * 0.05F + 1.0F;
        float wobbleY = (float) Math.sin(wobble) * -1.0F * 0.05F + 1.0F;

        DimensionData data = DimensionDataRegistry.instance()
                .getDataForDim(entity.getDestination().location());
        int red = 255;
        int green = 255;
        int blue = 255;
        ResourceLocation overlay = null;
        if (data != null) {
            red = data.getR();
            green = data.getG();
            blue = data.getB();
            overlay = data.getOverlay();
        }

        poseStack.pushPose();
        poseStack.translate(0.0F, 1.0F, 0.0F);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        // 原作的两次 scale 是累积的：(f or wobbleX, f or wobbleY) 再乘 (1, 1.5, 1)
        poseStack.scale(open * wobbleX, open * wobbleY * 1.5F, 1.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(entity.clientTicks + partialTick));

        Matrix4f matrix = poseStack.last().pose();
        quad(buffer.getBuffer(RenderType.entityTranslucent(TEXTURE)), matrix, packedLight, red, green, blue);
        if (overlay != null) {
            quad(buffer.getBuffer(RenderType.entityTranslucent(overlay)), matrix, packedLight, 255, 255, 255);
        }

        poseStack.popPose();

        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static void quad(VertexConsumer consumer, Matrix4f matrix, int light, int red, int green, int blue) {
        vertex(consumer, matrix, -1.0F, -1.0F, 0.0F, 1.0F, light, red, green, blue);
        vertex(consumer, matrix, -1.0F, 1.0F, 0.0F, 0.0F, light, red, green, blue);
        vertex(consumer, matrix, 1.0F, 1.0F, 1.0F, 0.0F, light, red, green, blue);
        vertex(consumer, matrix, 1.0F, -1.0F, 1.0F, 1.0F, light, red, green, blue);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, float x, float y, float u, float v,
                               int light, int red, int green, int blue) {
        consumer.addVertex(matrix, x, y, 0.0F)
                .setColor(red, green, blue, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(0.0F, 0.0F, 1.0F);
    }
}
