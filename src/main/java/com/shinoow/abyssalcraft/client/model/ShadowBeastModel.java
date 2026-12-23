package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.common.entity.shadow.EntityShadowBeast;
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
 * ShadowBeastModel：由 1.12 模型 ModelShadowBeast.java 自动转换（128x64 贴图）。
 */
public class ShadowBeastModel<T extends Entity> extends EntityModel<T> {

    private final ModelPart root;
// ---- fields ----
    private final ModelPart btooth1;
    private final ModelPart btooth2;
    private final ModelPart btooth3;
    private final ModelPart btooth4;
    private final ModelPart btooth5;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart larm1;
    private final ModelPart larm2;
    private final ModelPart laspike1;
    private final ModelPart laspike2;
    private final ModelPart leftleg;
    private final ModelPart leftshoulder;
    private final ModelPart lfinger1;
    private final ModelPart lfinger2;
    private final ModelPart lfinger3;
    private final ModelPart lfinger4;
    private final ModelPart lsspike;
    private final ModelPart pelvis;
    private final ModelPart rarm1;
    private final ModelPart rarm2;
    private final ModelPart raspike1;
    private final ModelPart raspike2;
    private final ModelPart rfinger1;
    private final ModelPart rfinger2;
    private final ModelPart rfinger3;
    private final ModelPart rfinger4;
    private final ModelPart rightleg;
    private final ModelPart rightshoulder;
    private final ModelPart rsspike;
    private final ModelPart spine;
    private final ModelPart stooth1;
    private final ModelPart stooth2;
    private final ModelPart stooth3;
    private final ModelPart stooth4;

