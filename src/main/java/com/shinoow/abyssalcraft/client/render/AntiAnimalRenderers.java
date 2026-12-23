package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiBat;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiChicken;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiCow;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiCreeper;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiPig;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiPlayer;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiSpider;
import com.shinoow.abyssalcraft.client.model.AntiBatModel;
import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.PigModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * 反物质动物的渲染器集合。全部复用原版模型（1.21 的 CowModel/PigModel/ChickenModel/
 * CreeperModel/SpiderModel 都是 {@code <T extends Entity>} 泛型，可直接喂给自定义实体），
 * 只把贴图换成 {@code textures/model/anti/*.png}。
 */
public final class AntiAnimalRenderers {

    private AntiAnimalRenderers() {}

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "textures/model/anti/" + name);
    }

    public static MobRenderer<EntityAntiCow, CowModel<EntityAntiCow>> cow(EntityRendererProvider.Context ctx) {
        return new BabyScaledMobRenderer<>(ctx, new CowModel<>(ctx.bakeLayer(ModelLayers.COW)), 0.5F, tex("cow.png"));
    }

    public static MobRenderer<EntityAntiPig, PigModel<EntityAntiPig>> pig(EntityRendererProvider.Context ctx) {
        return new BabyScaledMobRenderer<>(ctx, new PigModel<>(ctx.bakeLayer(ModelLayers.PIG)), 0.5F, tex("pig.png"));
    }

    public static MobRenderer<EntityAntiChicken, ChickenModel<EntityAntiChicken>> chicken(
            EntityRendererProvider.Context ctx) {
        return new BabyScaledMobRenderer<>(ctx, new ChickenModel<>(ctx.bakeLayer(ModelLayers.CHICKEN)), 0.3F,
                tex("chicken.png"));
    }

    public static MobRenderer<EntityAntiBat, AntiBatModel> bat(EntityRendererProvider.Context ctx) {
        return new BatRenderer(ctx);
    }

    public static MobRenderer<EntityAntiSpider, SpiderModel<EntityAntiSpider>> spider(
            EntityRendererProvider.Context ctx) {
        return new AntiSpiderRenderer(ctx);
    }

    public static MobRenderer<EntityAntiCreeper, CreeperModel<EntityAntiCreeper>> creeper(
            EntityRendererProvider.Context ctx) {
        return new AntiCreeperRenderer(ctx);
    }

    public static MobRenderer<EntityAntiPlayer, PlayerModel<EntityAntiPlayer>> player(
            EntityRendererProvider.Context ctx) {
        return new AntiPlayerRenderer(ctx);
    }

    /** 通用「原版模型 + 反物质贴图」渲染器，婴儿自动缩到 0.5。 */
    private static class BabyScaledMobRenderer<T extends net.minecraft.world.entity.Mob,
            M extends net.minecraft.client.model.EntityModel<T>> extends MobRenderer<T, M> {

        private final ResourceLocation texture;

        BabyScaledMobRenderer(EntityRendererProvider.Context ctx, M model, float shadow, ResourceLocation texture) {
            super(ctx, model, shadow);
            this.texture = texture;
        }

        @Override
        protected void scale(T entity, PoseStack poseStack, float partialTick) {
            if (entity.isBaby()) {
                poseStack.scale(0.5F, 0.5F, 0.5F);
            }
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return texture;
        }
    }

    /** 反蜘蛛：蜘蛛模型 + 反物质贴图，眼层用 {@code anti/spider_eyes.png} 自发光。 */
    private static class AntiSpiderRenderer extends MobRenderer<EntityAntiSpider, SpiderModel<EntityAntiSpider>> {

        AntiSpiderRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new SpiderModel<>(ctx.bakeLayer(ModelLayers.SPIDER)), 1.0F);
            this.addLayer(new SpiderEyesOverlay(this));
        }

        @Override
        public ResourceLocation getTextureLocation(EntityAntiSpider entity) {
            return tex("spider.png");
        }
    }

    /** 反苦力怕：膨胀时按进度缩放（0.7 → 1.0），与原版苦力怕的表现一致。 */
    private static class AntiCreeperRenderer extends MobRenderer<EntityAntiCreeper, CreeperModel<EntityAntiCreeper>> {

        AntiCreeperRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new CreeperModel<>(ctx.bakeLayer(ModelLayers.CREEPER)), 0.5F);
        }

        @Override
        protected void scale(EntityAntiCreeper entity, PoseStack poseStack, float partialTick) {
            // 与原版苦力怕渲染一致的引信脉动
            float swelling = entity.getSwelling(partialTick);
            float pulse = 1.0F + net.minecraft.util.Mth.sin(swelling * 100.0F * (float) Math.PI) * swelling * 0.01F;
            poseStack.scale(pulse, pulse, pulse);
        }

        @Override
        public ResourceLocation getTextureLocation(EntityAntiCreeper entity) {
            return tex("creeper.png");
        }
    }

    /** 反蝙蝠：原版蝙蝠模型（泛型绑定到 Bat），贴图换成反物质版。 */
    private static class BatRenderer extends MobRenderer<EntityAntiBat, AntiBatModel> {

        BatRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new AntiBatModel(ctx.bakeLayer(AntiBatModel.LAYER)), 0.25F);
        }

        @Override
        protected void scale(EntityAntiBat entity, PoseStack poseStack, float partialTick) {
            poseStack.scale(0.35F, 0.35F, 0.35F);
        }

        @Override
        public ResourceLocation getTextureLocation(EntityAntiBat entity) {
            return tex("bat.png");
        }
    }

    /** 反玩家：原版玩家模型（宽版）+ 盔甲层，贴图 {@code anti/steve.png}。 */
    private static class AntiPlayerRenderer
            extends MobRenderer<EntityAntiPlayer, PlayerModel<EntityAntiPlayer>> {

        AntiPlayerRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
            this.addLayer(new HumanoidArmorLayer<>(
                    this,
                    new net.minecraft.client.model.HumanoidModel<EntityAntiPlayer>(ctx.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                    new net.minecraft.client.model.HumanoidModel<EntityAntiPlayer>(ctx.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                    ctx.getModelManager()));
        }

        @Override
        public ResourceLocation getTextureLocation(EntityAntiPlayer entity) {
            return tex("steve.png");
        }
    }
}
