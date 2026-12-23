package com.shinoow.abyssalcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.client.model.ChagarothFistModel;
import com.shinoow.abyssalcraft.client.model.ChagarothModel;
import com.shinoow.abyssalcraft.client.model.JzaharModel;
import com.shinoow.abyssalcraft.client.model.SacthothModel;
import com.shinoow.abyssalcraft.client.model.ChagarothSpawnModel;
import com.shinoow.abyssalcraft.client.model.DreadSpawnModel;
import com.shinoow.abyssalcraft.client.model.DreadlingModel;
import com.shinoow.abyssalcraft.client.model.GatekeeperMinionModel;
import com.shinoow.abyssalcraft.client.model.LesserShoggothModel;
import com.shinoow.abyssalcraft.client.model.RemnantModel;
import com.shinoow.abyssalcraft.client.model.ShadowBeastModel;
import com.shinoow.abyssalcraft.client.model.ShadowCreatureModel;
import com.shinoow.abyssalcraft.client.model.ShadowMonsterModel;
import com.shinoow.abyssalcraft.client.model.ShubOffspringModel;
import com.shinoow.abyssalcraft.client.model.SkeletonGoliathModel;
import com.shinoow.abyssalcraft.common.entity.EntityCoraliumSquid;
import com.shinoow.abyssalcraft.common.entity.EntityDragonMinion;
import com.shinoow.abyssalcraft.common.entity.EntityGatekeeperMinion;
import com.shinoow.abyssalcraft.common.entity.boss.EntityChagaroth;
import com.shinoow.abyssalcraft.common.entity.boss.EntityChagarothFist;
import com.shinoow.abyssalcraft.common.entity.boss.EntityChagarothSpawn;
import com.shinoow.abyssalcraft.common.entity.boss.EntityDragonBoss;
import com.shinoow.abyssalcraft.common.entity.boss.EntityJzahar;
import com.shinoow.abyssalcraft.common.entity.boss.EntitySacthoth;
import com.shinoow.abyssalcraft.common.entity.remnant.EntityRemnant;
import com.shinoow.abyssalcraft.common.entity.shoggoth.EntityGreaterShoggoth;
import com.shinoow.abyssalcraft.common.entity.shoggoth.EntityLesserShoggoth;
import com.shinoow.abyssalcraft.common.entity.shoggoth.EntityShoggoth;
import com.shinoow.abyssalcraft.common.entity.EntityShubOffspring;
import com.shinoow.abyssalcraft.common.entity.EntitySkeletonGoliath;
import com.shinoow.abyssalcraft.common.entity.dread.EntityDreadSpawn;
import com.shinoow.abyssalcraft.common.entity.dread.EntityDreadguard;
import com.shinoow.abyssalcraft.common.entity.dread.EntityDreadling;
import com.shinoow.abyssalcraft.common.entity.dread.EntityGreaterDreadSpawn;
import com.shinoow.abyssalcraft.common.entity.dread.EntityLesserDreadbeast;
import com.shinoow.abyssalcraft.common.entity.shadow.EntityShadowBeast;
import com.shinoow.abyssalcraft.common.entity.shadow.EntityShadowCreature;
import com.shinoow.abyssalcraft.common.entity.shadow.EntityShadowMonster;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/**
 * M6 第二批生物渲染器：阴影三家、莎布子嗣、骸骨巨人、恐惧家族。
 * <p>
 * 统一用 {@link SingleModelRenderer}：一个自研模型 + 一张贴图，可选叠一层发光眼睛层。
 * 恐惧孽生 / 大恐惧孽生 / 小恐惧兽共用 {@link DreadSpawnModel}，靠缩放区分体型（原作同样共用）。
 */
public final class ExtraMobRenderers {

