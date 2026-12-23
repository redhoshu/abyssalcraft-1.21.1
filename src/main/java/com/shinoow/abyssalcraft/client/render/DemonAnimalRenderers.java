package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.client.model.BeastSheepFurModel;
import com.shinoow.abyssalcraft.client.model.BeastSheepModel;
import com.shinoow.abyssalcraft.common.entity.demon.EntityDemonChicken;
import com.shinoow.abyssalcraft.common.entity.demon.EntityDemonCow;
import com.shinoow.abyssalcraft.common.entity.demon.EntityDemonPig;
import com.shinoow.abyssalcraft.common.entity.demon.EntityDemonSheep;
import com.shinoow.abyssalcraft.common.entity.demon.EntityEvilChicken;
import com.shinoow.abyssalcraft.common.entity.demon.EntityEvilCow;
import com.shinoow.abyssalcraft.common.entity.demon.EntityEvilPig;
import com.shinoow.abyssalcraft.common.entity.demon.EntityEvilSheep;
import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PigModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/**
 * 恶魔动物 / 邪恶动物渲染器。
 * <p>
 * 恶魔动物用 {@code textures/model/demon_*.png}，邪恶动物用原版动物贴图（原作 RenderEvil* 就是这么写的）。
 * 动物模型在 1.21 都是 {@code <T extends Entity>} 泛型，可以直接复用。
 */
public final class DemonAnimalRenderers {

    public static final ModelLayerLocation DEMON_SHEEP = layer("demon_sheep");
    public static final ModelLayerLocation DEMON_SHEEP_FUR = layer("demon_sheep_fur");

    private static final ResourceLocation EVIL_COW_TEX = ResourceLocation.withDefaultNamespace("textures/entity/cow/cow.png");
    private static final ResourceLocation EVIL_PIG_TEX = ResourceLocation.withDefaultNamespace("textures/entity/pig/pig.png");
    private static final ResourceLocation EVIL_CHICKEN_TEX =
            ResourceLocation.withDefaultNamespace("textures/entity/chicken.png");
    private static final ResourceLocation EVIL_SHEEP_TEX =
            ResourceLocation.withDefaultNamespace("textures/entity/sheep/sheep.png");
    private static final ResourceLocation EVIL_SHEEP_FUR_TEX =
            ResourceLocation.withDefaultNamespace("textures/entity/sheep/sheep_fur.png");

    private DemonAnimalRenderers() {}

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(
                ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, name), "main");
    }

    private static ResourceLocation demon(String name) {
        return ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "textures/model/" + name);
    }

    public static MobRenderer<EntityDemonCow, CowModel<EntityDemonCow>> demonCow(EntityRendererProvider.Context ctx) {
        return new SimpleAnimalRenderer<>(ctx, new CowModel<>(ctx.bakeLayer(ModelLayers.COW)), 0.5F,
                demon("demon_cow.png"));
    }

    public static MobRenderer<EntityDemonPig, PigModel<EntityDemonPig>> demonPig(EntityRendererProvider.Context ctx) {
        return new SimpleAnimalRenderer<>(ctx, new PigModel<>(ctx.bakeLayer(ModelLayers.PIG)), 0.5F,
                demon("demon_pig.png"));
    }

    public static MobRenderer<EntityDemonChicken, ChickenModel<EntityDemonChicken>> demonChicken(
            EntityRendererProvider.Context ctx) {
        return new SimpleAnimalRenderer<>(ctx, new ChickenModel<>(ctx.bakeLayer(ModelLayers.CHICKEN)), 0.3F,
                demon("demon_chicken.png"));
    }

    public static MobRenderer<EntityEvilCow, CowModel<EntityEvilCow>> evilCow(EntityRendererProvider.Context ctx) {
        return new SimpleAnimalRenderer<>(ctx, new CowModel<>(ctx.bakeLayer(ModelLayers.COW)), 0.5F, EVIL_COW_TEX);
    }

    public static MobRenderer<EntityEvilPig, PigModel<EntityEvilPig>> evilPig(EntityRendererProvider.Context ctx) {
        return new SimpleAnimalRenderer<>(ctx, new PigModel<>(ctx.bakeLayer(ModelLayers.PIG)), 0.5F, EVIL_PIG_TEX);
    }

    public static MobRenderer<EntityEvilChicken, ChickenModel<EntityEvilChicken>> evilChicken(
            EntityRendererProvider.Context ctx) {
        return new SimpleAnimalRenderer<>(ctx, new ChickenModel<>(ctx.bakeLayer(ModelLayers.CHICKEN)), 0.3F,
                EVIL_CHICKEN_TEX);
    }

    public static MobRenderer<EntityDemonSheep, BeastSheepModel<EntityDemonSheep>> demonSheep(
            EntityRendererProvider.Context ctx) {
        return new SheepRenderer<>(ctx, demon("demon_sheep.png"), demon("demon_sheep_fur.png"));
    }

    public static MobRenderer<EntityEvilSheep, BeastSheepModel<EntityEvilSheep>> evilSheep(
            EntityRendererProvider.Context ctx) {
        return new SheepRenderer<>(ctx, EVIL_SHEEP_TEX, EVIL_SHEEP_FUR_TEX);
    }

    /** 通用动物渲染器：原版模型 + 固定贴图。 */
    private static class SimpleAnimalRenderer<T extends Mob, M extends EntityModel<T>> extends MobRenderer<T, M> {

        private final ResourceLocation texture;

        SimpleAnimalRenderer(EntityRendererProvider.Context ctx, M model, float shadow, ResourceLocation texture) {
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

    /** 羊型渲染器：本体 + 羊毛外 layers（原版羊也是这么分两层的）。 */
    private static class SheepRenderer<T extends Mob> extends MobRenderer<T, BeastSheepModel<T>> {

        private final ResourceLocation texture;

        SheepRenderer(EntityRendererProvider.Context ctx, ResourceLocation texture, ResourceLocation furTexture) {
            super(ctx, new BeastSheepModel<>(ctx.bakeLayer(DEMON_SHEEP)), 0.7F);
            this.texture = texture;
            this.addLayer(new FurLayer<>(this, new BeastSheepFurModel<>(ctx.bakeLayer(DEMON_SHEEP_FUR)), furTexture));
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return texture;
        }
    }

    /** 羊毛层：单独一套几何，按相同的动画参数摆姿势。 */
    private static class FurLayer<T extends Mob> extends RenderLayer<T, BeastSheepModel<T>> {

        private final BeastSheepFurModel<T> furModel;
        private final RenderType renderType;

        FurLayer(RenderLayerParent<T, BeastSheepModel<T>> parent, BeastSheepFurModel<T> furModel,
                 ResourceLocation texture) {
            super(parent);
            this.furModel = furModel;
            this.renderType = RenderType.entityCutoutNoCull(texture);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                           float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                           float netHeadYaw, float headPitch) {
            this.furModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            VertexConsumer consumer = buffer.getBuffer(this.renderType);
            this.furModel.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        }
    }
}
