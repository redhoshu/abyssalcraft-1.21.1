package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * ODB / ODBc 点燃实体的公共绘制（原作 {@code RenderODB} / {@code RenderODBc}）：
 * <ol>
 *   <li>引信最后 10 tick 整体放大（{@code 1 + f^4 * 0.3}）；</li>
 *   <li>{@code fuse / 5 % 2 == 0} 时，在旋转 -90° 的平面上再叠一层全亮、半透明白色方块，
 *       透明度 {@code (1 - (fuse+1)/100) * 0.8}，越接近爆炸越白——这就是原作的“末段白闪”。</li>
 * </ol>
 */
public final class OdbRenderUtil {

    private OdbRenderUtil() {}

    /**
     * @param fuse         实体当前引信（整数 tick）
     * @param partialTick  帧插值
     */
    public static void render(BlockState state, int fuse, float partialTick, PoseStack pose,
                              MultiBufferSource buffer, int light) {
        float remaining = fuse - partialTick;

        pose.pushPose();
        pose.translate(0.0D, 0.5D, 0.0D);

        float scaled = remaining + 1.0F;
        if (scaled < 10.0F) {
            float f = 1.0F - scaled / 10.0F;
            f = Math.max(0.0F, Math.min(1.0F, f));
            f = f * f;
            f = f * f;
            float scale = 1.0F + f * 0.3F;
            pose.scale(scale, scale, scale);
        }

        pose.translate(-0.5D, -0.5D, 0.5D);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, buffer, light,
                OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        pose.popPose();

        // ---- 末段白闪：原作 fuse / 5 % 2 == 0 时补一层旋转 90° 的全亮半透明白方块 ----
        if (fuse / 5 % 2 == 0) {
            float alpha = (1.0F - scaled / 100.0F) * 0.8F;
            final float flashAlpha = Math.max(0.0F, Math.min(1.0F, alpha));
            pose.pushPose();
            pose.translate(0.0D, 0.5D, 0.0D);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-90.0F));
            pose.translate(-1.0F, 0.0F, 0.0F);
            pose.translate(-0.5D, -0.5D, 0.5D);
            MultiBufferSource flash = type -> new AlphaFullBright(buffer.getBuffer(type), flashAlpha);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, flash,
                    0xF000F0, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.translucent());
            pose.popPose();
        }
    }

    /** 顶点级改写：alpha 乘系数、光照强制全亮（原作 {@code renderBlockBrightness(state, 1.0F)} + {@code color(1,1,1,f2)}）。 */
    private static final class AlphaFullBright implements VertexConsumer {

        private static final int FULL_BRIGHT = 0xF000F0;

        private final VertexConsumer delegate;
        private final float alpha;

        private AlphaFullBright(VertexConsumer delegate, float alpha) {
            this.delegate = delegate;
            this.alpha = alpha;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int a) {
            this.delegate.setColor(red, green, blue, (int) (a * this.alpha));
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.delegate.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            this.delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            this.delegate.setUv2(FULL_BRIGHT & 0xFFFF, FULL_BRIGHT >> 16 & 0xFFFF);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            this.delegate.setNormal(x, y, z);
            return this;
        }
    }
}