    public static final ModelLayerLocation SHADOW_CREATURE = layer("shadow_creature");
    public static final ModelLayerLocation SHADOW_MONSTER = layer("shadow_monster");
    public static final ModelLayerLocation SHADOW_BEAST = layer("shadow_beast");
    public static final ModelLayerLocation SHUB_OFFSPRING = layer("shub_offspring");
    public static final ModelLayerLocation SKELETON_GOLIATH = layer("skeleton_goliath");
    public static final ModelLayerLocation DREADLING = layer("dreadling");
    public static final ModelLayerLocation DREAD_SPAWN = layer("dread_spawn");
    public static final ModelLayerLocation GREATER_DREAD_SPAWN = layer("greater_dread_spawn");
    public static final ModelLayerLocation LESSER_DREADBEAST = layer("lesser_dreadbeast");
    public static final ModelLayerLocation CHAGAROTH_SPAWN = layer("chagaroth_spawn");

    public static final ModelLayerLocation SHOGGOTH = layer("shoggoth");
    public static final ModelLayerLocation CORALIUM_SQUID = layer("coralium_squid");
    public static final ModelLayerLocation CHAGAROTH = layer("chagaroth");
    public static final ModelLayerLocation CHAGAROTH_FIST = layer("chagaroth_fist");
    public static final ModelLayerLocation JZAHAR = layer("jzahar");
    public static final ModelLayerLocation SACTHOTH = layer("sacthoth");
    public static final ModelLayerLocation DRAGON_BOSS = layer("dragon_boss");
    public static final ModelLayerLocation DRAGON_MINION = layer("dragon_minion");
    public static final ModelLayerLocation REMNANT = layer("remnant");
    public static final ModelLayerLocation LESSER_SHOGGOTH = layer("lesser_shoggoth");
    public static final ModelLayerLocation GATEKEEPER_MINION = layer("gatekeeper_minion");

