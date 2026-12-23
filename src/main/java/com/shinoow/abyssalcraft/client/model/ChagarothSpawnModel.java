package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.common.entity.dread.EntityLesserDreadbeast;
import net.minecraft.client.model.EntityModel;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * ChagarothSpawnModel：由 1.12 模型 ModelChagarothSpawn.java 自动转换（32x32 贴图）。
 */
public class ChagarothSpawnModel<T extends Entity> extends EntityModel<T> {

    private final ModelPart root;
// ---- fields ----
    private final ModelPart backleg1;
    private final ModelPart backleg2;
    private final ModelPart backleg3;
    private final ModelPart bigspike1;
    private final ModelPart bigspike2;
    private final ModelPart bigspike3;
    private final ModelPart bigspike4;
    private final ModelPart body;
    private final ModelPart frontleg1;
    private final ModelPart frontleg2;
    private final ModelPart frontleg3;
    private final ModelPart leftleg1;
    private final ModelPart leftleg2;
    private final ModelPart leftleg3;
    private final ModelPart rightleg1;
    private final ModelPart rightleg2;
    private final ModelPart rightleg3;
    private final ModelPart smallspike1;
    private final ModelPart smallspike2;
    private final ModelPart smallspike3;
    private final ModelPart smallspike4;

    public ChagarothSpawnModel(ModelPart root) {
        this.root = root;
        this.backleg1 = root.getChild("backleg1");
        this.backleg2 = root.getChild("backleg2");
        this.backleg3 = root.getChild("backleg3");
        this.bigspike1 = root.getChild("bigspike1");
        this.bigspike2 = root.getChild("bigspike2");
        this.bigspike3 = root.getChild("bigspike3");
        this.bigspike4 = root.getChild("bigspike4");
        this.body = root.getChild("body");
        this.frontleg1 = root.getChild("frontleg1");
        this.frontleg2 = root.getChild("frontleg2");
        this.frontleg3 = root.getChild("frontleg3");
        this.leftleg1 = root.getChild("leftleg1");
        this.leftleg2 = root.getChild("leftleg2");
        this.leftleg3 = root.getChild("leftleg3");
        this.rightleg1 = root.getChild("rightleg1");
        this.rightleg2 = root.getChild("rightleg2");
        this.rightleg3 = root.getChild("rightleg3");
        this.smallspike1 = root.getChild("smallspike1");
        this.smallspike2 = root.getChild("smallspike2");
        this.smallspike3 = root.getChild("smallspike3");
        this.smallspike4 = root.getChild("smallspike4");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 7).mirror().addBox(-3F, -3F, -3F, 6F, 6F, 6F),
                PartPose.offset(0F, 21F, 0F));
        PartDefinition smallspike1 = root.addOrReplaceChild("smallspike1",
                CubeListBuilder.create().texOffs(18, 1).mirror().addBox(0F, -4F, 0F, 1F, 5F, 1F),
                PartPose.offset(2F, 18F, -3F));
        PartDefinition smallspike2 = root.addOrReplaceChild("smallspike2",
                CubeListBuilder.create().texOffs(18, 1).mirror().addBox(0F, -4F, 0F, 1F, 5F, 1F),
                PartPose.offset(-3F, 18F, -2F));
        PartDefinition smallspike3 = root.addOrReplaceChild("smallspike3",
                CubeListBuilder.create().texOffs(18, 1).mirror().addBox(0F, -4F, 0F, 1F, 5F, 1F),
                PartPose.offset(-2F, 18F, 3F));
        PartDefinition smallspike4 = root.addOrReplaceChild("smallspike4",
                CubeListBuilder.create().texOffs(18, 1).mirror().addBox(0F, -4F, 0F, 1F, 5F, 1F),
                PartPose.offset(3F, 18F, 2F));
        PartDefinition bigspike1 = root.addOrReplaceChild("bigspike1",
                CubeListBuilder.create().texOffs(12, 0).mirror().addBox(-1F, -5F, -1F, 2F, 5F, 2F),
                PartPose.offset(0F, 21F, 2F));
        PartDefinition bigspike2 = root.addOrReplaceChild("bigspike2",
                CubeListBuilder.create().texOffs(12, 0).mirror().addBox(-1F, -5F, -1F, 2F, 5F, 2F),
                PartPose.offset(0F, 21F, -2F));
        PartDefinition bigspike3 = root.addOrReplaceChild("bigspike3",
                CubeListBuilder.create().texOffs(12, 0).mirror().addBox(-1F, -5F, -1F, 2F, 5F, 2F),
                PartPose.offset(-2F, 21F, 0F));
        PartDefinition bigspike4 = root.addOrReplaceChild("bigspike4",
                CubeListBuilder.create().texOffs(12, 0).mirror().addBox(-1F, -5F, -1F, 2F, 5F, 2F),
                PartPose.offset(2F, 21F, 0F));
        PartDefinition leftleg1 = root.addOrReplaceChild("leftleg1",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 5F, 1F, 1F),
                PartPose.offset(3F, 23F, -2.5F));
        PartDefinition leftleg2 = root.addOrReplaceChild("leftleg2",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 5F, 1F, 1F),
                PartPose.offset(3F, 23F, -0.5F));
        PartDefinition leftleg3 = root.addOrReplaceChild("leftleg3",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 5F, 1F, 1F),
                PartPose.offset(3F, 23F, 1.5F));
        PartDefinition backleg1 = root.addOrReplaceChild("backleg1",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 1F, 5F),
                PartPose.offset(1.5F, 23F, 3F));
        PartDefinition backleg2 = root.addOrReplaceChild("backleg2",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 1F, 5F),
                PartPose.offset(-0.5F, 23F, 3F));
        PartDefinition backleg3 = root.addOrReplaceChild("backleg3",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 1F, 5F),
                PartPose.offset(-2.5F, 23F, 3F));
        PartDefinition frontleg1 = root.addOrReplaceChild("frontleg1",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, -5F, 1F, 1F, 5F),
                PartPose.offset(1.5F, 23F, -3F));
        PartDefinition frontleg2 = root.addOrReplaceChild("frontleg2",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, -5F, 1F, 1F, 5F),
                PartPose.offset(-0.5F, 23F, -3F));
        PartDefinition frontleg3 = root.addOrReplaceChild("frontleg3",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, -5F, 1F, 1F, 5F),
                PartPose.offset(-2.5F, 23F, -3F));
        PartDefinition rightleg1 = root.addOrReplaceChild("rightleg1",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-5F, 0F, 0F, 5F, 1F, 1F),
                PartPose.offset(-3F, 23F, 1.5F));
        PartDefinition rightleg2 = root.addOrReplaceChild("rightleg2",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-5F, 0F, 0F, 5F, 1F, 1F),
                PartPose.offset(-3F, 23F, -0.5F));
        PartDefinition rightleg3 = root.addOrReplaceChild("rightleg3",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-5F, 0F, 0F, 5F, 1F, 1F),
                PartPose.offset(-3F, 23F, -2.5F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    this.frontleg1.yRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.frontleg2.yRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.frontleg3.yRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.leftleg1.yRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.leftleg2.yRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.leftleg3.yRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.backleg1.yRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.backleg2.yRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.backleg3.yRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.rightleg1.yRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.rightleg2.yRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.rightleg3.yRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
