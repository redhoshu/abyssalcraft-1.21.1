package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.common.entity.boss.EntityJzahar;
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
 * JzaharModel：由 1.12 模型 ModelJzahar.java 自动转换（128x64 贴图）。
 */
public class JzaharModel<T extends Entity> extends EntityModel<T> {

    private final ModelPart root;
// ---- fields ----
    private final ModelPart abyssalnomicon;
    private final ModelPart body;
    private final ModelPart cube;
    private final ModelPart eye1;
    private final ModelPart eye2;
    private final ModelPart fT1;
    private final ModelPart fT12;
    private final ModelPart fT13;
    private final ModelPart fT2;
    private final ModelPart fT22;
    private final ModelPart fT23;
    private final ModelPart fT3;
    private final ModelPart fT32;
    private final ModelPart fT33;
    private final ModelPart foot1;
    private final ModelPart foot2;
    private final ModelPart foot3;
    private final ModelPart foot4;
    private final ModelPart foot5;
    private final ModelPart foot6;
    private final ModelPart foot7;
    private final ModelPart foot8;
    private final ModelPart head;
    private final ModelPart maskLeft;
    private final ModelPart maskRight;
    private final ModelPart robeLeftInner;
    private final ModelPart robeLeftOuter;
    private final ModelPart robeRightInner;
    private final ModelPart robeRightOuter;
    private final ModelPart staff1;
    private final ModelPart staff2;
    private final ModelPart staff3;
    private final ModelPart staff4;
    private final ModelPart staff5;
    private final ModelPart staff6;
    private final ModelPart tentacle1;
    private final ModelPart tentacle12;
    private final ModelPart tentacle13;
    private final ModelPart tentacle2;
    private final ModelPart tentacle22;
    private final ModelPart tentacle23;
    private final ModelPart tentacle3;
    private final ModelPart tentacle32;
    private final ModelPart tentacle33;
    private final ModelPart tentacle4;
    private final ModelPart tentacle42;
    private final ModelPart tentacle43;
    private final ModelPart tentacle5;
    private final ModelPart tentacle52;
    private final ModelPart tentacle53;
    private final ModelPart tentacle6;
    private final ModelPart tentacle62;
    private final ModelPart tentacle63;
    private final ModelPart tentacle7;
    private final ModelPart tentacle72;
    private final ModelPart tentacle73;
    private final ModelPart tentacle8;
    private final ModelPart tentacle82;
    private final ModelPart tentacle83;

