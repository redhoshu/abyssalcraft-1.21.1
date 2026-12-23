package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.EntityAbyssalZombie;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * 深渊僵尸渲染器（原作 {@code RenderAbyssalZombie}）。
 * <p>
 * 原作直接复用原版 {@code ModelZombie(0, true)}（僵尸的抬臂姿态）+ 自定义贴图，
 * 再挂骨骼盔甲层与发光眼层。这里照搬：贴图放在 {@code textures/model/}，阴影 0.5。
 * 彩蛋：实体名 {@code shinoow}（作者）时换成旧版贴图与旧版眼睛。
 */
public class AbyssalZombieRenderer extends MobRenderer<EntityAbyssalZombie, ZombieModel<EntityAbyssalZombie>> {

    private static final ResourceLocation TEX = tex("abyssal_zombie.png");
    private static final ResourceLocation TEX_OLD = tex("abyssal_zombie_old.png");
    private static final ResourceLocation EYES = tex("abyssal_zombie_eyes.png");
    private static final ResourceLocation EYES_OLD = tex("abyssal_zombie_old_eyes.png");

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "textures/model/" + name);
    }

    public AbyssalZombieRenderer(EntityRendererProvider.Context context) {
        super(context, new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
        HumanoidArmorLayer<EntityAbyssalZombie, ZombieModel<EntityAbyssalZombie>, HumanoidModel<EntityAbyssalZombie>> armor =
                new HumanoidArmorLayer<>(
                        this,
                        new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
                        new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)),
                        context.getModelManager());
        this.addLayer(armor);
        this.addLayer(new EyesOverlayLayer<>(this, entity -> isShinoow(entity) ? EYES_OLD : EYES));
    }

    private static boolean isShinoow(EntityAbyssalZombie entity) {
        return entity.getName().getString().equalsIgnoreCase("shinoow");
    }

    @Override
    protected void scale(EntityAbyssalZombie entity, PoseStack poseStack, float partialTick) {
        float scale = 0.9375F;
        if (entity.isBaby()) {
            scale *= 0.5F;
        }
        poseStack.scale(scale, scale, scale);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityAbyssalZombie entity) {
        return isShinoow(entity) ? TEX_OLD : TEX;
    }
}