    private ExtraMobRenderers() {}

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, name), "main");
    }

    public static ResourceLocation tex(String path) {
        return ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "textures/model/" + path);
    }

    // ---- 阴影家族 ----

    public static MobRenderer<EntityShadowCreature, ShadowCreatureModel<EntityShadowCreature>> shadowCreature(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new ShadowCreatureModel<>(ctx.bakeLayer(SHADOW_CREATURE)),
                0.4F, tex("shadowcreature.png"), tex("shadowcreature_eyes.png"), 1.0F);
    }

    public static MobRenderer<EntityShadowMonster, ShadowMonsterModel<EntityShadowMonster>> shadowMonster(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new ShadowMonsterModel<>(ctx.bakeLayer(SHADOW_MONSTER)),
                0.6F, tex("shadowmonster.png"), tex("shadowmonster_eyes.png"), 1.0F);
    }

    public static MobRenderer<EntityShadowBeast, ShadowBeastModel<EntityShadowBeast>> shadowBeast(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new ShadowBeastModel<>(ctx.bakeLayer(SHADOW_BEAST)),
                0.8F, tex("elite/shadowbeast.png"), tex("elite/shadowbeast_eyes.png"), 1.0F);
    }

    public static MobRenderer<EntityShubOffspring, ShubOffspringModel<EntityShubOffspring>> shubOffspring(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new ShubOffspringModel<>(ctx.bakeLayer(SHUB_OFFSPRING)),
                0.7F, tex("shub_offspring.png"), tex("shub_offspring_eyes.png"), 1.0F);
    }

    public static MobRenderer<EntitySkeletonGoliath, SkeletonGoliathModel<EntitySkeletonGoliath>> skeletonGoliath(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new SkeletonGoliathModel<>(ctx.bakeLayer(SKELETON_GOLIATH)),
                0.9F, tex("elite/skeletongoliath.png"), null, 1.0F);
    }

    // ---- 恐惧家族 ----

    public static MobRenderer<EntityDreadling, DreadlingModel<EntityDreadling>> dreadling(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new DreadlingModel<>(ctx.bakeLayer(DREADLING)),
                0.5F, tex("dreadling.png"), null, 1.0F);
    }

    public static MobRenderer<EntityDreadSpawn, DreadSpawnModel<EntityDreadSpawn>> dreadSpawn(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new DreadSpawnModel<>(ctx.bakeLayer(DREAD_SPAWN)),
                0.5F, tex("dread_spawn.png"), null, 1.0F);
    }

    public static MobRenderer<EntityGreaterDreadSpawn, DreadSpawnModel<EntityGreaterDreadSpawn>> greaterDreadSpawn(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new DreadSpawnModel<>(ctx.bakeLayer(DREAD_SPAWN)),
                0.7F, tex("greater_dread_spawn.png"), null, 2.0F);
    }

    public static MobRenderer<EntityLesserDreadbeast, ChagarothSpawnModel<EntityLesserDreadbeast>> lesserDreadbeast(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new ChagarothSpawnModel<>(ctx.bakeLayer(CHAGAROTH_SPAWN)),
                1.0F, tex("elite/lesser_dreadbeast.png"), null, 3.0F);
    }

    public static MobRenderer<EntityDreadguard, HumanoidModel<EntityDreadguard>> dreadguard(
            EntityRendererProvider.Context ctx) {
        HumanoidModel<EntityDreadguard> model = new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE));
        SingleModelRenderer<EntityDreadguard, HumanoidModel<EntityDreadguard>> renderer =
                new SingleModelRenderer<>(ctx, model, 0.5F, tex("elite/dreadguard.png"), null, 1.5F);
        renderer.addLayer(new GlowLayer<>(renderer, tex("elite/dreadguard_overlay.png")));
        return renderer;
    }


    // ---- 修格斯家族 ----

    public static MobRenderer<EntityShoggoth, LesserShoggothModel<EntityShoggoth>> shoggoth(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new LesserShoggothModel<>(ctx.bakeLayer(SHOGGOTH)),
                0.7F, tex("shoggoth/lessershoggoth.png"), tex("shoggoth/lessershoggoth_eyes.png"), 1.4F,
                com.shinoow.abyssalcraft.config.ACConfig::shoggothGlowingEyes);
    }

    public static MobRenderer<EntityLesserShoggoth, LesserShoggothModel<EntityLesserShoggoth>> lesserShoggoth(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new LesserShoggothModel<>(ctx.bakeLayer(SHOGGOTH)),
                0.5F, tex("shoggoth/lessershoggoth.png"), tex("shoggoth/lessershoggoth_eyes.png"), 1.0F,
                com.shinoow.abyssalcraft.config.ACConfig::shoggothGlowingEyes);
    }

    public static MobRenderer<EntityGreaterShoggoth, LesserShoggothModel<EntityGreaterShoggoth>> greaterShoggoth(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new LesserShoggothModel<>(ctx.bakeLayer(SHOGGOTH)),
                1.0F, tex("shoggoth/lessershoggoth.png"), tex("shoggoth/lessershoggoth_eyes.png"), 2.0F,
                com.shinoow.abyssalcraft.config.ACConfig::shoggothGlowingEyes);
    }

    // ---- 其他单体生物 ----

    public static MobRenderer<EntityCoraliumSquid, net.minecraft.client.model.SquidModel<EntityCoraliumSquid>> coraliumSquid(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx,
                new net.minecraft.client.model.SquidModel<>(ctx.bakeLayer(ModelLayers.SQUID)),
                0.4F, tex("coraliumsquid.png"), tex("coraliumsquid_eyes.png"), 1.0F);
    }

    public static MobRenderer<EntityGatekeeperMinion, GatekeeperMinionModel<EntityGatekeeperMinion>> gatekeeperMinion(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new GatekeeperMinionModel<>(ctx.bakeLayer(GATEKEEPER_MINION)),
                0.8F, tex("elite/gatekeeperminion.png"), tex("elite/gatekeeperminion_eyes.png"), 1.0F);
    }

    public static MobRenderer<EntityRemnant, RemnantModel<EntityRemnant>> remnant(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new RemnantModel<>(ctx.bakeLayer(REMNANT)),
                0.5F, tex("remnant/remnant.png"), null, 1.0F);
    }

    // ---- 四位 Boss ----

    public static MobRenderer<EntityChagaroth, ChagarothModel<EntityChagaroth>> chagaroth(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new ChagarothModel<>(ctx.bakeLayer(CHAGAROTH)),
                2.0F, tex("boss/chagaroth.png"), null, 1.0F);
    }

    public static MobRenderer<EntityChagarothFist, ChagarothFistModel<EntityChagarothFist>> chagarothFist(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new ChagarothFistModel<>(ctx.bakeLayer(CHAGAROTH_FIST)),
                0.8F, tex("chagarothfist.png"), null, 1.0F);
    }

    public static MobRenderer<EntityChagarothSpawn, ChagarothSpawnModel<EntityChagarothSpawn>> chagarothSpawn(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new ChagarothSpawnModel<>(ctx.bakeLayer(CHAGAROTH_SPAWN)),
                0.5F, tex("spawn_of_chagaroth.png"), null, 1.0F);
    }

    public static MobRenderer<EntityJzahar, JzaharModel<EntityJzahar>> jzahar(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new JzaharModel<>(ctx.bakeLayer(JZAHAR)),
                1.5F, tex("boss/jzahar.png"), tex("boss/jzahar_eyes.png"), 1.0F);
    }

    public static MobRenderer<EntitySacthoth, SacthothModel<EntitySacthoth>> sacthoth(
            EntityRendererProvider.Context ctx) {
        return new SingleModelRenderer<>(ctx, new SacthothModel<>(ctx.bakeLayer(SACTHOTH)),
                1.2F, tex("boss/sacthoth.png"), tex("boss/sacthoth_eyes.png"), 1.0F);
    }

    /** 逻辑实体（黑洞、传送门等）专用：不绘制任何东西，只有碰撞与逻辑。 */
    public static class InvisibleRenderer<T extends net.minecraft.world.entity.Entity>
            extends net.minecraft.client.renderer.entity.EntityRenderer<T> {
        public InvisibleRenderer(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public net.minecraft.resources.ResourceLocation getTextureLocation(T entity) {
            return net.minecraft.resources.ResourceLocation.withDefaultNamespace("textures/misc/white.png");
        }
    }

    /**
     * 通用单体模型渲染器：一个模型 + 一张贴图 + 可选自发光眼睛层，额外缩放用于共用模型的不同体型。
     */
    public static class SingleModelRenderer<T extends Mob, M extends EntityModel<T>> extends MobRenderer<T, M> {

        private final ResourceLocation texture;
        private final float modelScale;

        public SingleModelRenderer(EntityRendererProvider.Context ctx, M model, float shadow,
                                   ResourceLocation texture, ResourceLocation eyes, float modelScale) {
            this(ctx, model, shadow, texture, eyes, modelScale, null);
        }

        public SingleModelRenderer(EntityRendererProvider.Context ctx, M model, float shadow,
                                   ResourceLocation texture, ResourceLocation eyes, float modelScale,
                                   java.util.function.BooleanSupplier eyesEnabled) {
            super(ctx, model, shadow);
            this.texture = texture;
            this.modelScale = modelScale;
            if (eyes != null) {
                this.addLayer(new GlowLayer<>(this, eyes, eyesEnabled));
            }
        }

        @Override
        protected void scale(T entity, PoseStack poseStack, float partialTick) {
            poseStack.scale(this.modelScale, this.modelScale, this.modelScale);
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return this.texture;
        }
    }

    /** 发光眼睛层：整层贴图用 RenderType.eyes 全亮画一遍。可选开关对应原作的配置项（如修格斯的 {@code shoggothGlowingEyes}）。 */
    public static class GlowLayer<T extends Mob, M extends EntityModel<T>> extends RenderLayer<T, M> {

        private static final int FULL_BRIGHT = EyesRenderTypes.FULL_BRIGHT;
        private final RenderType renderType;
        private final java.util.function.BooleanSupplier enabled;

        public GlowLayer(RenderLayerParent<T, M> parent, ResourceLocation texture) {
            this(parent, texture, null);
        }

        public GlowLayer(RenderLayerParent<T, M> parent, ResourceLocation texture,
                         java.util.function.BooleanSupplier enabled) {
            super(parent);
            this.renderType = EyesRenderTypes.eyes(texture);
            this.enabled = enabled;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                           float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                           float netHeadYaw, float headPitch) {
            if (this.enabled != null && !this.enabled.getAsBoolean()) {
                return;
            }
            VertexConsumer consumer = buffer.getBuffer(this.renderType);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        }
    }
}



