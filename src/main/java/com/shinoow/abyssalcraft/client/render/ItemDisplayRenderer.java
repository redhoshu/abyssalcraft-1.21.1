package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.shinoow.abyssalcraft.common.blockentity.ItemDisplayHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 祭坛/基座上的供品渲染：物品悬浮、缓慢自转。
 * <p>
 * 1.21.1 取消 {@code TileEntitySpecialRenderer} 后，需要在
 * {@code EntityRenderersEvent.RegisterRenderers} 里按方块实体类型注册。
 */
public class ItemDisplayRenderer<T extends BlockEntity & ItemDisplayHolder> implements BlockEntityRenderer<T> {

    public ItemDisplayRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(T blockEntity, float partialTick, PoseStack pose, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        ItemStack stack = blockEntity.getDisplayedItem();
        if (stack.isEmpty()) {
            return;
        }
        Level level = blockEntity.getLevel();
        long gameTime = level == null ? 0L : level.getGameTime();

        pose.pushPose();
        pose.translate(0.5D, blockEntity.getDisplayHeight(), 0.5D);
        pose.mulPose(Axis.YP.rotationDegrees((gameTime + partialTick) * 2.0F));
        pose.scale(0.55F, 0.55F, 0.55F);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED,
                packedLight, packedOverlay, pose, buffer, level, 0);
        pose.popPose();
    }
}
