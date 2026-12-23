package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.common.entity.EntitySkeletonGoliath;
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
 * SkeletonGoliathModel：由 1.12 模型 ModelSkeletonGoliath.java 自动转换（128x64 贴图）。
 */
public class SkeletonGoliathModel<T extends Entity> extends EntityModel<T> {

    private final ModelPart root;
// ---- fields ----
    private final ModelPart head;
    private final ModelPart jaw1;
    private final ModelPart jaw2;
    private final ModelPart jaw3;
    private final ModelPart leftarm;
    private final ModelPart leftjaw;
    private final ModelPart leftleg;
    private final ModelPart leftrib1;
    private final ModelPart leftrib12;
    private final ModelPart leftrib13;
    private final ModelPart leftrib2;
    private final ModelPart leftrib22;
    private final ModelPart leftrib23;
    private final ModelPart leftrib3;
    private final ModelPart leftrib32;
    private final ModelPart leftrib33;
    private final ModelPart leftrib4;
    private final ModelPart leftrib42;
    private final ModelPart leftrib43;
    private final ModelPart leftrib5;
    private final ModelPart leftrib52;
    private final ModelPart leftrib53;
    private final ModelPart leftrib6;
    private final ModelPart leftrib62;
    private final ModelPart leftrib63;
    private final ModelPart pelvis;
    private final ModelPart rightarm;
    private final ModelPart rightjaw;
    private final ModelPart rightleg;
    private final ModelPart rightrib1;
    private final ModelPart rightrib12;
    private final ModelPart rightrib13;
    private final ModelPart rightrib2;
    private final ModelPart rightrib22;
    private final ModelPart rightrib23;
    private final ModelPart rightrib3;
    private final ModelPart rightrib32;
    private final ModelPart rightrib33;
    private final ModelPart rightrib4;
    private final ModelPart rightrib42;
    private final ModelPart rightrib43;
    private final ModelPart rightrib5;
    private final ModelPart rightrib52;
    private final ModelPart rightrib53;
    private final ModelPart rightrib6;
    private final ModelPart rightrib62;
    private final ModelPart rightrib63;
    private final ModelPart shoulders;
    private final ModelPart spine;
    private final ModelPart sternum;
    private final ModelPart tooth1;
    private final ModelPart tooth2;
    private final ModelPart tooth3;
    private final ModelPart tooth4;
    private final ModelPart tooth5;