    public ShadowBeastModel(ModelPart root) {
        this.root = root;
        this.btooth1 = root.getChild("head").getChild("btooth1");
        this.btooth2 = root.getChild("head").getChild("btooth2");
        this.btooth3 = root.getChild("head").getChild("btooth3");
        this.btooth4 = root.getChild("head").getChild("btooth4");
        this.btooth5 = root.getChild("head").getChild("btooth5");
        this.head = root.getChild("head");
        this.jaw = root.getChild("head").getChild("jaw");
        this.larm1 = root.getChild("larm1");
        this.larm2 = root.getChild("larm1").getChild("larm2");
        this.laspike1 = root.getChild("larm1").getChild("laspike1");
        this.laspike2 = root.getChild("larm1").getChild("laspike2");
        this.leftleg = root.getChild("leftleg");
        this.leftshoulder = root.getChild("leftshoulder");
        this.lfinger1 = root.getChild("larm1").getChild("lfinger1");
        this.lfinger2 = root.getChild("larm1").getChild("lfinger2");
        this.lfinger3 = root.getChild("larm1").getChild("lfinger3");
        this.lfinger4 = root.getChild("larm1").getChild("lfinger4");
        this.lsspike = root.getChild("lsspike");
        this.pelvis = root.getChild("pelvis");
        this.rarm1 = root.getChild("rarm1");
        this.rarm2 = root.getChild("rarm1").getChild("rarm2");
        this.raspike1 = root.getChild("rarm1").getChild("raspike1");
        this.raspike2 = root.getChild("rarm1").getChild("raspike2");
        this.rfinger1 = root.getChild("rarm1").getChild("rfinger1");
        this.rfinger2 = root.getChild("rarm1").getChild("rfinger2");
        this.rfinger3 = root.getChild("rarm1").getChild("rfinger3");
        this.rfinger4 = root.getChild("rarm1").getChild("rfinger4");
        this.rightleg = root.getChild("rightleg");
        this.rightshoulder = root.getChild("rightshoulder");
        this.rsspike = root.getChild("rsspike");
        this.spine = root.getChild("spine");
        this.stooth1 = root.getChild("head").getChild("jaw").getChild("stooth1");
        this.stooth2 = root.getChild("head").getChild("jaw").getChild("stooth2");
        this.stooth3 = root.getChild("head").getChild("jaw").getChild("stooth3");
        this.stooth4 = root.getChild("head").getChild("jaw").getChild("stooth4");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-4.5F, -9F, -4.5F, 9F, 9F, 9F),
                PartPose.offset(0F, -13F, -1F));
        PartDefinition btooth1 = head.addOrReplaceChild("btooth1",
                CubeListBuilder.create().texOffs(37, 4).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-4.5F, 0F, -4.5F));
        PartDefinition btooth2 = head.addOrReplaceChild("btooth2",
                CubeListBuilder.create().texOffs(37, 4).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-2.5F, 0F, -4.5F));
        PartDefinition btooth3 = head.addOrReplaceChild("btooth3",
                CubeListBuilder.create().texOffs(37, 4).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-0.5F, 0F, -4.5F));
        PartDefinition btooth4 = head.addOrReplaceChild("btooth4",
                CubeListBuilder.create().texOffs(37, 4).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(1.5F, 0F, -4.5F));
        PartDefinition btooth5 = head.addOrReplaceChild("btooth5",
                CubeListBuilder.create().texOffs(37, 4).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(3.5F, 0F, -4.5F));
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(36, 0).mirror().addBox(-4.5F, 1.9F, -5F, 9F, 1F, 9F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition stooth1 = jaw.addOrReplaceChild("stooth1",
                CubeListBuilder.create().texOffs(37, 4).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(-3.5F, 0.9F, -5F));
        PartDefinition stooth2 = jaw.addOrReplaceChild("stooth2",
                CubeListBuilder.create().texOffs(37, 4).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(-1.5F, 0.9F, -5F));
        PartDefinition stooth3 = jaw.addOrReplaceChild("stooth3",
                CubeListBuilder.create().texOffs(37, 4).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(0.5F, 0.9F, -5F));
        PartDefinition stooth4 = jaw.addOrReplaceChild("stooth4",
                CubeListBuilder.create().texOffs(37, 4).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(2.5F, 0.9F, -5F));
        PartDefinition spine = root.addOrReplaceChild("spine",
                CubeListBuilder.create().texOffs(72, 0).mirror().addBox(-2.5F, 0F, -2.5F, 5F, 20F, 5F),
                PartPose.offset(0F, -12F, -1F));
        PartDefinition leftshoulder = root.addOrReplaceChild("leftshoulder",
                CubeListBuilder.create().texOffs(41, 11).mirror().addBox(-8F, 0F, 0F, 8F, 5F, 7F),
                PartPose.offset(9.5F, -8F, -3F));
        PartDefinition lsspike = root.addOrReplaceChild("lsspike",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, -4F, 0F, 1F, 5F, 1F),
                PartPose.offset(7F, -9F, 0F));
        PartDefinition larm1 = root.addOrReplaceChild("larm1",
                CubeListBuilder.create().texOffs(0, 19).mirror().addBox(0F, -1F, -1.5F, 3F, 11F, 3F),
                PartPose.offset(5F, -6.5F, 0.5F));
        PartDefinition larm2 = larm1.addOrReplaceChild("larm2",
                CubeListBuilder.create().texOffs(0, 19).mirror().addBox(0F, 6F, 5F, 3F, 7F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition laspike1 = larm1.addOrReplaceChild("laspike1",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(6F, -1F, -0.5F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition laspike2 = larm1.addOrReplaceChild("laspike2",
                CubeListBuilder.create().texOffs(34, 0).mirror().addBox(-1F, 10F, 5.5F, 4F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition lfinger1 = larm1.addOrReplaceChild("lfinger1",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(3F, 11F, 6F, 1F, 5F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition lfinger2 = larm1.addOrReplaceChild("lfinger2",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(-1F, 11F, 6F, 1F, 5F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition lfinger3 = larm1.addOrReplaceChild("lfinger3",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(1F, 11F, 4F, 1F, 5F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition lfinger4 = larm1.addOrReplaceChild("lfinger4",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(1F, 11F, 8F, 1F, 5F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rightshoulder = root.addOrReplaceChild("rightshoulder",
                CubeListBuilder.create().texOffs(41, 11).mirror().addBox(0F, 0F, 0F, 8F, 5F, 7F),
                PartPose.offset(-9.5F, -8F, -3F));
        PartDefinition rsspike = root.addOrReplaceChild("rsspike",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, -4F, 0F, 1F, 5F, 1F),
                PartPose.offset(-8F, -9F, 0F));
        PartDefinition rarm1 = root.addOrReplaceChild("rarm1",
                CubeListBuilder.create().texOffs(0, 19).mirror().addBox(-3F, -1F, -1.5F, 3F, 11F, 3F),
                PartPose.offset(-5F, -6.5F, 0.5F));
        PartDefinition rarm2 = rarm1.addOrReplaceChild("rarm2",
                CubeListBuilder.create().texOffs(0, 19).mirror().addBox(-3F, 6F, 5F, 3F, 7F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition raspike1 = rarm1.addOrReplaceChild("raspike1",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-7F, -1F, -0.5F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition raspike2 = rarm1.addOrReplaceChild("raspike2",
                CubeListBuilder.create().texOffs(34, 0).mirror().addBox(-3F, 10F, 5.5F, 4F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rfinger1 = rarm1.addOrReplaceChild("rfinger1",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(0F, 11F, 6F, 1F, 5F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rfinger2 = rarm1.addOrReplaceChild("rfinger2",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(-4F, 11F, 6F, 1F, 5F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rfinger3 = rarm1.addOrReplaceChild("rfinger3",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(-2F, 11F, 4F, 1F, 5F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rfinger4 = rarm1.addOrReplaceChild("rfinger4",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(-2F, 11F, 8F, 1F, 5F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition pelvis = root.addOrReplaceChild("pelvis",
                CubeListBuilder.create().texOffs(37, 24).mirror().addBox(0F, 0F, -1F, 12F, 5F, 5F),
                PartPose.offset(-6F, 7F, 3F));
        PartDefinition leftleg = root.addOrReplaceChild("leftleg",
                CubeListBuilder.create().texOffs(16, 18).mirror().addBox(-2.5F, 0F, -2.5F, 5F, 8F, 5F),
                PartPose.offset(3.5F, 11F, 6F));
        PartDefinition rightleg = root.addOrReplaceChild("rightleg",
                CubeListBuilder.create().texOffs(16, 18).mirror().addBox(-2.5F, 0F, -2.5F, 5F, 8F, 5F),
                PartPose.offset(-3.5F, 11F, 6F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    this.head.yRot = netHeadYaw / (180F / (float)Math.PI);
    this.head.xRot = headPitch / (180F / (float)Math.PI);
    this.rightleg.xRot = Mth.cos(limbSwing * 0.3331F) * 0.07F * limbSwingAmount;
    this.rightleg.yRot = 0.0F;
    this.leftleg.xRot = Mth.cos(limbSwing * 0.3331F + (float)Math.PI) * 0.07F * limbSwingAmount;
    this.leftleg.yRot = 0.0F;
    float f6 = Mth.sin(this.attackTime * (float)Math.PI);
    float f7 = Mth.sin((1.0F - (1.0F - this.attackTime) * (1.0F - this.attackTime)) * (float)Math.PI);
    this.rarm1.zRot = 0.0F;
    this.larm1.zRot = 0.0F;
    this.rarm1.yRot = -(0.1F - f6 * 0.6F);
    this.larm1.yRot = 0.1F - f6 * 0.6F;
    this.rarm1.xRot = -((float)Math.PI / 7.2F);
    this.larm1.xRot = -((float)Math.PI / 7.2F);
    this.rarm1.xRot -= f6 * 1.2F - f7 * 0.4F;
    this.larm1.xRot -= f6 * 1.2F - f7 * 0.4F;
    this.rarm1.zRot += Mth.cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
    this.larm1.zRot -= Mth.cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
    this.rarm1.xRot += Mth.sin(ageInTicks * 0.067F) * 0.05F;
    this.larm1.xRot -= Mth.sin(ageInTicks * 0.067F) * 0.05F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
