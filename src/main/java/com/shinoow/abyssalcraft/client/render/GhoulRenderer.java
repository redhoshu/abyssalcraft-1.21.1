package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.client.model.GhoulModel;
import com.shinoow.abyssalcraft.client.model.GhoulModelLayers;
import com.shinoow.abyssalcraft.common.entity.ghoul.EntityGhoulBase;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.function.Function;

/**
 * 食尸鬼通用渲染器（原作 {@code RenderGhoulBase} + 各子类）：缩放 0.7、阴影 0.6，
 * 贴图由外部函数决定（深渊食尸鬼按类型换皮），可选叠加发光眼层。
 */
public class GhoulRenderer<T extends EntityGhoulBase> extends MobRenderer<T, GhoulModel<T>> {

    @Nullable
    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "textures/model/ghoul/" + name);
    }

    public static final ResourceLocation GHOUL = tex("ghoul.png");
    public static final ResourceLocation DEPTHS_GHOUL = tex("depths_ghoul.png");
    public static final ResourceLocation DEPTHS_GHOUL_PETE = tex("depths_ghoul_pete.png");
    public static final ResourceLocation DEPTHS_GHOUL_WILSON = tex("depths_ghoul_wilson.png");
    public static final ResourceLocation DEPTHS_GHOUL_ORANGE = tex("depths_ghoul_orange.png");
    public static final ResourceLocation DREADED_GHOUL = tex("dreaded_ghoul.png");
    public static final ResourceLocation OMOTHOL_GHOUL = tex("omothol_ghoul.png");
    public static final ResourceLocation SHADOW_GHOUL = tex("shadow_ghoul.png");

    static final ResourceLocation GHOUL_EYES = tex("ghoul_eyes.png");
    static final ResourceLocation DEPTHS_GHOUL_EYES = tex("depths_ghoul_eyes.png");
    static final ResourceLocation DREADED_GHOUL_EYES = tex("dreaded_ghoul_eyes.png");
    static final ResourceLocation SHADOW_GHOUL_EYES = tex("shadow_ghoul_eyes.png");

    private final Function<T, ResourceLocation> texture;

    public GhoulRenderer(EntityRendererProvider.Context context,
                         Function<T, ResourceLocation> texture,
                         @Nullable ResourceLocation eyes) {
        super(context, new GhoulModel<>(context.bakeLayer(GhoulModelLayers.GHOUL)), 0.6F);
        this.texture = texture;
        if (eyes != null) {
            this.addLayer(new GhoulEyesLayer<>(this, eyes));
        }
    }

    public static GhoulRenderer<com.shinoow.abyssalcraft.common.entity.ghoul.EntityGhoul> ghoul(
            EntityRendererProvider.Context context) {
        return new GhoulRenderer<>(context, entity -> GHOUL, GHOUL_EYES);
    }

    public static GhoulRenderer<com.shinoow.abyssalcraft.common.entity.ghoul.EntityDepthsGhoul> depthsGhoul(
            EntityRendererProvider.Context context) {
        return new GhoulRenderer<>(context, entity -> switch (entity.getGhoulType()) {
            case 1 -> DEPTHS_GHOUL_PETE;
            case 2 -> DEPTHS_GHOUL_WILSON;
            case 3 -> DEPTHS_GHOUL_ORANGE;
            default -> DEPTHS_GHOUL;
        }, DEPTHS_GHOUL_EYES);
    }

    public static GhoulRenderer<com.shinoow.abyssalcraft.common.entity.ghoul.EntityDreadedGhoul> dreadedGhoul(
            EntityRendererProvider.Context context) {
        return new GhoulRenderer<>(context, entity -> DREADED_GHOUL, DREADED_GHOUL_EYES);
    }

    public static GhoulRenderer<com.shinoow.abyssalcraft.common.entity.ghoul.EntityOmotholGhoul> omotholGhoul(
            EntityRendererProvider.Context context) {
        return new GhoulRenderer<>(context, entity -> OMOTHOL_GHOUL, null);
    }

    public static ShadowGhoulRenderer shadowGhoul(EntityRendererProvider.Context context) {
        return new ShadowGhoulRenderer(context);
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(0.7F, 0.7F, 0.7F);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture.apply(entity);
    }
}