    public SkeletonGoliathModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.jaw1 = root.getChild("head").getChild("jaw1");
        this.jaw2 = root.getChild("head").getChild("jaw2");
        this.jaw3 = root.getChild("head").getChild("jaw3");
        this.leftarm = root.getChild("leftarm");
        this.leftjaw = root.getChild("head").getChild("leftjaw");
        this.leftleg = root.getChild("leftleg");
        this.leftrib1 = root.getChild("spine").getChild("leftrib1");
        this.leftrib12 = root.getChild("spine").getChild("leftrib1").getChild("leftrib12");
        this.leftrib13 = root.getChild("spine").getChild("leftrib1").getChild("leftrib13");
        this.leftrib2 = root.getChild("spine").getChild("leftrib2");
        this.leftrib22 = root.getChild("spine").getChild("leftrib2").getChild("leftrib22");
        this.leftrib23 = root.getChild("spine").getChild("leftrib2").getChild("leftrib23");
        this.leftrib3 = root.getChild("spine").getChild("leftrib3");
        this.leftrib32 = root.getChild("spine").getChild("leftrib3").getChild("leftrib32");
        this.leftrib33 = root.getChild("spine").getChild("leftrib3").getChild("leftrib33");
        this.leftrib4 = root.getChild("spine").getChild("leftrib4");
        this.leftrib42 = root.getChild("spine").getChild("leftrib4").getChild("leftrib42");
        this.leftrib43 = root.getChild("spine").getChild("leftrib4").getChild("leftrib43");
        this.leftrib5 = root.getChild("spine").getChild("leftrib5");
        this.leftrib52 = root.getChild("spine").getChild("leftrib5").getChild("leftrib52");
        this.leftrib53 = root.getChild("spine").getChild("leftrib5").getChild("leftrib53");
        this.leftrib6 = root.getChild("spine").getChild("leftrib6");
        this.leftrib62 = root.getChild("spine").getChild("leftrib6").getChild("leftrib62");
        this.leftrib63 = root.getChild("spine").getChild("leftrib6").getChild("leftrib63");
        this.pelvis = root.getChild("pelvis");
        this.rightarm = root.getChild("rightarm");
        this.rightjaw = root.getChild("head").getChild("rightjaw");
        this.rightleg = root.getChild("rightleg");
        this.rightrib1 = root.getChild("spine").getChild("rightrib1");
        this.rightrib12 = root.getChild("spine").getChild("rightrib1").getChild("rightrib12");
        this.rightrib13 = root.getChild("spine").getChild("rightrib1").getChild("rightrib13");
        this.rightrib2 = root.getChild("spine").getChild("rightrib2");
        this.rightrib22 = root.getChild("spine").getChild("rightrib2").getChild("rightrib22");
        this.rightrib23 = root.getChild("spine").getChild("rightrib2").getChild("rightrib23");
        this.rightrib3 = root.getChild("spine").getChild("rightrib3");
        this.rightrib32 = root.getChild("spine").getChild("rightrib3").getChild("rightrib32");
        this.rightrib33 = root.getChild("spine").getChild("rightrib3").getChild("rightrib33");
        this.rightrib4 = root.getChild("spine").getChild("rightrib4");
        this.rightrib42 = root.getChild("spine").getChild("rightrib4").getChild("rightrib42");
        this.rightrib43 = root.getChild("spine").getChild("rightrib4").getChild("rightrib43");
        this.rightrib5 = root.getChild("spine").getChild("rightrib5");
        this.rightrib52 = root.getChild("spine").getChild("rightrib5").getChild("rightrib52");
        this.rightrib53 = root.getChild("spine").getChild("rightrib5").getChild("rightrib53");
        this.rightrib6 = root.getChild("spine").getChild("rightrib6");
        this.rightrib62 = root.getChild("spine").getChild("rightrib6").getChild("rightrib62");
        this.rightrib63 = root.getChild("spine").getChild("rightrib6").getChild("rightrib63");
        this.shoulders = root.getChild("spine").getChild("shoulders");
        this.spine = root.getChild("spine");
        this.sternum = root.getChild("spine").getChild("sternum");
        this.tooth1 = root.getChild("head").getChild("tooth1");
        this.tooth2 = root.getChild("head").getChild("tooth2");
        this.tooth3 = root.getChild("head").getChild("tooth3");
        this.tooth4 = root.getChild("head").getChild("tooth4");
        this.tooth5 = root.getChild("head").getChild("tooth5");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(4, 0).addBox(-4F, -7F, -4F, 9F, 7F, 9F),
                PartPose.offset(0F, -15F, 0F));
        PartDefinition jaw1 = head.addOrReplaceChild("jaw1",
                CubeListBuilder.create().texOffs(24, 18).addBox(0F, 0F, 0F, 1F, 1F, 8F),
                PartPose.offset(4F, 2F, -4F));
        PartDefinition jaw2 = head.addOrReplaceChild("jaw2",
                CubeListBuilder.create().texOffs(24, 18).addBox(0F, 0F, 0F, 1F, 1F, 8F),
                PartPose.offset(-4F, 2F, -4F));
        PartDefinition jaw3 = head.addOrReplaceChild("jaw3",
                CubeListBuilder.create().texOffs(4, 18).addBox(-4F, 0F, -1F, 7F, 1F, 1F),
                PartPose.offset(1F, 2F, -3F));
        PartDefinition leftjaw = head.addOrReplaceChild("leftjaw",
                CubeListBuilder.create().texOffs(0, 16).addBox(0F, 0F, 0F, 1F, 3F, 1F),
                PartPose.offset(4F, 0F, 4F));
        PartDefinition rightjaw = head.addOrReplaceChild("rightjaw",
                CubeListBuilder.create().texOffs(0, 16).addBox(0F, 0F, 0F, 1F, 3F, 1F),
                PartPose.offset(-4F, 0F, 4F));
        PartDefinition tooth1 = head.addOrReplaceChild("tooth1",
                CubeListBuilder.create().texOffs(0, 20).addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(4F, 1F, -4F));
        PartDefinition tooth2 = head.addOrReplaceChild("tooth2",
                CubeListBuilder.create().texOffs(0, 20).addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(2F, 1F, -4F));
        PartDefinition tooth3 = head.addOrReplaceChild("tooth3",
                CubeListBuilder.create().texOffs(0, 20).addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(0F, 1F, -4F));
        PartDefinition tooth4 = head.addOrReplaceChild("tooth4",
                CubeListBuilder.create().texOffs(0, 20).addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(-2F, 1F, -4F));
        PartDefinition tooth5 = head.addOrReplaceChild("tooth5",
                CubeListBuilder.create().texOffs(0, 20).addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(-4F, 1F, -4F));
        PartDefinition pelvis = root.addOrReplaceChild("pelvis",
                CubeListBuilder.create().texOffs(50, 21).addBox(0F, 0F, 0F, 9F, 3F, 5F),
                PartPose.offset(-4F, 5F, -2F));
        PartDefinition rightleg = root.addOrReplaceChild("rightleg",
                CubeListBuilder.create().texOffs(0, 22).addBox(-1.5F, 0F, -2F, 4F, 16F, 4F),
                PartPose.offset(-2.5F, 8F, 0.5F));
        PartDefinition leftleg = root.addOrReplaceChild("leftleg",
                CubeListBuilder.create().texOffs(0, 22).addBox(-2.5F, 0F, -2F, 4F, 16F, 4F),
                PartPose.offset(3.5F, 8F, 0.5F));
        PartDefinition leftarm = root.addOrReplaceChild("leftarm",
                CubeListBuilder.create().texOffs(52, 0).addBox(0F, -1F, -2F, 4F, 16F, 4F),
                PartPose.offset(7F, -10F, 0.5F));
        PartDefinition spine = root.addOrReplaceChild("spine",
                CubeListBuilder.create().texOffs(40, 0).addBox(-2F, 0F, -2F, 3F, 20F, 3F),
                PartPose.offset(1F, -15F, 1F));
        PartDefinition leftrib1 = spine.addOrReplaceChild("leftrib1",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(1F, 8F, -1F));
        PartDefinition leftrib12 = leftrib1.addOrReplaceChild("leftrib12",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(2F, 0F, 0F, 0F, 1.5708F, 0F));
        PartDefinition leftrib13 = leftrib1.addOrReplaceChild("leftrib13",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(0F, 0F, -3F));
        PartDefinition leftrib2 = spine.addOrReplaceChild("leftrib2",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(1F, 10F, -1F));
        PartDefinition leftrib22 = leftrib2.addOrReplaceChild("leftrib22",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(2F, 0F, 0F, 0F, 1.5708F, 0F));
        PartDefinition leftrib23 = leftrib2.addOrReplaceChild("leftrib23",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(0F, 0F, -3F));
        PartDefinition leftrib3 = spine.addOrReplaceChild("leftrib3",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(1F, 12F, -1F));
        PartDefinition leftrib32 = leftrib3.addOrReplaceChild("leftrib32",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(2F, 0F, 0F, 0F, 1.5708F, 0F));
        PartDefinition leftrib33 = leftrib3.addOrReplaceChild("leftrib33",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(0F, 0F, -3F));
        PartDefinition leftrib4 = spine.addOrReplaceChild("leftrib4",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(1F, 14F, -1F));
        PartDefinition leftrib42 = leftrib4.addOrReplaceChild("leftrib42",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(2F, 0F, 0F, 0F, 1.5708F, 0F));
        PartDefinition leftrib43 = leftrib4.addOrReplaceChild("leftrib43",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(0F, 0F, -3F));
        PartDefinition leftrib5 = spine.addOrReplaceChild("leftrib5",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(1F, 16F, -1F));
        PartDefinition leftrib52 = leftrib5.addOrReplaceChild("leftrib52",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(2F, 0F, 0F, 0F, 1.5708F, 0F));
        PartDefinition leftrib53 = leftrib5.addOrReplaceChild("leftrib53",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offset(1F, 0F, -3F));
        PartDefinition leftrib6 = spine.addOrReplaceChild("leftrib6",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(1F, 18F, -1F));
        PartDefinition leftrib62 = leftrib6.addOrReplaceChild("leftrib62",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(2F, 0F, 0F, 0F, 1.5708F, 0F));
        PartDefinition leftrib63 = leftrib6.addOrReplaceChild("leftrib63",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offset(1F, 0F, -3F));
        PartDefinition rightrib1 = spine.addOrReplaceChild("rightrib1",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(-5F, 8F, -1F));
        PartDefinition rightrib12 = rightrib1.addOrReplaceChild("rightrib12",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        PartDefinition rightrib13 = rightrib1.addOrReplaceChild("rightrib13",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(0F, 0F, -3F));
        PartDefinition rightrib2 = spine.addOrReplaceChild("rightrib2",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(-5F, 10F, -1F));
        PartDefinition rightrib22 = rightrib2.addOrReplaceChild("rightrib22",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        PartDefinition rightrib23 = rightrib2.addOrReplaceChild("rightrib23",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(0F, 0F, -3F));
        PartDefinition rightrib3 = spine.addOrReplaceChild("rightrib3",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(-5F, 12F, -1F));
        PartDefinition rightrib32 = rightrib3.addOrReplaceChild("rightrib32",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        PartDefinition rightrib33 = rightrib3.addOrReplaceChild("rightrib33",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(0F, 0F, -3F));
        PartDefinition rightrib4 = spine.addOrReplaceChild("rightrib4",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(-5F, 14F, -1F));
        PartDefinition rightrib42 = rightrib4.addOrReplaceChild("rightrib42",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        PartDefinition rightrib43 = rightrib4.addOrReplaceChild("rightrib43",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(0F, 0F, -3F));
        PartDefinition rightrib5 = spine.addOrReplaceChild("rightrib5",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(-5F, 16F, -1F));
        PartDefinition rightrib52 = rightrib5.addOrReplaceChild("rightrib52",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        PartDefinition rightrib53 = rightrib5.addOrReplaceChild("rightrib53",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, -3F));
        PartDefinition rightrib6 = spine.addOrReplaceChild("rightrib6",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(-5F, 18F, -1F));
        PartDefinition rightrib62 = rightrib6.addOrReplaceChild("rightrib62",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        PartDefinition rightrib63 = rightrib6.addOrReplaceChild("rightrib63",
                CubeListBuilder.create().texOffs(11, 20).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offset(0F, 0F, -3F));
        PartDefinition shoulders = spine.addOrReplaceChild("shoulders",
                CubeListBuilder.create().texOffs(19, 27).addBox(-7F, 0F, 0F, 13F, 3F, 5F),
                PartPose.offset(0F, 4F, -3F));
        PartDefinition sternum = spine.addOrReplaceChild("sternum",
                CubeListBuilder.create().texOffs(70, 11).addBox(0F, 0F, 0F, 3F, 7F, 1F),
                PartPose.offset(-2F, 8F, -4F));
        PartDefinition rightarm = root.addOrReplaceChild("rightarm",
                CubeListBuilder.create().texOffs(52, 0).addBox(-4F, -1F, -2F, 4F, 16F, 4F),
                PartPose.offset(-6F, -10F, 0.5F));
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
    this.rightleg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.rightleg.yRot = 0.0F;
    this.leftleg.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.leftleg.yRot = 0.0F;
    if (entity.isPassenger())
    {
    this.rightarm.xRot += -((float)Math.PI / 5F);
    this.leftarm.xRot += -((float)Math.PI / 5F);
    this.rightleg.xRot = -((float)Math.PI * 2F / 5F);
    this.leftleg.xRot = -((float)Math.PI * 2F / 5F);
    this.rightleg.yRot = (float)Math.PI / 10F;
    this.leftleg.yRot = -((float)Math.PI / 10F);
    }
    this.rightarm.yRot = 0.0F;
    this.leftarm.yRot = 0.0F;
    float f6;
    float f7;
    if (this.attackTime > -9990.0F)
    {
    f6 = this.attackTime;
    this.shoulders.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.spine.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib1.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib12.xRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib13.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib2.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib22.xRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib23.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib3.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib32.xRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib33.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib4.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib42.xRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib43.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib5.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib52.xRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib53.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib6.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib62.xRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.leftrib63.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib1.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib12.xRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib13.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib2.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib22.xRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib23.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib3.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib32.xRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib33.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib4.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib42.xRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib43.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib5.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib52.xRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib53.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib6.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib62.xRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightrib63.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.sternum.yRot = Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    this.rightarm.yRot += this.spine.yRot;
    this.leftarm.yRot += this.spine.yRot;
    this.leftarm.xRot += this.spine.yRot;
    f6 = 1.0F - this.attackTime;
    f6 *= f6;
    f6 *= f6;
    f6 = 1.0F - f6;
    f7 = Mth.sin(f6 * (float)Math.PI);
    float f8 = Mth.sin(this.attackTime * (float)Math.PI) * -(this.head.xRot - 0.7F) * 0.75F;
    this.rightarm.xRot = (float)(this.rightarm.xRot - (f7 * 1.2D + f8));
    this.rightarm.yRot += this.spine.yRot * 2.0F;
    this.rightarm.zRot = Mth.sin(this.attackTime * (float)Math.PI) * -0.4F;
    }
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
