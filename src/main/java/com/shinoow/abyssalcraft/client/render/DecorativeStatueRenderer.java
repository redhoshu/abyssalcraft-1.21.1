package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.shinoow.abyssalcraft.client.obj.ObjModelData;
import com.shinoow.abyssalcraft.client.obj.ObjModelManager;
import com.shinoow.abyssalcraft.common.block.DecorativeStatueBlock;
import com.shinoow.abyssalcraft.common.blockentity.DecorativeStatueBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

/**
 * 装饰雕像渲染器：与 {@link StatueRenderer} 同一套 OBJ 四边形绘制，只是模型 id 会剥掉 {@code decorative_} 前缀，
 * 直接复用七尊崇拜雕像的几何数据（原作装饰雕像也是引用同一批 {@code *.obj}）。
 */
public class DecorativeStatueRenderer implements BlockEntityRenderer<DecorativeStatueBlockEntity> {

    public DecorativeStatueRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(DecorativeStatueBlockEntity blockEntity, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (!(blockEntity.getBlockState().getBlock() instanceof DecorativeStatueBlock statue)) {
            return;
        }
        ObjModelData data = ObjModelManager.get(DecorativeStatueBlock.modelIdOf(statue));
        if (data.quads().isEmpty()) {
            return;
        }

        Direction facing = blockEntity.getBlockState().getValue(HorizontalDirectionalBlock.FACING);

        pose.pushPose();
        pose.translate(0.5D, 0.0D, 0.5D);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
        pose.translate(-0.5D, 0.0D, -0.5D);

        PoseStack.Pose entry = pose.last();
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(data.texture()));
        for (ObjModelData.Quad quad : data.quads()) {
            for (int i = 0; i < 4; i++) {
                float[] p = quad.pos()[i];
                float[] uv = quad.uv()[i];
                consumer.addVertex(entry, p[0], p[1], p[2])
                        .setColor(255, 255, 255, 255)
                        .setUv(uv[0], uv[1])
                        .setOverlay(packedOverlay)
                        .setLight(packedLight)
                        .setNormal(entry, quad.normal()[0], quad.normal()[1], quad.normal()[2]);
            }
        }
        pose.popPose();
    }
}
