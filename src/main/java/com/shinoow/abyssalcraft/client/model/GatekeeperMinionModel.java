package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.common.entity.EntityGatekeeperMinion;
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
 * GatekeeperMinionModel：由 1.12 模型 ModelGatekeeperMinion.java 自动转换（128x64 贴图）。
 */
public class GatekeeperMinionModel<T extends Entity> extends EntityModel<T> {

    private final ModelPart root;
// ---- fields ----
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftLegJoint;
    private final ModelPart leftarm1;
    private final ModelPart leftarm2;
    private final ModelPart leftmask;
    private final ModelPart leftshoulder;
    private final ModelPart lltentacle1;
    private final ModelPart lltentacle1_1;
    private final ModelPart lltentacle2;
    private final ModelPart lltentacle2_1;
    private final ModelPart lltentacle3;
    private final ModelPart lltentacle3_1;
    private final ModelPart lltentacle4;
    private final ModelPart lltentacle4_1;
    private final ModelPart lowerbody;
    private final ModelPart peg1;
    private final ModelPart peg1_1;
    private final ModelPart peg2;
    private final ModelPart peg2_1;
    private final ModelPart rightLegJoint;
    private final ModelPart rightarm1;
    private final ModelPart rightarm2;
    private final ModelPart rightmask;
    private final ModelPart rightshoulder;
    private final ModelPart rltentacle1;
    private final ModelPart rltentacle1_1;
    private final ModelPart rltentacle2;
    private final ModelPart rltentacle2_1;
    private final ModelPart rltentacle3;
    private final ModelPart rltentacle3_1;
    private final ModelPart rltentacle4;
    private final ModelPart rltentacle4_1;
    private final ModelPart tentacle1;
    private final ModelPart tentacle2;
    private final ModelPart tentacle3;
    private final ModelPart tentacle4;

