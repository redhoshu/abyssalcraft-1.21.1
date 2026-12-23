package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.common.entity.boss.EntitySacthoth;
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
 * SacthothModel：由 1.12 模型 ModelSacthoth.java 自动转换（128x64 贴图）。
 */
public class SacthothModel<T extends Entity> extends EntityModel<T> {

    private final ModelPart root;
// ---- fields ----
    private final ModelPart body;
    private final ModelPart core;
    private final ModelPart head;
    private final ModelPart leftarm1;
    private final ModelPart leftarm2;
    private final ModelPart leftleg;
    private final ModelPart leftshoulder;
    private final ModelPart rightarm1;
    private final ModelPart rightarm2;
    private final ModelPart rightleg;
    private final ModelPart rightshoulder;
    private final ModelPart spikerow11;
    private final ModelPart spikerow110;
    private final ModelPart spikerow111;
    private final ModelPart spikerow112;
    private final ModelPart spikerow113;
    private final ModelPart spikerow114;
    private final ModelPart spikerow115;
    private final ModelPart spikerow116;
    private final ModelPart spikerow12;
    private final ModelPart spikerow13;
    private final ModelPart spikerow14;
    private final ModelPart spikerow15;
    private final ModelPart spikerow16;
    private final ModelPart spikerow17;
    private final ModelPart spikerow18;
    private final ModelPart spikerow19;
    private final ModelPart spikerow21;
    private final ModelPart spikerow210;
    private final ModelPart spikerow211;
    private final ModelPart spikerow212;
    private final ModelPart spikerow22;
    private final ModelPart spikerow23;
    private final ModelPart spikerow24;
    private final ModelPart spikerow25;
    private final ModelPart spikerow26;
    private final ModelPart spikerow27;
    private final ModelPart spikerow28;
    private final ModelPart spikerow29;
    private final ModelPart spikerow31;
    private final ModelPart spikerow32;
    private final ModelPart spikerow33;
    private final ModelPart spikerow34;
    private final ModelPart spikerow35;
    private final ModelPart spikerow36;
    private final ModelPart spikerow37;
    private final ModelPart spikerow38;
    private final ModelPart spikerow41;
    private final ModelPart spikerow42;
    private final ModelPart spikerow43;
    private final ModelPart spikerow44;
    private final ModelPart tbase1;
    private final ModelPart tbase2;
    private final ModelPart tbase3;
    private final ModelPart tbase4;
    private final ModelPart tbase5;
    private final ModelPart tentacle1;
    private final ModelPart tentacle2;
    private final ModelPart tentacle3;
    private final ModelPart tentacle4;
    private final ModelPart tentacle5;