    public JzaharModel(ModelPart root) {
        this.root = root;
        this.abyssalnomicon = root.getChild("abyssalnomicon");
        this.body = root.getChild("body");
        this.cube = root.getChild("staff1").getChild("cube");
        this.eye1 = root.getChild("body").getChild("eye1");
        this.eye2 = root.getChild("body").getChild("eye1").getChild("eye2");
        this.fT1 = root.getChild("body").getChild("head").getChild("fT1");
        this.fT12 = root.getChild("body").getChild("head").getChild("fT1").getChild("fT12");
        this.fT13 = root.getChild("body").getChild("head").getChild("fT1").getChild("fT12").getChild("fT13");
        this.fT2 = root.getChild("body").getChild("head").getChild("fT2");
        this.fT22 = root.getChild("body").getChild("head").getChild("fT2").getChild("fT22");
        this.fT23 = root.getChild("body").getChild("head").getChild("fT2").getChild("fT22").getChild("fT23");
        this.fT3 = root.getChild("body").getChild("head").getChild("fT3");
        this.fT32 = root.getChild("body").getChild("head").getChild("fT3").getChild("fT32");
        this.fT33 = root.getChild("body").getChild("head").getChild("fT3").getChild("fT32").getChild("fT33");
        this.foot1 = root.getChild("body").getChild("tentacle1").getChild("tentacle12").getChild("tentacle13").getChild("foot1");
        this.foot2 = root.getChild("body").getChild("tentacle2").getChild("tentacle22").getChild("tentacle23").getChild("foot2");
        this.foot3 = root.getChild("body").getChild("tentacle3").getChild("tentacle32").getChild("tentacle33").getChild("foot3");
        this.foot4 = root.getChild("body").getChild("tentacle4").getChild("tentacle42").getChild("tentacle43").getChild("foot4");
        this.foot5 = root.getChild("body").getChild("tentacle5").getChild("tentacle52").getChild("tentacle53").getChild("foot5");
        this.foot6 = root.getChild("body").getChild("tentacle6").getChild("tentacle62").getChild("tentacle63").getChild("foot6");
        this.foot7 = root.getChild("body").getChild("tentacle7").getChild("tentacle72").getChild("tentacle73").getChild("foot7");
        this.foot8 = root.getChild("body").getChild("tentacle8").getChild("tentacle82").getChild("tentacle83").getChild("foot8");
        this.head = root.getChild("body").getChild("head");
        this.maskLeft = root.getChild("body").getChild("head").getChild("maskLeft");
        this.maskRight = root.getChild("body").getChild("head").getChild("maskRight");
        this.robeLeftInner = root.getChild("body").getChild("robeLeftInner");
        this.robeLeftOuter = root.getChild("body").getChild("robeLeftOuter");
        this.robeRightInner = root.getChild("body").getChild("robeRightInner");
        this.robeRightOuter = root.getChild("body").getChild("robeRightOuter");
        this.staff1 = root.getChild("staff1");
        this.staff2 = root.getChild("staff1").getChild("staff2");
        this.staff3 = root.getChild("staff1").getChild("staff3");
        this.staff4 = root.getChild("staff1").getChild("staff4");
        this.staff5 = root.getChild("staff1").getChild("staff5");
        this.staff6 = root.getChild("staff1").getChild("staff6");
        this.tentacle1 = root.getChild("body").getChild("tentacle1");
        this.tentacle12 = root.getChild("body").getChild("tentacle1").getChild("tentacle12");
        this.tentacle13 = root.getChild("body").getChild("tentacle1").getChild("tentacle12").getChild("tentacle13");
        this.tentacle2 = root.getChild("body").getChild("tentacle2");
        this.tentacle22 = root.getChild("body").getChild("tentacle2").getChild("tentacle22");
        this.tentacle23 = root.getChild("body").getChild("tentacle2").getChild("tentacle22").getChild("tentacle23");
        this.tentacle3 = root.getChild("body").getChild("tentacle3");
        this.tentacle32 = root.getChild("body").getChild("tentacle3").getChild("tentacle32");
        this.tentacle33 = root.getChild("body").getChild("tentacle3").getChild("tentacle32").getChild("tentacle33");
        this.tentacle4 = root.getChild("body").getChild("tentacle4");
        this.tentacle42 = root.getChild("body").getChild("tentacle4").getChild("tentacle42");
        this.tentacle43 = root.getChild("body").getChild("tentacle4").getChild("tentacle42").getChild("tentacle43");
        this.tentacle5 = root.getChild("body").getChild("tentacle5");
        this.tentacle52 = root.getChild("body").getChild("tentacle5").getChild("tentacle52");
        this.tentacle53 = root.getChild("body").getChild("tentacle5").getChild("tentacle52").getChild("tentacle53");
        this.tentacle6 = root.getChild("body").getChild("tentacle6");
        this.tentacle62 = root.getChild("body").getChild("tentacle6").getChild("tentacle62");
        this.tentacle63 = root.getChild("body").getChild("tentacle6").getChild("tentacle62").getChild("tentacle63");
        this.tentacle7 = root.getChild("body").getChild("tentacle7");
        this.tentacle72 = root.getChild("body").getChild("tentacle7").getChild("tentacle72");
        this.tentacle73 = root.getChild("body").getChild("tentacle7").getChild("tentacle72").getChild("tentacle73");
        this.tentacle8 = root.getChild("body").getChild("tentacle8");
        this.tentacle82 = root.getChild("body").getChild("tentacle8").getChild("tentacle82");
        this.tentacle83 = root.getChild("body").getChild("tentacle8").getChild("tentacle82").getChild("tentacle83");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition abyssalnomicon = root.addOrReplaceChild("abyssalnomicon",
                CubeListBuilder.create().texOffs(28, 27).addBox(-5F, -12F, -1.5F, 10F, 12F, 3F),
                PartPose.offset(15F, -5.43F, 3F));
        PartDefinition staff1 = root.addOrReplaceChild("staff1",
                CubeListBuilder.create().texOffs(54, 27).addBox(-4.8F, -20.7F, -1.4F, 1F, 18F, 1F),
                PartPose.offsetAndRotation(-11F, 6F, 4F, 0F, 0F, 0F));
        PartDefinition cube = staff1.addOrReplaceChild("cube",
                CubeListBuilder.create().texOffs(62, 42).addBox(-14F, -20F, -8.5F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.483282F, 0.520457F));
        PartDefinition staff2 = staff1.addOrReplaceChild("staff2",
                CubeListBuilder.create().texOffs(62, 27).addBox(6F, -23.8F, -1.4F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.523599F));
        PartDefinition staff3 = staff1.addOrReplaceChild("staff3",
                CubeListBuilder.create().texOffs(66, 27).addBox(-6.7F, -25.6F, -1.4F, 1F, 2F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition staff4 = staff1.addOrReplaceChild("staff4",
                CubeListBuilder.create().texOffs(66, 30).addBox(-21.6F, -19.3F, -1.4F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.698132F));
        PartDefinition staff5 = staff1.addOrReplaceChild("staff5",
                CubeListBuilder.create().texOffs(62, 32).addBox(18.3F, -21.5F, -1.4F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.872665F));
        PartDefinition staff6 = staff1.addOrReplaceChild("staff6",
                CubeListBuilder.create().texOffs(66, 35).addBox(-3.9F, 1F, -4.1F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, -0.892212F, 0.594808F, 0.223053F));
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 18F, 22F, 5F),
                PartPose.offset(-9F, -28F, 0F));
        PartDefinition eye1 = body.addOrReplaceChild("eye1",
                CubeListBuilder.create().texOffs(70, 0).addBox(0F, 0F, 0F, 5F, 5F, 1F),
                PartPose.offset(6.5F, 7F, -1F));
        PartDefinition eye2 = eye1.addOrReplaceChild("eye2",
                CubeListBuilder.create().texOffs(70, 6).addBox(0F, 0F, 0F, 2F, 2F, 1F),
                PartPose.offset(1.5F, 1.5F, -1F));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(72, 0).addBox(-5F, -10F, -5F, 10F, 10F, 10F),
                PartPose.offset(9F, 0F, 1F));
        PartDefinition fT1 = head.addOrReplaceChild("fT1",
                CubeListBuilder.create().texOffs(116, 0).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(-3F, -2F, -5.5F, 0F, 0.349066F, 0F));
        PartDefinition fT12 = fT1.addOrReplaceChild("fT12",
                CubeListBuilder.create().texOffs(116, 2).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 2F, 0F));
        PartDefinition fT13 = fT12.addOrReplaceChild("fT13",
                CubeListBuilder.create().texOffs(116, 4).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 2F, 0F));
        PartDefinition fT2 = head.addOrReplaceChild("fT2",
                CubeListBuilder.create().texOffs(116, 0).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, -2F, -6F));
        PartDefinition fT22 = fT2.addOrReplaceChild("fT22",
                CubeListBuilder.create().texOffs(116, 2).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 2F, 0F));
        PartDefinition fT23 = fT22.addOrReplaceChild("fT23",
                CubeListBuilder.create().texOffs(116, 4).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 2F, 0F));
        PartDefinition fT3 = head.addOrReplaceChild("fT3",
                CubeListBuilder.create().texOffs(116, 0).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                PartPose.offsetAndRotation(3F, -2F, -5.5F, 0F, -0.349066F, 0F));
        PartDefinition fT32 = fT3.addOrReplaceChild("fT32",
                CubeListBuilder.create().texOffs(116, 2).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 2F, 0F));
        PartDefinition fT33 = fT32.addOrReplaceChild("fT33",
                CubeListBuilder.create().texOffs(116, 4).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 2F, 0F));
        PartDefinition maskLeft = head.addOrReplaceChild("maskLeft",
                CubeListBuilder.create().texOffs(102, 0).addBox(-2.5F, -10F, -7F, 6F, 8F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.349066F, 0F));
        PartDefinition maskRight = head.addOrReplaceChild("maskRight",
                CubeListBuilder.create().texOffs(102, 0).addBox(-3.5F, -10F, -7F, 6F, 8F, 1F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.349066F, 0F));
        PartDefinition robeLeftInner = body.addOrReplaceChild("robeLeftInner",
                CubeListBuilder.create().texOffs(58, 0).addBox(0F, 0F, 0F, 5F, 26F, 1F),
                PartPose.offset(13F, 0F, -1F));
        PartDefinition robeLeftOuter = body.addOrReplaceChild("robeLeftOuter",
                CubeListBuilder.create().texOffs(59, 0).addBox(0F, 0F, 0F, 4F, 26F, 1F),
                PartPose.offset(14F, 0F, -2F));
        PartDefinition robeRightInner = body.addOrReplaceChild("robeRightInner",
                CubeListBuilder.create().texOffs(46, 0).addBox(0F, 0F, 0F, 5F, 26F, 1F),
                PartPose.offset(0F, 0F, -1F));
        PartDefinition robeRightOuter = body.addOrReplaceChild("robeRightOuter",
                CubeListBuilder.create().texOffs(46, 0).addBox(0F, 0F, 0F, 4F, 26F, 1F),
                PartPose.offset(0F, 0F, -2F));
        PartDefinition tentacle1 = body.addOrReplaceChild("tentacle1",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(4.5F, 22F, 2F, -0.0872665F, 0.349066F, 0F));
        PartDefinition tentacle12 = tentacle1.addOrReplaceChild("tentacle12",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition tentacle13 = tentacle12.addOrReplaceChild("tentacle13",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition foot1 = tentacle13.addOrReplaceChild("foot1",
                CubeListBuilder.create().texOffs(0, 42).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition tentacle2 = body.addOrReplaceChild("tentacle2",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(7.5F, 22F, 2F, -0.0872665F, 0.1309F, 0F));
        PartDefinition tentacle22 = tentacle2.addOrReplaceChild("tentacle22",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition tentacle23 = tentacle22.addOrReplaceChild("tentacle23",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition foot2 = tentacle23.addOrReplaceChild("foot2",
                CubeListBuilder.create().texOffs(0, 42).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition tentacle3 = body.addOrReplaceChild("tentacle3",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(10.5F, 22F, 2F, -0.0872665F, -0.1309F, 0F));
        PartDefinition tentacle32 = tentacle3.addOrReplaceChild("tentacle32",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition tentacle33 = tentacle32.addOrReplaceChild("tentacle33",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition foot3 = tentacle33.addOrReplaceChild("foot3",
                CubeListBuilder.create().texOffs(0, 42).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition tentacle4 = body.addOrReplaceChild("tentacle4",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(13.5F, 22F, 2F, -0.0872665F, -0.349066F, 0F));
        PartDefinition tentacle42 = tentacle4.addOrReplaceChild("tentacle42",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition tentacle43 = tentacle42.addOrReplaceChild("tentacle43",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition foot4 = tentacle43.addOrReplaceChild("foot4",
                CubeListBuilder.create().texOffs(0, 42).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition tentacle5 = body.addOrReplaceChild("tentacle5",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(4.5F, 22F, 3F, 0.0872665F, -0.349066F, 0F));
        PartDefinition tentacle52 = tentacle5.addOrReplaceChild("tentacle52",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition tentacle53 = tentacle52.addOrReplaceChild("tentacle53",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition foot5 = tentacle53.addOrReplaceChild("foot5",
                CubeListBuilder.create().texOffs(0, 42).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition tentacle6 = body.addOrReplaceChild("tentacle6",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(10.5F, 22F, 3F, 0.0872665F, 0.1309F, 0F));
        PartDefinition tentacle62 = tentacle6.addOrReplaceChild("tentacle62",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition tentacle63 = tentacle62.addOrReplaceChild("tentacle63",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition foot6 = tentacle63.addOrReplaceChild("foot6",
                CubeListBuilder.create().texOffs(0, 42).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition tentacle7 = body.addOrReplaceChild("tentacle7",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(13.5F, 22F, 3F, 0.0872665F, 0.349066F, 0F));
        PartDefinition tentacle72 = tentacle7.addOrReplaceChild("tentacle72",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition tentacle73 = tentacle72.addOrReplaceChild("tentacle73",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition foot7 = tentacle73.addOrReplaceChild("foot7",
                CubeListBuilder.create().texOffs(0, 42).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition tentacle8 = body.addOrReplaceChild("tentacle8",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(7.5F, 22F, 3F, 0.0872665F, -0.1309F, 0F));
        PartDefinition tentacle82 = tentacle8.addOrReplaceChild("tentacle82",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition tentacle83 = tentacle82.addOrReplaceChild("tentacle83",
                CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        PartDefinition foot8 = tentacle83.addOrReplaceChild("foot8",
                CubeListBuilder.create().texOffs(0, 42).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0.01F, 8F, -0.01F));
        return LayerDefinition.create(mesh, 128, 64);
    }


    private float animAge;

    private void animateTentacle(T entity, ModelPart t1, ModelPart t2, ModelPart t3, ModelPart foot, boolean flip) {
        float speed = 0.02F * (entity.getId() % 10);
        float angle = Mth.sin(animAge * speed) * 4.5F * (float) Math.PI / 180.0F;
        t1.xRot = angle;
        t2.xRot = angle;
        t3.xRot = angle;
        foot.xRot = flip ? -angle : angle;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    this.animAge = ageInTicks;
    this.head.yRot = netHeadYaw / (180F / (float)Math.PI);
    this.head.xRot = headPitch / (180F / (float)Math.PI);
    // Face tentacle animation
    float swingSpeed = 0.0599F;
    float swing = Mth.sin(entity.tickCount * swingSpeed) * 4.5F * (float)Math.PI / 180.0F;
    this.fT1.xRot = swing;
    this.fT12.xRot = swing;
    this.fT13.xRot = swing;
    this.fT2.xRot = swing;
    this.fT22.xRot = swing;
    this.fT23.xRot = swing;
    this.fT3.xRot = swing;
    this.fT32.xRot = swing;
    this.fT33.xRot = swing;
    for(int i = 0; i < 4; i++)
    abyssalnomicon.y = -5.5F + Mth.cos((i * 2 + ageInTicks) * 0.25F);
    for(int i = 0; i < 4; i++)
    staff1.y = 6F + Mth.cos((i * 2 + ageInTicks) * 0.25F);
    animateTentacle(entity, tentacle1, tentacle12, tentacle13, foot1, false);
    animateTentacle(entity, tentacle2, tentacle22, tentacle23, foot2, false);
    animateTentacle(entity, tentacle3, tentacle32, tentacle33, foot3, false);
    animateTentacle(entity, tentacle4, tentacle42, tentacle43, foot4, false);
    animateTentacle(entity, tentacle5, tentacle52, tentacle53, foot5, true);
    animateTentacle(entity, tentacle6, tentacle62, tentacle63, foot6, true);
    animateTentacle(entity, tentacle7, tentacle72, tentacle73, foot7, true);
    animateTentacle(entity, tentacle8, tentacle82, tentacle83, foot8, true);
    staff1.xRot = 0; staff1.yRot = 0; staff1.zRot = 0;
    float f6;
    float f7;
    if (this.attackTime > -9990.0F)
    {
    f6 = this.attackTime;
    this.staff1.yRot += Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F;
    f6 = 1.0F - this.attackTime;
    f6 *= f6;
    f6 *= f6;
    f6 = 1.0F - f6;
    f7 = Mth.sin(f6 * (float)Math.PI);
    float f8 = Mth.sin(this.attackTime * (float)Math.PI) * 0.75F;
    this.staff1.xRot = (float)(this.staff1.xRot + (f7 * 1.2D + f8));
    this.staff1.yRot += Mth.sin(Mth.sqrt(f6) * (float)Math.PI * 2.0F) * 0.2F * 2.0F;
    }
    int deathTicks = ((EntityJzahar)entity).deathTicks;
    if(deathTicks <= 800 && deathTicks > 0){
    this.head.xRot = 20F;
    eye1.visible = false;
    abyssalnomicon.visible = false;
    staff1.visible = false;
    fT1.visible = false;
    fT2.visible = false;
    fT3.visible = false;
    tentacle1.visible = false;
    tentacle2.visible = false;
    tentacle3.visible = false;
    tentacle4.visible = false;
    tentacle5.visible = false;
    tentacle6.visible = false;
    tentacle7.visible = false;
    tentacle8.visible = false;
    foot1.visible = false;
    foot2.visible = false;
    foot3.visible = false;
    foot4.visible = false;
    foot5.visible = false;
    foot6.visible = false;
    for(int i = 0; i < 4; i++)
    body.y = -9.5F + Mth.cos((i * 2 + ageInTicks) * 0.25F);
    }
    if(deathTicks == 0){
    this.head.xRot = headPitch / (180F / (float)Math.PI);
    eye1.visible = true;
    abyssalnomicon.visible = true;
    staff1.visible = true;
    fT1.visible = true;
    fT2.visible = true;
    fT3.visible = true;
    tentacle1.visible = true;
    tentacle2.visible = true;
    tentacle3.visible = true;
    tentacle4.visible = true;
    tentacle5.visible = true;
    tentacle6.visible = true;
    tentacle7.visible = true;
    tentacle8.visible = true;
    foot1.visible = true;
    foot2.visible = true;
    foot3.visible = true;
    foot4.visible = true;
    foot5.visible = true;
    foot6.visible = true;
    for(int i = 0; i < 4; i++)
    body.y = -28F + Mth.cos((i * 4 + ageInTicks) * 0.25F);
    }
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