    public GatekeeperMinionModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.leftLegJoint = root.getChild("leftLegJoint");
        this.leftarm1 = root.getChild("leftarm1");
        this.leftarm2 = root.getChild("leftarm1").getChild("leftarm2");
        this.leftmask = root.getChild("head").getChild("leftmask");
        this.leftshoulder = root.getChild("body").getChild("leftshoulder");
        this.lltentacle1 = root.getChild("leftLegJoint").getChild("lltentacle1");
        this.lltentacle1_1 = root.getChild("leftLegJoint").getChild("lltentacle1").getChild("lltentacle1_1");
        this.lltentacle2 = root.getChild("leftLegJoint").getChild("lltentacle2");
        this.lltentacle2_1 = root.getChild("leftLegJoint").getChild("lltentacle2").getChild("lltentacle2_1");
        this.lltentacle3 = root.getChild("leftLegJoint").getChild("lltentacle3");
        this.lltentacle3_1 = root.getChild("leftLegJoint").getChild("lltentacle3").getChild("lltentacle3_1");
        this.lltentacle4 = root.getChild("leftLegJoint").getChild("lltentacle4");
        this.lltentacle4_1 = root.getChild("leftLegJoint").getChild("lltentacle4").getChild("lltentacle4_1");
        this.lowerbody = root.getChild("body").getChild("lowerbody");
        this.peg1 = root.getChild("head").getChild("leftmask").getChild("peg1");
        this.peg1_1 = root.getChild("head").getChild("rightmask").getChild("peg1_1");
        this.peg2 = root.getChild("head").getChild("leftmask").getChild("peg2");
        this.peg2_1 = root.getChild("head").getChild("rightmask").getChild("peg2_1");
        this.rightLegJoint = root.getChild("rightLegJoint");
        this.rightarm1 = root.getChild("rightarm1");
        this.rightarm2 = root.getChild("rightarm1").getChild("rightarm2");
        this.rightmask = root.getChild("head").getChild("rightmask");
        this.rightshoulder = root.getChild("body").getChild("rightshoulder");
        this.rltentacle1 = root.getChild("rightLegJoint").getChild("rltentacle1");
        this.rltentacle1_1 = root.getChild("rightLegJoint").getChild("rltentacle1").getChild("rltentacle1_1");
        this.rltentacle2 = root.getChild("rightLegJoint").getChild("rltentacle2");
        this.rltentacle2_1 = root.getChild("rightLegJoint").getChild("rltentacle2").getChild("rltentacle2_1");
        this.rltentacle3 = root.getChild("rightLegJoint").getChild("rltentacle3");
        this.rltentacle3_1 = root.getChild("rightLegJoint").getChild("rltentacle3").getChild("rltentacle3_1");
        this.rltentacle4 = root.getChild("rightLegJoint").getChild("rltentacle4");
        this.rltentacle4_1 = root.getChild("rightLegJoint").getChild("rltentacle4").getChild("rltentacle4_1");
        this.tentacle1 = root.getChild("leftarm1").getChild("leftarm2").getChild("tentacle1");
        this.tentacle2 = root.getChild("leftarm1").getChild("leftarm2").getChild("tentacle2");
        this.tentacle3 = root.getChild("leftarm1").getChild("leftarm2").getChild("tentacle3");
        this.tentacle4 = root.getChild("leftarm1").getChild("leftarm2").getChild("tentacle4");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition leftarm1 = root.addOrReplaceChild("leftarm1",
                CubeListBuilder.create().texOffs(0, 20).mirror().addBox(0F, -2F, -2F, 4F, 8F, 4F),
                PartPose.offset(5F, -8F, 0F));
        PartDefinition leftarm2 = leftarm1.addOrReplaceChild("leftarm2",
                CubeListBuilder.create().texOffs(0, 26).mirror().addBox(0F, 5.5F, -1F, 4F, 4F, 4F),
                PartPose.offsetAndRotation(-0.01F, 0F, 0F, -0.174533F, 0F, 0F));
        PartDefinition tentacle1 = leftarm2.addOrReplaceChild("tentacle1",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(1F, 9F, 2F, 0.18326F, 0F, 0F));
        PartDefinition tentacle2 = leftarm2.addOrReplaceChild("tentacle2",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(3F, 9F, 2F, 0F, 0F, 0.113446F));
        PartDefinition tentacle3 = leftarm2.addOrReplaceChild("tentacle3",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(1F, 9F, 0F, 0F, 0F, 0.113446F));
        PartDefinition tentacle4 = leftarm2.addOrReplaceChild("tentacle4",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offsetAndRotation(3F, 9F, 0F, 0.18326F, 0F, 0F));
        PartDefinition rightarm1 = root.addOrReplaceChild("rightarm1",
                CubeListBuilder.create().texOffs(0, 20).addBox(-4F, -2F, -2F, 4F, 8F, 4F),
                PartPose.offset(-5F, -8F, 0F));
        PartDefinition rightarm2 = rightarm1.addOrReplaceChild("rightarm2",
                CubeListBuilder.create().texOffs(0, 26).addBox(-4F, 5.5F, -1F, 4F, 10F, 4F),
                PartPose.offsetAndRotation(0.01F, 0F, 0F, -0.174533F, 0F, 0F));
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F),
                PartPose.offset(0F, -12F, 0F));
        PartDefinition leftmask = head.addOrReplaceChild("leftmask",
                CubeListBuilder.create().texOffs(32, 0).mirror().addBox(-3.4F, -8F, -6F, 6F, 8F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.523599F, 0F));
        PartDefinition peg1 = leftmask.addOrReplaceChild("peg1",
                CubeListBuilder.create().texOffs(26, 0).mirror().addBox(1.6F, -8F, -7F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition peg2 = leftmask.addOrReplaceChild("peg2",
                CubeListBuilder.create().texOffs(26, 0).mirror().addBox(1.6F, -1F, -7F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rightmask = head.addOrReplaceChild("rightmask",
                CubeListBuilder.create().texOffs(32, 0).addBox(-2.6F, -8F, -6F, 6F, 8F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.523599F, 0F));
        PartDefinition peg1_1 = rightmask.addOrReplaceChild("peg1_1",
                CubeListBuilder.create().texOffs(26, 0).addBox(-2.6F, -8F, -7F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition peg2_1 = rightmask.addOrReplaceChild("peg2_1",
                CubeListBuilder.create().texOffs(26, 0).addBox(-2.6F, -1F, -7F, 1F, 1F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rightLegJoint = root.addOrReplaceChild("rightLegJoint",
                CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-2F, 12F, 0F));
        PartDefinition rltentacle1 = rightLegJoint.addOrReplaceChild("rltentacle1",
                CubeListBuilder.create().texOffs(8, 48).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(-1F, 0F, 1F));
        PartDefinition rltentacle1_1 = rltentacle1.addOrReplaceChild("rltentacle1_1",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition rltentacle2 = rightLegJoint.addOrReplaceChild("rltentacle2",
                CubeListBuilder.create().texOffs(10, 48).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(-1F, 0F, -1F));
        PartDefinition rltentacle2_1 = rltentacle2.addOrReplaceChild("rltentacle2_1",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition rltentacle3 = rightLegJoint.addOrReplaceChild("rltentacle3",
                CubeListBuilder.create().texOffs(10, 48).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(1F, 0F, 1F));
        PartDefinition rltentacle3_1 = rltentacle3.addOrReplaceChild("rltentacle3_1",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition rltentacle4 = rightLegJoint.addOrReplaceChild("rltentacle4",
                CubeListBuilder.create().texOffs(12, 48).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(1F, 0F, -1F));
        PartDefinition rltentacle4_1 = rltentacle4.addOrReplaceChild("rltentacle4_1",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition leftLegJoint = root.addOrReplaceChild("leftLegJoint",
                CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(2F, 12F, 0F));
        PartDefinition lltentacle1 = leftLegJoint.addOrReplaceChild("lltentacle1",
                CubeListBuilder.create().texOffs(14, 48).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(-1F, 0F, 1F));
        PartDefinition lltentacle1_1 = lltentacle1.addOrReplaceChild("lltentacle1_1",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition lltentacle2 = leftLegJoint.addOrReplaceChild("lltentacle2",
                CubeListBuilder.create().texOffs(14, 48).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(-1F, 0F, -1F));
        PartDefinition lltentacle2_1 = lltentacle2.addOrReplaceChild("lltentacle2_1",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition lltentacle3 = leftLegJoint.addOrReplaceChild("lltentacle3",
                CubeListBuilder.create().texOffs(18, 48).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(1F, 0F, 1F));
        PartDefinition lltentacle3_1 = lltentacle3.addOrReplaceChild("lltentacle3_1",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition lltentacle4 = leftLegJoint.addOrReplaceChild("lltentacle4",
                CubeListBuilder.create().texOffs(16, 48).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(1F, 0F, -1F));
        PartDefinition lltentacle4_1 = lltentacle4.addOrReplaceChild("lltentacle4_1",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 16).addBox(0F, 0F, 0F, 8F, 22F, 6F),
                PartPose.offset(-4F, -12F, -3F));
        PartDefinition leftshoulder = body.addOrReplaceChild("leftshoulder",
                CubeListBuilder.create().texOffs(44, 9).mirror().addBox(0F, -2F, -2F, 7F, 4F, 6F),
                PartPose.offsetAndRotation(7.5F, 2F, 2.01F, 0F, 0F, 0.174533F));
        PartDefinition lowerbody = body.addOrReplaceChild("lowerbody",
                CubeListBuilder.create().texOffs(8, 44).addBox(0F, 0F, 0F, 8F, 2F, 4F),
                PartPose.offset(0F, 22F, 1F));
        PartDefinition rightshoulder = body.addOrReplaceChild("rightshoulder",
                CubeListBuilder.create().texOffs(44, 9).addBox(-7F, -2F, -2F, 7F, 4F, 6F),
                PartPose.offsetAndRotation(0.5F, 2F, 2.01F, 0F, 0F, -0.174533F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    this.head.yRot = netHeadYaw / (180F / (float)Math.PI);
    this.head.xRot = headPitch / (180F / (float)Math.PI);
    this.rightarm1.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.leftarm1.xRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.rightarm1.zRot = 0.0F;
    this.leftarm1.zRot = 0.0F;
    tentacle1.x = tentacle1.y = tentacle1.z = 0.0F;
    float f16 = 0.03F * (entity.getId() % 10);
    this.tentacle1.xRot = Mth.cos(ageInTicks * f16) * 10.5F * (float)Math.PI / 180.0F;
    this.tentacle1.yRot = 0.0F;
    this.tentacle1.zRot = Mth.sin(ageInTicks * f16) * 6.5F * (float)Math.PI / 180.0F;
    float f17 = 0.03F * (entity.getId() % 10);
    tentacle2.x = tentacle2.y = tentacle2.z = 0.0F;
    this.tentacle2.xRot = Mth.sin(ageInTicks * f17) * 10.5F * (float)Math.PI / 180.0F;
    this.tentacle2.yRot = 0.0F;
    this.tentacle2.zRot = Mth.cos(ageInTicks * f17) * 6.5F * (float)Math.PI / 180.0F;
    float f18 = 0.03F * (entity.getId() % 10);
    tentacle3.x = tentacle3.y = tentacle3.z = 0.0F;
    this.tentacle3.xRot = Mth.sin(ageInTicks * f18) * 10.5F * (float)Math.PI / 180.0F;
    this.tentacle3.yRot = 0.0F;
    this.tentacle3.zRot = Mth.cos(ageInTicks * f18) * 6.5F * (float)Math.PI / 180.0F;
    float f19 = 0.03F * (entity.getId() % 10);
    tentacle4.x = tentacle4.y = tentacle4.z = 0.0F;
    this.tentacle4.xRot = Mth.cos(ageInTicks * f19) * 10.5F * (float)Math.PI / 180.0F;
    this.tentacle4.yRot = 0.0F;
    this.tentacle4.zRot = Mth.sin(ageInTicks * f19) * 6.5F * (float)Math.PI / 180.0F;
    this.rightLegJoint.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount * 0.5F;
    this.leftLegJoint.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount * 0.5F;
    this.rightLegJoint.yRot = 0.0F;
    this.leftLegJoint.yRot = 0.0F;
    float flap = Mth.sin(ageInTicks * 0.2F) * 0.3F;
    float flap2 = Mth.cos(ageInTicks * 0.2F) * 0.4F;
    this.lltentacle1.yRot = (flap * 10.5F * (float)Math.PI / 180.0F + 0.3f) * limbSwingAmount;
    this.lltentacle1.xRot = flap2 * 6.5F * (float)Math.PI / 180.0F * limbSwingAmount;
    this.lltentacle3.yRot = (flap * 10.5F * (float)Math.PI / 180.0F - 0.3f) * limbSwingAmount;
    this.lltentacle3.xRot = flap2 * 6.5F * (float)Math.PI / 180.0F * limbSwingAmount;
    this.lltentacle4.yRot = (flap * 10.5F * (float)Math.PI / 180.0F + 0.3F) * limbSwingAmount;
    this.lltentacle4.xRot = flap2 * 6.5F * (float)Math.PI / 180.0F * limbSwingAmount;
    this.lltentacle2.yRot = (flap * 10.5F * (float)Math.PI / 180.0F - 0.3F) * limbSwingAmount;
    this.lltentacle2.xRot = flap2 * 6.5F * (float)Math.PI / 180.0F * limbSwingAmount;
    this.rltentacle1.yRot = (flap * 10.5F * (float)Math.PI / 180.0F - 0.3F) * limbSwingAmount;
    this.rltentacle1.xRot = flap2 * 6.5F * (float)Math.PI / 180.0F * limbSwingAmount;
    this.rltentacle3.yRot = (flap * 10.5F * (float)Math.PI / 180.0F + 0.3F) * limbSwingAmount;
    this.rltentacle3.xRot = flap2 * 6.5F * (float)Math.PI / 180.0F * limbSwingAmount;
    this.rltentacle4.yRot = (flap * 10.5F * (float)Math.PI / 180.0F - 0.3F) * limbSwingAmount;
    this.rltentacle4.xRot = flap2 * 6.5F * (float)Math.PI / 180.0F * limbSwingAmount;
    this.rltentacle2.yRot = (flap * 10.5F * (float)Math.PI / 180.0F + 0.3F) * limbSwingAmount;
    this.rltentacle2.xRot = flap2 * 6.5F * (float)Math.PI / 180.0F * limbSwingAmount;
    this.rltentacle1_1.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.rltentacle1_1.zRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.rltentacle1_1.yRot = 0.0F;
    this.rltentacle2_1.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.rltentacle2_1.zRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.rltentacle2_1.yRot = 0.0F;
    this.rltentacle3_1.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.rltentacle3_1.zRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.rltentacle3_1.yRot = 0.0F;
    this.rltentacle4_1.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.rltentacle4_1.zRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.rltentacle4_1.yRot = 0.0F;
    this.lltentacle1_1.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.lltentacle1_1.zRot = -Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.lltentacle1_1.yRot = 0.0F;
    this.lltentacle2_1.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.lltentacle2_1.zRot = -Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.lltentacle2_1.yRot = 0.0F;
    this.lltentacle3_1.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.lltentacle3_1.zRot = -Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.lltentacle3_1.yRot = 0.0F;
    this.lltentacle4_1.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.lltentacle4_1.zRot = -Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.lltentacle4_1.yRot = 0.0F;
    if (entity.isPassenger())
    {
    this.rightarm1.xRot += -((float)Math.PI / 5F);
    this.leftarm1.xRot += -((float)Math.PI / 5F);
    this.rightLegJoint.xRot = -((float)Math.PI * 2F / 5F);
    this.leftLegJoint.xRot = -((float)Math.PI * 2F / 5F);
    this.rightLegJoint.yRot = (float)Math.PI / 10F;
    this.leftLegJoint.yRot = -((float)Math.PI / 10F);
    }
    this.rightarm1.yRot = 0.0F;
    this.leftarm1.yRot = 0.0F;
    float f6;
    float f7;
    if (this.attackTime > -9990.0F)
    {
    f6 = this.attackTime;
    this.body.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightarm1.yRot += this.body.yRot;
    this.leftarm1.yRot += this.body.yRot;
    f6 = 1.0F - this.attackTime;
    f6 *= f6;
    f6 *= f6;
    f6 = 1.0F - f6;
    f7 = Mth.sin(f6 * (float)Math.PI);
    float f8 = Mth.sin(this.attackTime * (float)Math.PI) * -(this.head.xRot - 0.7F) * 0.75F;
    this.rightarm1.xRot = (float)(this.rightarm1.xRot - (f7 * 1.2D + f8));
    this.rightarm1.yRot += this.body.yRot * 2.0F;
    this.rightarm1.zRot = Mth.sin(this.attackTime * (float)Math.PI) * -0.4F;
    this.leftarm1.xRot = (float)(this.leftarm1.xRot - (f7 * 1.2D + f8));
    this.leftarm1.yRot += this.body.yRot * -2.0F;
    this.leftarm1.zRot = Mth.sin(this.attackTime * (float)Math.PI) * 0.4F;
    }
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
