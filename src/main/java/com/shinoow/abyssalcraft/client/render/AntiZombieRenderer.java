package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiZombie;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;

/**
 * 反物质僵尸类渲染器（原作 {@code RenderAntiZombie} / {@code RenderAntiAbyssalZombie}）：
 * 同样是原版僵尸模型 + 反物质贴图 + 骨骼盔甲层，贴图从 {@code textures/model/anti/} 取。
 */
public class AntiZombieRenderer<T extends Zombie> extends MobRenderer<T, ZombieModel<T>> {

    private final ResourceLocation texture;

    public AntiZombieRenderer(EntityRendererProvider.Context context, ResourceLocation texture) {
        super(context, new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
        this.texture = texture;
        this.addLayer(new HumanoidArmorLayer<>(
                this,
                new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
                new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)),
                context.getModelManager()));
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTick) {
        float scale = 0.9375F;
        if (entity.isBaby()) {
            scale *= 0.5F;
        }
        poseStack.scale(scale, scale, scale);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }
}
