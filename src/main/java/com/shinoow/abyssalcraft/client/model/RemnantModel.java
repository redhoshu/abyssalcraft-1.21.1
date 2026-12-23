package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.common.entity.remnant.EntityRemnant;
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
 * RemnantModel：由 1.12 模型 ModelRemnant.java 自动转换（128x64 贴图）。
 */
public class RemnantModel<T extends Entity> extends EntityModel<T> {

    private final ModelPart root;
// ---- fields ----
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftLegB1;
    private final ModelPart leftLegB2;
    private final ModelPart leftLegB3;
    private final ModelPart leftLegB4;
    private final ModelPart leftLegJoint;
    private final ModelPart leftLegT1;
    private final ModelPart leftLegT2;
    private final ModelPart leftLegT3;
    private final ModelPart leftLegT4;
    private final ModelPart leftarm;
    private final ModelPart mask1;
    private final ModelPart mask2;
    private final ModelPart rightLegB1;
    private final ModelPart rightLegB2;
    private final ModelPart rightLegB3;
    private final ModelPart rightLegB4;
    private final ModelPart rightLegJoint;
    private final ModelPart rightLegT1;
    private final ModelPart rightLegT2;
    private final ModelPart rightLegT3;
    private final ModelPart rightLegT4;
    private final ModelPart rightarm;
    private final ModelPart tentacle1;
    private final ModelPart tentacle2;
    private final ModelPart tentacle3;
    private final ModelPart tentacle4;