    public SacthothModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.core = root.getChild("core");
        this.head = root.getChild("head");
        this.leftarm1 = root.getChild("leftarm1");
        this.leftarm2 = root.getChild("leftarm1").getChild("leftarm2");
        this.leftleg = root.getChild("leftleg");
        this.leftshoulder = root.getChild("leftshoulder");
        this.rightarm1 = root.getChild("rightarm1");
        this.rightarm2 = root.getChild("rightarm1").getChild("rightarm2");
        this.rightleg = root.getChild("rightleg");
        this.rightshoulder = root.getChild("rightshoulder");
        this.spikerow11 = root.getChild("head").getChild("spikerow11");
        this.spikerow110 = root.getChild("head").getChild("spikerow110");
        this.spikerow111 = root.getChild("head").getChild("spikerow111");
        this.spikerow112 = root.getChild("head").getChild("spikerow112");
        this.spikerow113 = root.getChild("head").getChild("spikerow113");
        this.spikerow114 = root.getChild("head").getChild("spikerow114");
        this.spikerow115 = root.getChild("head").getChild("spikerow115");
        this.spikerow116 = root.getChild("head").getChild("spikerow116");
        this.spikerow12 = root.getChild("head").getChild("spikerow12");
        this.spikerow13 = root.getChild("head").getChild("spikerow13");
        this.spikerow14 = root.getChild("head").getChild("spikerow14");
        this.spikerow15 = root.getChild("head").getChild("spikerow15");
        this.spikerow16 = root.getChild("head").getChild("spikerow16");
        this.spikerow17 = root.getChild("head").getChild("spikerow17");
        this.spikerow18 = root.getChild("head").getChild("spikerow18");
        this.spikerow19 = root.getChild("head").getChild("spikerow19");
        this.spikerow21 = root.getChild("head").getChild("spikerow21");
        this.spikerow210 = root.getChild("head").getChild("spikerow210");
        this.spikerow211 = root.getChild("head").getChild("spikerow211");
        this.spikerow212 = root.getChild("head").getChild("spikerow212");
        this.spikerow22 = root.getChild("head").getChild("spikerow22");
        this.spikerow23 = root.getChild("head").getChild("spikerow23");
        this.spikerow24 = root.getChild("head").getChild("spikerow24");
        this.spikerow25 = root.getChild("head").getChild("spikerow25");
        this.spikerow26 = root.getChild("head").getChild("spikerow26");
        this.spikerow27 = root.getChild("head").getChild("spikerow27");
        this.spikerow28 = root.getChild("head").getChild("spikerow28");
        this.spikerow29 = root.getChild("head").getChild("spikerow29");
        this.spikerow31 = root.getChild("head").getChild("spikerow31");
        this.spikerow32 = root.getChild("head").getChild("spikerow32");
        this.spikerow33 = root.getChild("head").getChild("spikerow33");
        this.spikerow34 = root.getChild("head").getChild("spikerow34");
        this.spikerow35 = root.getChild("head").getChild("spikerow35");
        this.spikerow36 = root.getChild("head").getChild("spikerow36");
        this.spikerow37 = root.getChild("head").getChild("spikerow37");
        this.spikerow38 = root.getChild("head").getChild("spikerow38");
        this.spikerow41 = root.getChild("head").getChild("spikerow41");
        this.spikerow42 = root.getChild("head").getChild("spikerow42");
        this.spikerow43 = root.getChild("head").getChild("spikerow43");
        this.spikerow44 = root.getChild("head").getChild("spikerow44");
        this.tbase1 = root.getChild("head").getChild("tbase1");
        this.tbase2 = root.getChild("head").getChild("tbase2");
        this.tbase3 = root.getChild("head").getChild("tbase3");
        this.tbase4 = root.getChild("head").getChild("tbase4");
        this.tbase5 = root.getChild("head").getChild("tbase5");
        this.tentacle1 = root.getChild("head").getChild("tbase1").getChild("tentacle1");
        this.tentacle2 = root.getChild("head").getChild("tbase2").getChild("tentacle2");
        this.tentacle3 = root.getChild("head").getChild("tbase3").getChild("tentacle3");
        this.tentacle4 = root.getChild("head").getChild("tbase4").getChild("tentacle4");
        this.tentacle5 = root.getChild("head").getChild("tbase5").getChild("tentacle5");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-4.5F, -10F, -4.5F, 9F, 10F, 9F),
                PartPose.offset(0F, -22F, 0F));
        PartDefinition spikerow11 = head.addOrReplaceChild("spikerow11",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-4.5F, -12F, -4.5F));
        PartDefinition spikerow110 = head.addOrReplaceChild("spikerow110",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(1.5F, -12F, 3.5F));
        PartDefinition spikerow111 = head.addOrReplaceChild("spikerow111",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-0.5F, -12F, 3.5F));
        PartDefinition spikerow112 = head.addOrReplaceChild("spikerow112",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-2.5F, -12F, 3.5F));
        PartDefinition spikerow113 = head.addOrReplaceChild("spikerow113",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-4.5F, -12F, 3.5F));
        PartDefinition spikerow114 = head.addOrReplaceChild("spikerow114",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-4.5F, -12F, 1.5F));
        PartDefinition spikerow115 = head.addOrReplaceChild("spikerow115",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-4.5F, -12F, -0.5F));
        PartDefinition spikerow116 = head.addOrReplaceChild("spikerow116",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-4.5F, -12F, -2.5F));
        PartDefinition spikerow12 = head.addOrReplaceChild("spikerow12",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-2.5F, -12F, -4.5F));
        PartDefinition spikerow13 = head.addOrReplaceChild("spikerow13",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-0.5F, -12F, -4.5F));
        PartDefinition spikerow14 = head.addOrReplaceChild("spikerow14",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(1.5F, -12F, -4.5F));
        PartDefinition spikerow15 = head.addOrReplaceChild("spikerow15",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(3.5F, -12F, -4.5F));
        PartDefinition spikerow16 = head.addOrReplaceChild("spikerow16",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(3.5F, -12F, -2.5F));
        PartDefinition spikerow17 = head.addOrReplaceChild("spikerow17",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(3.5F, -12F, -0.5F));
        PartDefinition spikerow18 = head.addOrReplaceChild("spikerow18",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(3.5F, -12F, 1.5F));
        PartDefinition spikerow19 = head.addOrReplaceChild("spikerow19",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(3.5F, -12F, 3.5F));
        PartDefinition spikerow21 = head.addOrReplaceChild("spikerow21",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 3F, 1F),
                PartPose.offset(-3.5F, -13F, -3.5F));
        PartDefinition spikerow210 = head.addOrReplaceChild("spikerow210",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 3F, 1F),
                PartPose.offset(-3.5F, -13F, 2.5F));
        PartDefinition spikerow211 = head.addOrReplaceChild("spikerow211",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 3F, 1F),
                PartPose.offset(-3.5F, -13F, 0.5F));
        PartDefinition spikerow212 = head.addOrReplaceChild("spikerow212",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 3F, 1F),
                PartPose.offset(-3.5F, -13F, -1.5F));
        PartDefinition spikerow22 = head.addOrReplaceChild("spikerow22",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 3F, 1F),
                PartPose.offset(-1.5F, -13F, -3.5F));
        PartDefinition spikerow23 = head.addOrReplaceChild("spikerow23",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 3F, 1F),
                PartPose.offset(0.5F, -13F, -3.5F));
        PartDefinition spikerow24 = head.addOrReplaceChild("spikerow24",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 3F, 1F),
                PartPose.offset(2.5F, -13F, -3.5F));
        PartDefinition spikerow25 = head.addOrReplaceChild("spikerow25",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 3F, 1F),
                PartPose.offset(2.5F, -13F, -1.5F));
        PartDefinition spikerow26 = head.addOrReplaceChild("spikerow26",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 3F, 1F),
                PartPose.offset(2.5F, -13F, 0.5F));
        PartDefinition spikerow27 = head.addOrReplaceChild("spikerow27",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 3F, 1F),
                PartPose.offset(2.5F, -13F, 2.5F));
        PartDefinition spikerow28 = head.addOrReplaceChild("spikerow28",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 3F, 1F),
                PartPose.offset(0.5F, -13F, 2.5F));
        PartDefinition spikerow29 = head.addOrReplaceChild("spikerow29",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 3F, 1F),
                PartPose.offset(-1.5F, -13F, 2.5F));
        PartDefinition spikerow31 = head.addOrReplaceChild("spikerow31",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 4F, 1F),
                PartPose.offset(-2.5F, -14F, -2.5F));
        PartDefinition spikerow32 = head.addOrReplaceChild("spikerow32",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 4F, 1F),
                PartPose.offset(-0.5F, -14F, -2.5F));
        PartDefinition spikerow33 = head.addOrReplaceChild("spikerow33",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 4F, 1F),
                PartPose.offset(1.5F, -14F, -2.5F));
        PartDefinition spikerow34 = head.addOrReplaceChild("spikerow34",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 4F, 1F),
                PartPose.offset(1.5F, -14F, -0.5F));
        PartDefinition spikerow35 = head.addOrReplaceChild("spikerow35",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 4F, 1F),
                PartPose.offset(1.5F, -14F, 1.5F));
        PartDefinition spikerow36 = head.addOrReplaceChild("spikerow36",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 4F, 1F),
                PartPose.offset(-0.5F, -14F, 1.5F));
        PartDefinition spikerow37 = head.addOrReplaceChild("spikerow37",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 4F, 1F),
                PartPose.offset(-2.5F, -14F, 1.5F));
        PartDefinition spikerow38 = head.addOrReplaceChild("spikerow38",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 4F, 1F),
                PartPose.offset(-2.5F, -14F, -0.5F));
        PartDefinition spikerow41 = head.addOrReplaceChild("spikerow41",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 5F, 1F),
                PartPose.offset(-1.5F, -15F, -1.5F));
        PartDefinition spikerow42 = head.addOrReplaceChild("spikerow42",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 5F, 1F),
                PartPose.offset(0.5F, -15F, -1.5F));
        PartDefinition spikerow43 = head.addOrReplaceChild("spikerow43",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 4F, 1F),
                PartPose.offset(-1.5F, -15F, 0.5F));
        PartDefinition spikerow44 = head.addOrReplaceChild("spikerow44",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 1F, 4F, 1F),
                PartPose.offset(0.5F, -15F, 0.5F));
        PartDefinition tbase1 = head.addOrReplaceChild("tbase1",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(-4.5F, -1F, -5.5F));
        PartDefinition tentacle1 = tbase1.addOrReplaceChild("tentacle1",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(0F, 0F, 0F, 1F, 5F, 1F),
                PartPose.offset(0F, 0F, -1F));
        PartDefinition tbase2 = head.addOrReplaceChild("tbase2",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(-2.5F, -1F, -5.5F));
        PartDefinition tentacle2 = tbase2.addOrReplaceChild("tentacle2",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(0F, 0F, 0F, 1F, 5F, 1F),
                PartPose.offset(0F, 0F, -1F));
        PartDefinition tbase3 = head.addOrReplaceChild("tbase3",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(-0.5F, -1F, -5.5F));
        PartDefinition tentacle3 = tbase3.addOrReplaceChild("tentacle3",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(0F, 0F, 0F, 1F, 5F, 1F),
                PartPose.offset(0F, 0F, -1F));
        PartDefinition tbase4 = head.addOrReplaceChild("tbase4",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(1.5F, -1F, -5.5F));
        PartDefinition tentacle4 = tbase4.addOrReplaceChild("tentacle4",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(0F, 0F, 0F, 1F, 5F, 1F),
                PartPose.offset(0F, 0F, -1F));
        PartDefinition tbase5 = head.addOrReplaceChild("tbase5",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(3.5F, -1F, -5.5F));
        PartDefinition tentacle5 = tbase5.addOrReplaceChild("tentacle5",
                CubeListBuilder.create().texOffs(30, 0).mirror().addBox(0F, 0F, 0F, 1F, 5F, 1F),
                PartPose.offset(0F, 0F, -1F));
        PartDefinition leftshoulder = root.addOrReplaceChild("leftshoulder",
                CubeListBuilder.create().texOffs(72, 0).mirror().addBox(0F, 0F, 0F, 8F, 5F, 7F),
                PartPose.offset(5.5F, -22F, -3.5F));
        PartDefinition leftarm1 = root.addOrReplaceChild("leftarm1",
                CubeListBuilder.create().texOffs(72, 12).mirror().addBox(-5F, -1F, -2.5F, 5F, 12F, 5F),
                PartPose.offset(-6.5F, -19F, 0F));
        PartDefinition leftarm2 = leftarm1.addOrReplaceChild("leftarm2",
                CubeListBuilder.create().texOffs(72, 12).mirror().addBox(-5F, 8F, 3F, 5F, 12F, 5F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rightshoulder = root.addOrReplaceChild("rightshoulder",
                CubeListBuilder.create().texOffs(72, 0).mirror().addBox(-8F, 0F, 0F, 8F, 5F, 7F),
                PartPose.offset(-5.5F, -22F, -3.5F));
        PartDefinition rightarm1 = root.addOrReplaceChild("rightarm1",
                CubeListBuilder.create().texOffs(72, 12).mirror().addBox(-0.5F, -1F, -2.5F, 5F, 12F, 5F),
                PartPose.offset(7F, -19F, 0F));
        PartDefinition rightarm2 = rightarm1.addOrReplaceChild("rightarm2",
                CubeListBuilder.create().texOffs(72, 12).mirror().addBox(-0.5F, 8F, 3F, 5F, 12F, 5F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(36, 0).mirror().addBox(0F, 0F, 0F, 11F, 24F, 7F),
                PartPose.offset(-5.5F, -22F, -3.5F));
        PartDefinition core = root.addOrReplaceChild("core",
                CubeListBuilder.create().texOffs(0, 20).mirror().addBox(0F, 0F, 0F, 5F, 5F, 1F),
                PartPose.offset(-2.5F, -15F, -4.5F));
        PartDefinition leftleg = root.addOrReplaceChild("leftleg",
                CubeListBuilder.create().texOffs(102, 0).mirror().addBox(-2.5F, 0F, -3.5F, 5F, 22F, 7F),
                PartPose.offset(-3F, 2F, 0F));
        PartDefinition rightleg = root.addOrReplaceChild("rightleg",
                CubeListBuilder.create().texOffs(102, 0).mirror().addBox(-2.5F, 0F, -3.5F, 5F, 22F, 7F),
                PartPose.offset(3F, 2F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    this.head.yRot = netHeadYaw / (180F / (float)Math.PI);
    this.head.xRot = headPitch / (180F / (float)Math.PI);
    tentacle1.x = tentacle1.y = tentacle1.z = 0.0F;
    float f6 = 0.01F * (entity.getId() % 10);
    this.tentacle1.xRot = Mth.sin(ageInTicks * f6) * 4.5F * (float)Math.PI / 180.0F;
    this.tentacle1.yRot = 0.0F;
    this.tentacle1.zRot = Mth.cos(ageInTicks * f6) * 2.5F * (float)Math.PI / 180.0F;
    float f7 = 0.02F * (entity.getId() % 10);
    tentacle2.x = tentacle2.y = tentacle2.z = 0.0F;
    this.tentacle2.xRot = Mth.sin(ageInTicks * f7) * 4.5F * (float)Math.PI / 180.0F;
    this.tentacle2.yRot = 0.0F;
    this.tentacle2.zRot = Mth.cos(ageInTicks * f7) * 2.5F * (float)Math.PI / 180.0F;
    float f8 = 0.03F * (entity.getId() % 10);
    tentacle3.x = tentacle3.y = tentacle3.z = 0.0F;
    this.tentacle3.xRot = Mth.sin(ageInTicks * f8) * 4.5F * (float)Math.PI / 180.0F;
    this.tentacle3.yRot = 0.0F;
    this.tentacle3.zRot = Mth.cos(ageInTicks * f8) * 2.5F * (float)Math.PI / 180.0F;
    float f9 = 0.04F * (entity.getId() % 10);
    tentacle4.x = tentacle4.y = tentacle4.z = 0.0F;
    this.tentacle4.xRot = Mth.sin(ageInTicks * f9) * 4.5F * (float)Math.PI / 180.0F;
    this.tentacle4.yRot = 0.0F;
    this.tentacle4.zRot = Mth.cos(ageInTicks * f9) * 2.5F * (float)Math.PI / 180.0F;
    float f10 = 0.04F * (entity.getId() % 10);
    tentacle5.x = tentacle5.y = tentacle5.z = 0.0F;
    this.tentacle5.xRot = Mth.sin(ageInTicks * f10) * 4.5F * (float)Math.PI / 180.0F;
    this.tentacle5.yRot = 0.0F;
    this.tentacle5.zRot = Mth.cos(ageInTicks * f10) * 2.5F * (float)Math.PI / 180.0F;
    this.rightarm1.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.leftarm1.xRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.rightarm1.zRot = 0.0F;
    this.leftarm1.zRot = 0.0F;
    this.rightleg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.rightleg.yRot = 0.0F;
    this.leftleg.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
    this.leftleg.yRot = 0.0F;
    this.leftarm1.xRot = this.leftarm1.xRot * 0.5F - (float)Math.PI / 10F;
    this.leftarm1.yRot = 0.0F;
    this.rightarm1.yRot = 0.0F;
    this.body.yRot = 0.0F;
    if (entity.isPassenger())
    {
    this.rightarm1.xRot += -((float)Math.PI / 5F);
    this.leftarm1.xRot += -((float)Math.PI / 5F);
    this.leftleg.xRot = -((float)Math.PI * 2F / 5F);
    this.rightleg.xRot = -((float)Math.PI * 2F / 5F);
    this.leftleg.yRot = (float)Math.PI / 10F;
    this.rightleg.yRot = -((float)Math.PI / 10F);
    }
    if (this.attackTime > 0.0F)
    {
    float f11 = this.attackTime;
    this.body.yRot = Mth.sin(Mth.sqrt(limbSwingAmount) * ((float)Math.PI * 2F)) * 0.2F;
    this.rightarm1.yRot += this.body.yRot;
    this.leftarm1.yRot += this.body.yRot;
    this.leftarm1.xRot += this.body.yRot;
    f11 = 1.0F - this.attackTime;
    f11 = f11 * f11;
    f11 = f11 * f11;
    f11 = 1.0F - f11;
    float f12 = Mth.sin(f11 * (float)Math.PI);
    float f13 = Mth.sin(this.attackTime * (float)Math.PI) * -(this.head.xRot - 0.7F) * 0.75F;
    this.leftarm1.xRot = (float)(this.leftarm1.xRot - (f12 * 1.2D + f13));
    this.leftarm1.yRot += this.body.yRot * 2.0F;
    this.leftarm1.zRot += Mth.sin(this.attackTime * (float)Math.PI) * -0.4F;
    }
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
