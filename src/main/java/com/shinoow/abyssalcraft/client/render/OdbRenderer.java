package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shinoow.abyssalcraft.common.entity.misc.EntityODBPrimed;
import com.shinoow.abyssalcraft.common.entity.misc.EntityODBcPrimed;
import com.shinoow.abyssalcraft.registry.ACBlocks;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

/**
 * 已点燃的湮灭弹渲染（原作 {@code RenderODB}）：画 ODB 方块本体 + 引信末尾放大。
 */
public class OdbRenderer extends EntityRenderer<EntityODBPrimed> {

    public OdbRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    @Override
    public void render(EntityODBPrimed entity, float entityYaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTick, pose, buffer, packedLight);
        OdbRenderUtil.render(ACBlocks.OBLIVION_DEATHBOMB.get().defaultBlockState(),
                entity.fuse, partialTick, pose, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityODBPrimed entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    /** 压缩版渲染（原作 {@code RenderODBc}），与上面同一套逻辑，只是方块不同。 */
    public static class Core extends EntityRenderer<EntityODBcPrimed> {

        public Core(EntityRendererProvider.Context context) {
            super(context);
            this.shadowRadius = 0.5F;
        }

        @Override
        public void render(EntityODBcPrimed entity, float entityYaw, float partialTick, PoseStack pose,
                           MultiBufferSource buffer, int packedLight) {
            super.render(entity, entityYaw, partialTick, pose, buffer, packedLight);
            OdbRenderUtil.render(ACBlocks.ODB_CORE.get().defaultBlockState(),
                    entity.fuse, partialTick, pose, buffer, packedLight);
        }

        @Override
        public ResourceLocation getTextureLocation(EntityODBcPrimed entity) {
            return TextureAtlas.LOCATION_BLOCKS;
        }
    }
}
