package com.shinoow.abyssalcraft.client.render;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiGhoul;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiSkeleton;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * 反物质食尸鬼 / 反骷髅的渲染器（原作 {@code RenderAntiGhoul} / {@code RenderAntiSkeleton}）。
 * <p>
 * 反食尸鬼沿用食尸鬼模型，只把贴图换成 {@code anti/depths_ghoul.png}（原作就是这么用的）；
 * 反骷髅用原版骷髅模型 + {@code anti/skeleton.png}，带盔甲层。
 */
public final class AntiRenderers {

    private static final ResourceLocation ANTI_GHOUL_TEX =
            ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "textures/model/anti/depths_ghoul.png");
    private static final ResourceLocation ANTI_SKELETON_TEX =
            ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "textures/model/anti/skeleton.png");

    private AntiRenderers() {}

    public static GhoulRenderer<EntityAntiGhoul> antiGhoul(EntityRendererProvider.Context context) {
        return new GhoulRenderer<>(context, entity -> ANTI_GHOUL_TEX, null);
    }

    public static MobRenderer<EntityAntiSkeleton, SkeletonModel<EntityAntiSkeleton>> antiSkeleton(
            EntityRendererProvider.Context context) {
        return new AntiSkeletonRenderer(context);
    }

    /** 反骷髅渲染器：原版骷髅模型 + 反物质贴图 + 盔甲层，阴影 0.5。 */
    public static class AntiSkeletonRenderer
            extends MobRenderer<EntityAntiSkeleton, SkeletonModel<EntityAntiSkeleton>> {

        public AntiSkeletonRenderer(EntityRendererProvider.Context context) {
            super(context, new SkeletonModel<>(context.bakeLayer(ModelLayers.SKELETON)), 0.5F);
            this.addLayer(new HumanoidArmorLayer<>(
                    this,
                    new SkeletonModel<>(context.bakeLayer(ModelLayers.SKELETON_INNER_ARMOR)),
                    new SkeletonModel<>(context.bakeLayer(ModelLayers.SKELETON_OUTER_ARMOR)),
                    context.getModelManager()));
        }

        @Override
        public ResourceLocation getTextureLocation(EntityAntiSkeleton entity) {
            return ANTI_SKELETON_TEX;
        }
    }
}
