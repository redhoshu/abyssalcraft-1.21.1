package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.shinoow.abyssalcraft.client.model.DragonModel;
import com.shinoow.abyssalcraft.common.entity.EntityDragonMinion;
import com.shinoow.abyssalcraft.common.entity.boss.EntityDragonBoss;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * 深渊之龙渲染器（小龙 / Boss 阿索拉共用一个实现）。
 * <p>
 * 原作是 {@code RenderLiving + ModelDragonMinion/Boss}：缩放分别是 0.5 / 1.5，阴影 0.0 / 0.9，
 * 并在模型渲染前做 {@code scale(-1,-1,1)}。这里用 {@link EntityRenderer} 直接摆姿势绘制。
 */
public class DragonRenderer<T extends Entity> extends EntityRenderer<T> {

    private final DragonModel<T> model;
    private final ResourceLocation texture;
    @Nullable
    private final ResourceLocation eyes;
    private final float scale;

    public DragonRenderer(EntityRendererProvider.Context ctx, ModelLayerLocation layer,
                          ResourceLocation texture, @Nullable ResourceLocation eyes,
                          float scale, float shadowRadius) {
        super(ctx);
        this.model = new DragonModel<>(ctx.bakeLayer(layer));
        this.texture = texture;
        this.eyes = eyes;
        this.scale = scale;
        this.shadowRadius = shadowRadius;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTick, PoseStack pose, MultiBufferSource buffer,
                       int packedLight) {
        float t = animTime(entity, partialTick);

        pose.pushPose();
        // 悬空：龙身中心抬到大约半身高，缩放后仍然贴地
        pose.translate(0.0D, 1.6D * this.scale, 0.0D);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        pose.scale(-this.scale, -this.scale, this.scale);

        VertexConsumer bodyBuffer = buffer.getBuffer(RenderType.entityCutoutNoCull(this.texture));
        this.model.renderDragon(pose, bodyBuffer, packedLight, OverlayTexture.NO_OVERLAY, t);

        if (this.eyes != null) {
            VertexConsumer eyeBuffer = buffer.getBuffer(EyesRenderTypes.eyes(this.eyes));
            this.model.renderDragon(pose, eyeBuffer, EyesRenderTypes.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, t);
        }

        pose.popPose();
        super.render(entity, entityYaw, partialTick, pose, buffer, packedLight);
    }

    private static float animTime(Entity entity, float partialTick) {
        if (entity instanceof EntityDragonMinion minion) {
            return minion.prevAnimTime + (minion.animTime - minion.prevAnimTime) * partialTick;
        }
        if (entity instanceof EntityDragonBoss boss) {
            return boss.prevAnimTime + (boss.animTime - boss.prevAnimTime) * partialTick;
        }
        return entity.tickCount + partialTick;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.texture;
    }
}