    public RemnantModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.leftLegB1 = root.getChild("leftLegJoint").getChild("leftLegT1").getChild("leftLegB1");
        this.leftLegB2 = root.getChild("leftLegJoint").getChild("leftLegT2").getChild("leftLegB2");
        this.leftLegB3 = root.getChild("leftLegJoint").getChild("leftLegT3").getChild("leftLegB3");
        this.leftLegB4 = root.getChild("leftLegJoint").getChild("leftLegT4").getChild("leftLegB4");
        this.leftLegJoint = root.getChild("leftLegJoint");
        this.leftLegT1 = root.getChild("leftLegJoint").getChild("leftLegT1");
        this.leftLegT2 = root.getChild("leftLegJoint").getChild("leftLegT2");
        this.leftLegT3 = root.getChild("leftLegJoint").getChild("leftLegT3");
        this.leftLegT4 = root.getChild("leftLegJoint").getChild("leftLegT4");
        this.leftarm = root.getChild("leftarm");
        this.mask1 = root.getChild("head").getChild("mask1");
        this.mask2 = root.getChild("head").getChild("mask2");
        this.rightLegB1 = root.getChild("rightLegJoint").getChild("rightLegT1").getChild("rightLegB1");
        this.rightLegB2 = root.getChild("rightLegJoint").getChild("rightLegT2").getChild("rightLegB2");
        this.rightLegB3 = root.getChild("rightLegJoint").getChild("rightLegT3").getChild("rightLegB3");
        this.rightLegB4 = root.getChild("rightLegJoint").getChild("rightLegT4").getChild("rightLegB4");
        this.rightLegJoint = root.getChild("rightLegJoint");
        this.rightLegT1 = root.getChild("rightLegJoint").getChild("rightLegT1");
        this.rightLegT2 = root.getChild("rightLegJoint").getChild("rightLegT2");
        this.rightLegT3 = root.getChild("rightLegJoint").getChild("rightLegT3");
        this.rightLegT4 = root.getChild("rightLegJoint").getChild("rightLegT4");
        this.rightarm = root.getChild("rightarm");
        this.tentacle1 = root.getChild("leftarm").getChild("tentacle1");
        this.tentacle2 = root.getChild("leftarm").getChild("tentacle2");
        this.tentacle3 = root.getChild("leftarm").getChild("tentacle3");
        this.tentacle4 = root.getChild("leftarm").getChild("tentacle4");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition mask1 = head.addOrReplaceChild("mask1",
                CubeListBuilder.create().texOffs(32, 0).mirror().addBox(-3.4F, -8F, -6F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition mask2 = head.addOrReplaceChild("mask2",
                CubeListBuilder.create().texOffs(32, 0).addBox(-2.6F, -8F, -6F, 6F, 8F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 16).addBox(-4F, 0F, -2F, 8F, 16F, 4F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition leftarm = root.addOrReplaceChild("leftarm",
                CubeListBuilder.create().texOffs(0, 20).mirror().addBox(0F, -2F, -2F, 4F, 10F, 4F),
                PartPose.offset(4F, 2F, 0F));
        PartDefinition tentacle1 = leftarm.addOrReplaceChild("tentacle1",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(1F, 8F, 1F));
        PartDefinition tentacle2 = leftarm.addOrReplaceChild("tentacle2",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(3F, 8F, 1F));
        PartDefinition tentacle3 = leftarm.addOrReplaceChild("tentacle3",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(1F, 8F, -1F));
        PartDefinition tentacle4 = leftarm.addOrReplaceChild("tentacle4",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1F, 0F, -1F, 2F, 6F, 2F),
                PartPose.offset(3F, 8F, -1F));
        PartDefinition rightarm = root.addOrReplaceChild("rightarm",
                CubeListBuilder.create().texOffs(0, 20).mirror().addBox(-4F, -2F, -2F, 4F, 16F, 4F),
                PartPose.offset(-4F, 2F, 0F));
        PartDefinition rightLegJoint = root.addOrReplaceChild("rightLegJoint",
                CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(-2F, 16F, 0F));
        PartDefinition rightLegT1 = rightLegJoint.addOrReplaceChild("rightLegT1",
                CubeListBuilder.create().texOffs(18, 34).addBox(-2F, 0F, -2F, 2F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rightLegB1 = rightLegT1.addOrReplaceChild("rightLegB1",
                CubeListBuilder.create().texOffs(18, 38).addBox(-2F, 0F, -2F, 2F, 4F, 2F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition rightLegT2 = rightLegJoint.addOrReplaceChild("rightLegT2",
                CubeListBuilder.create().texOffs(20, 34).addBox(0F, 0F, -2F, 2F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rightLegB2 = rightLegT2.addOrReplaceChild("rightLegB2",
                CubeListBuilder.create().texOffs(20, 38).addBox(0F, 0F, -2F, 2F, 4F, 2F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition rightLegT3 = rightLegJoint.addOrReplaceChild("rightLegT3",
                CubeListBuilder.create().texOffs(32, 34).addBox(-2F, 0F, 0F, 2F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rightLegB3 = rightLegT3.addOrReplaceChild("rightLegB3",
                CubeListBuilder.create().texOffs(32, 38).addBox(-2F, 0F, 0F, 2F, 4F, 2F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition rightLegT4 = rightLegJoint.addOrReplaceChild("rightLegT4",
                CubeListBuilder.create().texOffs(30, 34).addBox(0F, 0F, 0F, 2F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rightLegB4 = rightLegT4.addOrReplaceChild("rightLegB4",
                CubeListBuilder.create().texOffs(30, 38).addBox(0F, 0F, 0F, 2F, 4F, 2F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition leftLegJoint = root.addOrReplaceChild("leftLegJoint",
                CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(2F, 16F, 0F));
        PartDefinition leftLegT1 = leftLegJoint.addOrReplaceChild("leftLegT1",
                CubeListBuilder.create().texOffs(22, 34).addBox(-2F, 0F, -2F, 2F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition leftLegB1 = leftLegT1.addOrReplaceChild("leftLegB1",
                CubeListBuilder.create().texOffs(22, 38).addBox(-2F, 0F, -2F, 2F, 4F, 2F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition leftLegT2 = leftLegJoint.addOrReplaceChild("leftLegT2",
                CubeListBuilder.create().texOffs(24, 34).addBox(0F, 0F, -2F, 2F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition leftLegB2 = leftLegT2.addOrReplaceChild("leftLegB2",
                CubeListBuilder.create().texOffs(24, 38).addBox(0F, 0F, -2F, 2F, 4F, 2F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition leftLegT3 = leftLegJoint.addOrReplaceChild("leftLegT3",
                CubeListBuilder.create().texOffs(28, 38).addBox(-2F, 0F, 0F, 2F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition leftLegB3 = leftLegT3.addOrReplaceChild("leftLegB3",
                CubeListBuilder.create().texOffs(28, 38).addBox(-2F, 0F, 0F, 2F, 4F, 2F),
                PartPose.offset(0F, 4F, 0F));
        PartDefinition leftLegT4 = leftLegJoint.addOrReplaceChild("leftLegT4",
                CubeListBuilder.create().texOffs(26, 38).addBox(0F, 0F, 0F, 2F, 4F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition leftLegB4 = leftLegT4.addOrReplaceChild("leftLegB4",
                CubeListBuilder.create().texOffs(26, 38).addBox(0F, 0F, 0F, 2F, 4F, 2F),
                PartPose.offset(0F, 4F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    this.head.yRot = netHeadYaw / (180F / (float)Math.PI);
    this.head.xRot = headPitch / (180F / (float)Math.PI);
    this.rightarm.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.leftarm.xRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.rightarm.zRot = 0.0F;
    this.leftarm.zRot = 0.0F;
    this.rightLegJoint.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount * 0.5F;
    this.leftLegJoint.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount * 0.5F;
    this.rightLegJoint.yRot = 0.0F;
    this.leftLegJoint.yRot = 0.0F;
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
    float flap = Mth.sin(ageInTicks * 0.2F) * 0.3F;
    float flap2 = Mth.cos(ageInTicks * 0.2F) * 0.4F;
    this.leftLegT1.yRot = (flap * 10.5F * (float)Math.PI / 180.0F + 0.3f) * limbSwingAmount;
    this.leftLegT1.xRot = flap2 * 6.5F * (float)Math.PI / 180.0F * limbSwingAmount;
    this.leftLegT3.yRot = (flap * 10.5F * (float)Math.PI / 180.0F - 0.3f) * limbSwingAmount;
    this.leftLegT3.xRot = flap2 * 6.5F * (float)Math.PI / 180.0F * limbSwingAmount;
    this.leftLegT4.yRot = (flap * 10.5F * (float)Math.PI / 180.0F + 0.3F) * limbSwingAmount;
    this.leftLegT4.xRot = flap2 * 6.5F * (float)Math.PI / 180.0F * limbSwingAmount;
    this.leftLegT2.yRot = (flap * 10.5F * (float)Math.PI / 180.0F - 0.3F) * limbSwingAmount;
    this.leftLegT2.xRot = flap2 * 6.5F * (float)Math.PI / 180.0F * limbSwingAmount;
    this.rightLegT1.yRot = (flap * 10.5F * (float)Math.PI / 180.0F - 0.3F) * limbSwingAmount;
    this.rightLegT1.xRot = flap2 * 6.5F * (float)Math.PI / 180.0F * limbSwingAmount;
    this.rightLegT3.yRot = (flap * 10.5F * (float)Math.PI / 180.0F + 0.3F) * limbSwingAmount;
    this.rightLegT3.xRot = flap2 * 6.5F * (float)Math.PI / 180.0F * limbSwingAmount;
    this.rightLegT4.yRot = (flap * 10.5F * (float)Math.PI / 180.0F - 0.3F) * limbSwingAmount;
    this.rightLegT4.xRot = flap2 * 6.5F * (float)Math.PI / 180.0F * limbSwingAmount;
    this.rightLegT2.yRot = (flap * 10.5F * (float)Math.PI / 180.0F + 0.3F) * limbSwingAmount;
    this.rightLegT2.xRot = flap2 * 6.5F * (float)Math.PI / 180.0F * limbSwingAmount;
    this.rightLegB1.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.rightLegB1.zRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.rightLegB1.yRot = 0.0F;
    this.rightLegB2.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.rightLegB2.zRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.rightLegB2.yRot = 0.0F;
    this.rightLegB3.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.rightLegB3.zRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.rightLegB3.yRot = 0.0F;
    this.rightLegB4.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.rightLegB4.zRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.rightLegB4.yRot = 0.0F;
    this.leftLegB1.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.leftLegB1.zRot = -Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.leftLegB1.yRot = 0.0F;
    this.leftLegB2.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.leftLegB2.zRot = -Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.leftLegB2.yRot = 0.0F;
    this.leftLegB3.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.leftLegB3.zRot = -Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.leftLegB3.yRot = 0.0F;
    this.leftLegB4.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.leftLegB4.zRot = -Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.leftLegB4.yRot = 0.0F;
    if (entity.isPassenger())
    {
    this.rightarm.xRot += -((float)Math.PI / 5F);
    this.leftarm.xRot += -((float)Math.PI / 5F);
    this.rightLegJoint.xRot = -((float)Math.PI * 2F / 5F);
    this.leftLegJoint.xRot = -((float)Math.PI * 2F / 5F);
    this.rightLegJoint.yRot = (float)Math.PI / 10F;
    this.leftLegJoint.yRot = -((float)Math.PI / 10F);
    }
    this.rightarm.yRot = 0.0F;
    this.leftarm.yRot = 0.0F;
    float f6;
    float f7;
    if (this.attackTime > -9990.0F)
    {
    f6 = this.attackTime;
    this.body.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightarm.yRot += this.body.yRot;
    this.leftarm.yRot += this.body.yRot;
    f6 = 1.0F - this.attackTime;
    f6 *= f6;
    f6 *= f6;
    f6 = 1.0F - f6;
    f7 = Mth.sin(f6 * (float)Math.PI);
    float f8 = Mth.sin(this.attackTime * (float)Math.PI) * -(this.head.xRot - 0.7F) * 0.75F;
    this.rightarm.xRot = (float)(this.rightarm.xRot - (f7 * 1.2D + f8));
    this.rightarm.yRot += this.body.yRot * 2.0F;
    this.rightarm.zRot = Mth.sin(this.attackTime * (float)Math.PI) * -0.4F;
    this.leftarm.xRot = (float)(this.leftarm.xRot - (f7 * 1.2D + f8));
    this.leftarm.yRot += this.body.yRot * -2.0F;
    this.leftarm.zRot = Mth.sin(this.attackTime * (float)Math.PI) * 0.4F;
    }
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
