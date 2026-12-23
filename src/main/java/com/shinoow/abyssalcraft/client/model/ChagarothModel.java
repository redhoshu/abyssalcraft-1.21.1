package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.common.entity.boss.EntityChagaroth;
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
 * ChagarothModel：由 1.12 模型 ModelChagaroth.java 自动转换（128x64 贴图）。
 */
public class ChagarothModel<T extends Entity> extends EntityModel<T> {

    private final ModelPart root;
// ---- fields ----
    private final ModelPart body;
    private final ModelPart frontspike1;
    private final ModelPart frontspike2;
    private final ModelPart frontspike3;
    private final ModelPart frontspike4;
    private final ModelPart frontspike5;
    private final ModelPart lackspike4;
    private final ModelPart lbackspike1;
    private final ModelPart lbackspike2;
    private final ModelPart lbackspike3;
    private final ModelPart lbtooth1;
    private final ModelPart lbtooth2;
    private final ModelPart lbtooth3;
    private final ModelPart lbtooth4;
    private final ModelPart lbtooth5;
    private final ModelPart lefteye1;
    private final ModelPart lefteye2;
    private final ModelPart lefthead;
    private final ModelPart leftjaw;
    private final ModelPart leftneck;
    private final ModelPart leftupperjaw;
    private final ModelPart leftwall;
    private final ModelPart lstooth1;
    private final ModelPart lstooth2;
    private final ModelPart lstooth3;
    private final ModelPart lstooth4;
    private final ModelPart mbackspike1;
    private final ModelPart mbackspike2;
    private final ModelPart mbackspike3;
    private final ModelPart mbackspike4;
    private final ModelPart mbtooth1;
    private final ModelPart mbtooth2;
    private final ModelPart mbtooth3;
    private final ModelPart mbtooth4;
    private final ModelPart mbtooth5;
    private final ModelPart middleeye1;
    private final ModelPart middleeye2;
    private final ModelPart middlehead;
    private final ModelPart middlejaw;
    private final ModelPart middleneck;
    private final ModelPart middleupperjaw;
    private final ModelPart middlewall;
    private final ModelPart mstooth1;
    private final ModelPart mstooth2;
    private final ModelPart mstooth3;
    private final ModelPart mstooth4;
    private final ModelPart rbackspike1;
    private final ModelPart rbackspike2;
    private final ModelPart rbackspike3;
    private final ModelPart rbackspike4;
    private final ModelPart rbtooth1;
    private final ModelPart rbtooth2;
    private final ModelPart rbtooth3;
    private final ModelPart rbtooth4;
    private final ModelPart rbtooth5;
    private final ModelPart righteye1;
    private final ModelPart righteye2;
    private final ModelPart righthead;
    private final ModelPart rightjaw;
    private final ModelPart rightneck;
    private final ModelPart rightupperjaw;
    private final ModelPart rightwall;
    private final ModelPart rstooth1;
    private final ModelPart rstooth2;
    private final ModelPart rstooth3;
    private final ModelPart rstooth4;
    private final ModelPart tentacle1;
    private final ModelPart tentacle10;
    private final ModelPart tentacle11;
    private final ModelPart tentacle12;
    private final ModelPart tentacle13;
    private final ModelPart tentacle14;
    private final ModelPart tentacle15;
    private final ModelPart tentacle16;
    private final ModelPart tentacle17;
    private final ModelPart tentacle18;
    private final ModelPart tentacle19;
    private final ModelPart tentacle2;
    private final ModelPart tentacle20;
    private final ModelPart tentacle2base;
    private final ModelPart tentacle3;
    private final ModelPart tentacle4;
    private final ModelPart tentacle5;
    private final ModelPart tentacle6;
    private final ModelPart tentacle7;
    private final ModelPart tentacle8;
    private final ModelPart tentacle9;
    private final ModelPart tlib1;
    private final ModelPart tlib12;
    private final ModelPart tlib2;
    private final ModelPart tlib22;
    private final ModelPart tspike1;
    private final ModelPart tspike12;
    private final ModelPart tspike2;
    private final ModelPart tspike22;
    private final ModelPart tspike3;
    private final ModelPart tspike32;
    private final ModelPart tspike4;
    private final ModelPart tspike42;
    private final ModelPart walltentacle1;
    private final ModelPart walltentacle2;
    private final ModelPart walltentacle3;
    private final ModelPart walltentacle4;
    private final ModelPart walltentacle5;
    private final ModelPart walltentacle6;
    private final ModelPart walltentacle7;
    private final ModelPart walltentacle8;

    public ChagarothModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.frontspike1 = root.getChild("frontspike1");
        this.frontspike2 = root.getChild("frontspike2");
        this.frontspike3 = root.getChild("frontspike3");
        this.frontspike4 = root.getChild("frontspike4");
        this.frontspike5 = root.getChild("frontspike5");
        this.lackspike4 = root.getChild("lefthead").getChild("lackspike4");
        this.lbackspike1 = root.getChild("lefthead").getChild("lbackspike1");
        this.lbackspike2 = root.getChild("lefthead").getChild("lbackspike2");
        this.lbackspike3 = root.getChild("lefthead").getChild("lbackspike3");
        this.lbtooth1 = root.getChild("lefthead").getChild("leftupperjaw").getChild("lbtooth1");
        this.lbtooth2 = root.getChild("lefthead").getChild("leftupperjaw").getChild("lbtooth2");
        this.lbtooth3 = root.getChild("lefthead").getChild("leftupperjaw").getChild("lbtooth3");
        this.lbtooth4 = root.getChild("lefthead").getChild("leftupperjaw").getChild("lbtooth4");
        this.lbtooth5 = root.getChild("lefthead").getChild("leftupperjaw").getChild("lbtooth5");
        this.lefteye1 = root.getChild("lefthead").getChild("lefteye1");
        this.lefteye2 = root.getChild("lefthead").getChild("lefteye2");
        this.lefthead = root.getChild("lefthead");
        this.leftjaw = root.getChild("lefthead").getChild("leftjaw");
        this.leftneck = root.getChild("leftneck");
        this.leftupperjaw = root.getChild("lefthead").getChild("leftupperjaw");
        this.leftwall = root.getChild("leftwall");
        this.lstooth1 = root.getChild("lefthead").getChild("leftjaw").getChild("lstooth1");
        this.lstooth2 = root.getChild("lefthead").getChild("leftjaw").getChild("lstooth2");
        this.lstooth3 = root.getChild("lefthead").getChild("leftjaw").getChild("lstooth3");
        this.lstooth4 = root.getChild("lefthead").getChild("leftjaw").getChild("lstooth4");
        this.mbackspike1 = root.getChild("middlehead").getChild("mbackspike1");
        this.mbackspike2 = root.getChild("middlehead").getChild("mbackspike2");
        this.mbackspike3 = root.getChild("middlehead").getChild("mbackspike3");
        this.mbackspike4 = root.getChild("middlehead").getChild("mbackspike4");
        this.mbtooth1 = root.getChild("middlehead").getChild("middleupperjaw").getChild("mbtooth1");
        this.mbtooth2 = root.getChild("middlehead").getChild("middleupperjaw").getChild("mbtooth2");
        this.mbtooth3 = root.getChild("middlehead").getChild("middleupperjaw").getChild("mbtooth3");
        this.mbtooth4 = root.getChild("middlehead").getChild("middleupperjaw").getChild("mbtooth4");
        this.mbtooth5 = root.getChild("middlehead").getChild("middleupperjaw").getChild("mbtooth5");
        this.middleeye1 = root.getChild("middlehead").getChild("middleeye1");
        this.middleeye2 = root.getChild("middlehead").getChild("middleeye2");
        this.middlehead = root.getChild("middlehead");
        this.middlejaw = root.getChild("middlehead").getChild("middlejaw");
        this.middleneck = root.getChild("middleneck");
        this.middleupperjaw = root.getChild("middlehead").getChild("middleupperjaw");
        this.middlewall = root.getChild("middlewall");
        this.mstooth1 = root.getChild("middlehead").getChild("middlejaw").getChild("mstooth1");
        this.mstooth2 = root.getChild("middlehead").getChild("middlejaw").getChild("mstooth2");
        this.mstooth3 = root.getChild("middlehead").getChild("middlejaw").getChild("mstooth3");
        this.mstooth4 = root.getChild("middlehead").getChild("middlejaw").getChild("mstooth4");
        this.rbackspike1 = root.getChild("righthead").getChild("rbackspike1");
        this.rbackspike2 = root.getChild("righthead").getChild("rbackspike2");
        this.rbackspike3 = root.getChild("righthead").getChild("rbackspike3");
        this.rbackspike4 = root.getChild("righthead").getChild("rbackspike4");
        this.rbtooth1 = root.getChild("righthead").getChild("rightupperjaw").getChild("rbtooth1");
        this.rbtooth2 = root.getChild("righthead").getChild("rightupperjaw").getChild("rbtooth2");
        this.rbtooth3 = root.getChild("righthead").getChild("rightupperjaw").getChild("rbtooth3");
        this.rbtooth4 = root.getChild("righthead").getChild("rightupperjaw").getChild("rbtooth4");
        this.rbtooth5 = root.getChild("righthead").getChild("rightupperjaw").getChild("rbtooth5");
        this.righteye1 = root.getChild("righthead").getChild("righteye1");
        this.righteye2 = root.getChild("righthead").getChild("righteye2");
        this.righthead = root.getChild("righthead");
        this.rightjaw = root.getChild("righthead").getChild("rightjaw");
        this.rightneck = root.getChild("rightneck");
        this.rightupperjaw = root.getChild("righthead").getChild("rightupperjaw");
        this.rightwall = root.getChild("rightwall");
        this.rstooth1 = root.getChild("righthead").getChild("rightjaw").getChild("rstooth1");
        this.rstooth2 = root.getChild("righthead").getChild("rightjaw").getChild("rstooth2");
        this.rstooth3 = root.getChild("righthead").getChild("rightjaw").getChild("rstooth3");
        this.rstooth4 = root.getChild("righthead").getChild("rightjaw").getChild("rstooth4");
        this.tentacle1 = root.getChild("tentacle1");
        this.tentacle10 = root.getChild("tentacle10");
        this.tentacle11 = root.getChild("tentacle11");
        this.tentacle12 = root.getChild("tentacle12");
        this.tentacle13 = root.getChild("tentacle13");
        this.tentacle14 = root.getChild("tentacle14");
        this.tentacle15 = root.getChild("tentacle15");
        this.tentacle16 = root.getChild("tentacle16");
        this.tentacle17 = root.getChild("tentacle17");
        this.tentacle18 = root.getChild("tentacle18");
        this.tentacle19 = root.getChild("tentacle19");
        this.tentacle2 = root.getChild("tentacle2");
        this.tentacle20 = root.getChild("tentacle20");
        this.tentacle2base = root.getChild("tentacle2base");
        this.tentacle3 = root.getChild("tentacle3");
        this.tentacle4 = root.getChild("tentacle4");
        this.tentacle5 = root.getChild("tentacle5");
        this.tentacle6 = root.getChild("tentacle6");
        this.tentacle7 = root.getChild("tentacle7");
        this.tentacle8 = root.getChild("tentacle8");
        this.tentacle9 = root.getChild("tentacle9");
        this.tlib1 = root.getChild("tlib1");
        this.tlib12 = root.getChild("tlib12");
        this.tlib2 = root.getChild("tlib2");
        this.tlib22 = root.getChild("tlib22");
        this.tspike1 = root.getChild("tspike1");
        this.tspike12 = root.getChild("tspike12");
        this.tspike2 = root.getChild("tspike2");
        this.tspike22 = root.getChild("tspike22");
        this.tspike3 = root.getChild("tspike3");
        this.tspike32 = root.getChild("tspike32");
        this.tspike4 = root.getChild("tspike4");
        this.tspike42 = root.getChild("tspike42");
        this.walltentacle1 = root.getChild("walltentacle1");
        this.walltentacle2 = root.getChild("walltentacle2");
        this.walltentacle3 = root.getChild("walltentacle3");
        this.walltentacle4 = root.getChild("walltentacle4");
        this.walltentacle5 = root.getChild("walltentacle5");
        this.walltentacle6 = root.getChild("walltentacle6");
        this.walltentacle7 = root.getChild("walltentacle7");
        this.walltentacle8 = root.getChild("walltentacle8");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition frontspike1 = root.addOrReplaceChild("frontspike1",
                CubeListBuilder.create().texOffs(30, 50).mirror().addBox(0F, -4F, 0F, 1F, 5F, 1F),
                PartPose.offset(-10F, 10F, -9F));
        PartDefinition frontspike2 = root.addOrReplaceChild("frontspike2",
                CubeListBuilder.create().texOffs(30, 50).mirror().addBox(0F, -4F, 0F, 1F, 5F, 1F),
                PartPose.offset(-4F, 10F, -9F));
        PartDefinition frontspike3 = root.addOrReplaceChild("frontspike3",
                CubeListBuilder.create().texOffs(30, 50).mirror().addBox(0F, -4F, 0F, 1F, 5F, 1F),
                PartPose.offset(2F, 10F, -9F));
        PartDefinition frontspike4 = root.addOrReplaceChild("frontspike4",
                CubeListBuilder.create().texOffs(30, 50).mirror().addBox(0F, -4F, 0F, 1F, 5F, 1F),
                PartPose.offset(8F, 10F, -9F));
        PartDefinition frontspike5 = root.addOrReplaceChild("frontspike5",
                CubeListBuilder.create().texOffs(30, 50).mirror().addBox(0F, -4F, 0F, 1F, 5F, 1F),
                PartPose.offset(14F, 10F, -9F));
        PartDefinition leftneck = root.addOrReplaceChild("leftneck",
                CubeListBuilder.create().texOffs(34, 0).mirror().addBox(-1F, -16F, -2F, 3F, 16F, 3F),
                PartPose.offset(-7F, 10F, -1F));
        PartDefinition middleneck = root.addOrReplaceChild("middleneck",
                CubeListBuilder.create().texOffs(34, 0).mirror().addBox(-1F, -16F, -2F, 3F, 16F, 3F),
                PartPose.offset(2F, 10F, -1F));
        PartDefinition rightneck = root.addOrReplaceChild("rightneck",
                CubeListBuilder.create().texOffs(34, 0).mirror().addBox(-1F, -16F, -2F, 3F, 16F, 3F),
                PartPose.offset(10F, 10F, -1F));
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(38, 30).mirror().addBox(0F, 0F, 0F, 25F, 14F, 20F),
                PartPose.offset(-10F, 10F, -9F));
        PartDefinition tentacle2base = root.addOrReplaceChild("tentacle2base",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 9F, 3F, 3F),
                PartPose.offset(15F, 12F, -8F));
        PartDefinition tentacle1 = root.addOrReplaceChild("tentacle1",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -10F, -1.5F, 3F, 10F, 3F),
                PartPose.offset(-2F, 10F, 9F));
        PartDefinition tentacle2 = root.addOrReplaceChild("tentacle2",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -9F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(-2F, 1F, 9F));
        PartDefinition tentacle3 = root.addOrReplaceChild("tentacle3",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -8F, -1.5F, 3F, 8F, 3F),
                PartPose.offset(-2F, -6F, 5F));
        PartDefinition tentacle4 = root.addOrReplaceChild("tentacle4",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, -1.5F, -1.5F, 9F, 3F, 3F),
                PartPose.offset(-1F, 1F, 9F));
        PartDefinition tentacle5 = root.addOrReplaceChild("tentacle5",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -1.5F, 0F, 3F, 3F, 10F),
                PartPose.offset(-2F, -12F, 7F));
        PartDefinition tentacle6 = root.addOrReplaceChild("tentacle6",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -8.5F, -1.5F, 3F, 9F, 3F),
                PartPose.offset(-17.5F, 16F, -4F));
        PartDefinition tentacle7 = root.addOrReplaceChild("tentacle7",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, -1.5F, -1.5F, 10F, 3F, 3F),
                PartPose.offset(27F, 5F, 3F));
        PartDefinition tentacle8 = root.addOrReplaceChild("tentacle8",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, -2.5F, -2.5F, 13F, 5F, 5F),
                PartPose.offset(17F, 6F, 4F));
        PartDefinition tentacle9 = root.addOrReplaceChild("tentacle9",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 3F, 12F, 3F),
                PartPose.offset(8F, 23F, -4F));
        PartDefinition tentacle10 = root.addOrReplaceChild("tentacle10",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-9F, -1.5F, -1.5F, 9F, 3F, 3F),
                PartPose.offset(-10F, 17F, -4F));
        PartDefinition tentacle11 = root.addOrReplaceChild("tentacle11",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -1.5F, -11F, 3F, 3F, 11F),
                PartPose.offset(-6F, 19F, -7F));
        PartDefinition tentacle12 = root.addOrReplaceChild("tentacle12",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-2.5F, -10F, -2.5F, 5F, 10F, 5F),
                PartPose.offset(16F, 8F, 4F));
        PartDefinition tentacle13 = root.addOrReplaceChild("tentacle13",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-2.5F, -13F, -2.5F, 5F, 8F, 5F),
                PartPose.offset(10F, 18F, 5F));
        PartDefinition tentacle14 = root.addOrReplaceChild("tentacle14",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -11F, -1.5F, 3F, 11F, 3F),
                PartPose.offset(17F, 0F, 5F));
        PartDefinition tentacle15 = root.addOrReplaceChild("tentacle15",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -1.5F, -8F, 3F, 3F, 8F),
                PartPose.offset(25F, -5F, 7F));
        PartDefinition tentacle16 = root.addOrReplaceChild("tentacle16",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 3F, 10F, 3F),
                PartPose.offset(0F, 22F, -6F));
        PartDefinition tentacle17 = root.addOrReplaceChild("tentacle17",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 3F, 10F, 3F),
                PartPose.offset(5F, 24F, 4F));
        PartDefinition tentacle18 = root.addOrReplaceChild("tentacle18",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 5F, 15F, 5F),
                PartPose.offset(-8F, 21F, 1F));
        PartDefinition tentacle19 = root.addOrReplaceChild("tentacle19",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-12F, -1.5F, -1.5F, 12F, 3F, 3F),
                PartPose.offset(-20F, 17F, 3F));
        PartDefinition tentacle20 = root.addOrReplaceChild("tentacle20",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-8F, 0F, 0F, 13F, 5F, 5F),
                PartPose.offset(-15F, 15F, 0F));
        PartDefinition tlib12 = root.addOrReplaceChild("tlib12",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1F, -1F, -8F, 3F, 3F, 8F),
                PartPose.offset(22F, 13F, -8F));
        PartDefinition tlib22 = root.addOrReplaceChild("tlib22",
                CubeListBuilder.create().texOffs(30, 20).mirror().addBox(-1F, -5F, -1F, 3F, 5F, 3F),
                PartPose.offset(22F, 14F, -15.5F));
        PartDefinition tspike12 = root.addOrReplaceChild("tspike12",
                CubeListBuilder.create().texOffs(25, 25).mirror().addBox(0F, -2F, 0F, 1F, 2F, 1F),
                PartPose.offset(23F, 10F, -19F));
        PartDefinition tspike22 = root.addOrReplaceChild("tspike22",
                CubeListBuilder.create().texOffs(25, 25).mirror().addBox(-1F, -2F, 0F, 1F, 2F, 1F),
                PartPose.offset(22F, 10F, -19F));
        PartDefinition tspike32 = root.addOrReplaceChild("tspike32",
                CubeListBuilder.create().texOffs(25, 25).mirror().addBox(0F, -2F, 0F, 1F, 2F, 1F),
                PartPose.offset(23F, 11.5F, -19F));
        PartDefinition tspike42 = root.addOrReplaceChild("tspike42",
                CubeListBuilder.create().texOffs(25, 25).mirror().addBox(-1F, -2F, 0F, 1F, 2F, 1F),
                PartPose.offset(22F, 11.5F, -19F));
        PartDefinition tlib1 = root.addOrReplaceChild("tlib1",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1F, -1F, -8F, 3F, 3F, 8F),
                PartPose.offset(-2F, 20F, -16F));
        PartDefinition tlib2 = root.addOrReplaceChild("tlib2",
                CubeListBuilder.create().texOffs(30, 20).mirror().addBox(-1F, -5F, -1F, 3F, 5F, 3F),
                PartPose.offset(-2F, 21F, -23.5F));
        PartDefinition tspike1 = root.addOrReplaceChild("tspike1",
                CubeListBuilder.create().texOffs(25, 25).mirror().addBox(0F, -2F, 0F, 1F, 2F, 1F),
                PartPose.offset(-1F, 17F, -27F));
        PartDefinition tspike2 = root.addOrReplaceChild("tspike2",
                CubeListBuilder.create().texOffs(25, 25).mirror().addBox(-1F, -2F, 0F, 1F, 2F, 1F),
                PartPose.offset(-2F, 17F, -27F));
        PartDefinition tspike3 = root.addOrReplaceChild("tspike3",
                CubeListBuilder.create().texOffs(25, 25).mirror().addBox(0F, -2F, 0F, 1F, 2F, 1F),
                PartPose.offset(-1F, 18.5F, -27F));
        PartDefinition tspike4 = root.addOrReplaceChild("tspike4",
                CubeListBuilder.create().texOffs(25, 25).mirror().addBox(-1F, -2F, 0F, 1F, 2F, 1F),
                PartPose.offset(-2F, 18.5F, -27.5F));
        PartDefinition lefthead = root.addOrReplaceChild("lefthead",
                CubeListBuilder.create().texOffs(0, 30).mirror().addBox(-4.5F, -9F, -4.5F, 9F, 9F, 8F),
                PartPose.offset(-8F, -3F, -7F));
        PartDefinition lackspike4 = lefthead.addOrReplaceChild("lackspike4",
                CubeListBuilder.create().texOffs(10, 24).mirror().addBox(0F, 0F, 0F, 1F, 1F, 3F),
                PartPose.offset(-0.5F, -8F, 3.5F));
        PartDefinition lbackspike1 = lefthead.addOrReplaceChild("lbackspike1",
                CubeListBuilder.create().texOffs(10, 24).mirror().addBox(0F, 0F, 0F, 1F, 1F, 3F),
                PartPose.offset(-0.5F, -2F, 3.5F));
        PartDefinition lbackspike2 = lefthead.addOrReplaceChild("lbackspike2",
                CubeListBuilder.create().texOffs(10, 24).mirror().addBox(0F, 0F, 0F, 1F, 1F, 3F),
                PartPose.offset(-0.5F, -4F, 3.5F));
        PartDefinition lbackspike3 = lefthead.addOrReplaceChild("lbackspike3",
                CubeListBuilder.create().texOffs(10, 24).mirror().addBox(0F, 0F, 0F, 1F, 1F, 3F),
                PartPose.offset(-0.5F, -6F, 3.5F));
        PartDefinition lefteye1 = lefthead.addOrReplaceChild("lefteye1",
                CubeListBuilder.create().texOffs(0, 24).mirror().addBox(0F, 0F, 0F, 3F, 3F, 1F),
                PartPose.offset(0.5F, -6F, -5.5F));
        PartDefinition lefteye2 = lefthead.addOrReplaceChild("lefteye2",
                CubeListBuilder.create().texOffs(0, 24).mirror().addBox(0F, 0F, 0F, 3F, 3F, 1F),
                PartPose.offset(-3.5F, -6F, -5.5F));
        PartDefinition leftjaw = lefthead.addOrReplaceChild("leftjaw",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(-4.5F, 1F, -6F, 9F, 1F, 9F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition lstooth1 = leftjaw.addOrReplaceChild("lstooth1",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(-3.5F, 0F, -6F));
        PartDefinition lstooth2 = leftjaw.addOrReplaceChild("lstooth2",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(-1.5F, 0F, -6F));
        PartDefinition lstooth3 = leftjaw.addOrReplaceChild("lstooth3",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(0.5F, 0F, -6F));
        PartDefinition lstooth4 = leftjaw.addOrReplaceChild("lstooth4",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(2.5F, 0F, -6F));
        PartDefinition leftupperjaw = lefthead.addOrReplaceChild("leftupperjaw",
                CubeListBuilder.create().texOffs(0, 28).mirror().addBox(0F, 0F, 0F, 9F, 1F, 1F),
                PartPose.offset(-4.5F, -1F, -5.5F));
        PartDefinition lbtooth1 = leftupperjaw.addOrReplaceChild("lbtooth1",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(0F, 1F, 0F));
        PartDefinition lbtooth2 = leftupperjaw.addOrReplaceChild("lbtooth2",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(2F, 1F, 0F));
        PartDefinition lbtooth3 = leftupperjaw.addOrReplaceChild("lbtooth3",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(4F, 1F, 0F));
        PartDefinition lbtooth4 = leftupperjaw.addOrReplaceChild("lbtooth4",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(6F, 1F, 0F));
        PartDefinition lbtooth5 = leftupperjaw.addOrReplaceChild("lbtooth5",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(8F, 1F, 0F));
        PartDefinition middlehead = root.addOrReplaceChild("middlehead",
                CubeListBuilder.create().texOffs(0, 30).mirror().addBox(-4.5F, -9F, -4.5F, 9F, 9F, 8F),
                PartPose.offset(3F, -3F, -7F));
        PartDefinition mbackspike1 = middlehead.addOrReplaceChild("mbackspike1",
                CubeListBuilder.create().texOffs(10, 24).mirror().addBox(0F, 0F, 0F, 1F, 1F, 3F),
                PartPose.offset(-0.5F, -2F, 3.5F));
        PartDefinition mbackspike2 = middlehead.addOrReplaceChild("mbackspike2",
                CubeListBuilder.create().texOffs(10, 24).mirror().addBox(0F, 0F, 0F, 1F, 1F, 3F),
                PartPose.offset(-0.5F, -4F, 3.5F));
        PartDefinition mbackspike3 = middlehead.addOrReplaceChild("mbackspike3",
                CubeListBuilder.create().texOffs(10, 24).mirror().addBox(0F, 0F, 0F, 1F, 1F, 3F),
                PartPose.offset(-0.5F, -6F, 3.5F));
        PartDefinition mbackspike4 = middlehead.addOrReplaceChild("mbackspike4",
                CubeListBuilder.create().texOffs(10, 24).mirror().addBox(0F, 0F, 0F, 1F, 1F, 3F),
                PartPose.offset(-0.5F, -8F, 3.5F));
        PartDefinition middleeye1 = middlehead.addOrReplaceChild("middleeye1",
                CubeListBuilder.create().texOffs(0, 24).mirror().addBox(0F, 0F, 0F, 3F, 3F, 1F),
                PartPose.offset(0.5F, -6F, -5.5F));
        PartDefinition middleeye2 = middlehead.addOrReplaceChild("middleeye2",
                CubeListBuilder.create().texOffs(0, 24).mirror().addBox(0F, 0F, 0F, 3F, 3F, 1F),
                PartPose.offset(-3.5F, -6F, -5.5F));
        PartDefinition middlejaw = middlehead.addOrReplaceChild("middlejaw",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(-4.5F, 1F, -6F, 9F, 1F, 9F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition mstooth1 = middlejaw.addOrReplaceChild("mstooth1",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(-3.5F, 0F, -6F));
        PartDefinition mstooth2 = middlejaw.addOrReplaceChild("mstooth2",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(-1.5F, 0F, -6F));
        PartDefinition mstooth3 = middlejaw.addOrReplaceChild("mstooth3",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(0.5F, 0F, -6F));
        PartDefinition mstooth4 = middlejaw.addOrReplaceChild("mstooth4",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(2.5F, 0F, -6F));
        PartDefinition middleupperjaw = middlehead.addOrReplaceChild("middleupperjaw",
                CubeListBuilder.create().texOffs(0, 28).mirror().addBox(0F, 0F, 0F, 9F, 1F, 1F),
                PartPose.offset(-4.5F, -1F, -5.5F));
        PartDefinition mbtooth1 = middleupperjaw.addOrReplaceChild("mbtooth1",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(0F, 1F, 0F));
        PartDefinition mbtooth2 = middleupperjaw.addOrReplaceChild("mbtooth2",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(2F, 1F, 0F));
        PartDefinition mbtooth3 = middleupperjaw.addOrReplaceChild("mbtooth3",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(4F, 1F, 0F));
        PartDefinition mbtooth4 = middleupperjaw.addOrReplaceChild("mbtooth4",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(6F, 1F, 0F));
        PartDefinition mbtooth5 = middleupperjaw.addOrReplaceChild("mbtooth5",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(8F, 1F, 0F));
        PartDefinition righthead = root.addOrReplaceChild("righthead",
                CubeListBuilder.create().texOffs(0, 30).mirror().addBox(-4.5F, -9F, -4.5F, 9F, 9F, 8F),
                PartPose.offset(13F, -3F, -7F));
        PartDefinition rbackspike1 = righthead.addOrReplaceChild("rbackspike1",
                CubeListBuilder.create().texOffs(10, 24).mirror().addBox(0F, 0F, 0F, 1F, 1F, 3F),
                PartPose.offset(-0.5F, -2F, 3.5F));
        PartDefinition rbackspike2 = righthead.addOrReplaceChild("rbackspike2",
                CubeListBuilder.create().texOffs(10, 24).mirror().addBox(0F, 0F, 0F, 1F, 1F, 3F),
                PartPose.offset(-0.5F, -4F, 3.5F));
        PartDefinition rbackspike3 = righthead.addOrReplaceChild("rbackspike3",
                CubeListBuilder.create().texOffs(10, 24).mirror().addBox(0F, 0F, 0F, 1F, 1F, 3F),
                PartPose.offset(-0.5F, -6F, 3.5F));
        PartDefinition rbackspike4 = righthead.addOrReplaceChild("rbackspike4",
                CubeListBuilder.create().texOffs(10, 24).mirror().addBox(0F, 0F, 0F, 1F, 1F, 3F),
                PartPose.offset(-0.5F, -8F, 3.5F));
        PartDefinition righteye1 = righthead.addOrReplaceChild("righteye1",
                CubeListBuilder.create().texOffs(0, 24).mirror().addBox(0F, 0F, 0F, 3F, 3F, 1F),
                PartPose.offset(0.5F, -6F, -5.5F));
        PartDefinition righteye2 = righthead.addOrReplaceChild("righteye2",
                CubeListBuilder.create().texOffs(0, 24).mirror().addBox(0F, 0F, 0F, 3F, 3F, 1F),
                PartPose.offset(-3.5F, -6F, -5.5F));
        PartDefinition rightjaw = righthead.addOrReplaceChild("rightjaw",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(-4.5F, 1F, -6F, 9F, 1F, 9F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rstooth1 = rightjaw.addOrReplaceChild("rstooth1",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(-3.5F, 0F, -6F));
        PartDefinition rstooth2 = rightjaw.addOrReplaceChild("rstooth2",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(-1.5F, 0F, -6F));
        PartDefinition rstooth3 = rightjaw.addOrReplaceChild("rstooth3",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(0.5F, 0F, -6F));
        PartDefinition rstooth4 = rightjaw.addOrReplaceChild("rstooth4",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(2.5F, 0F, -6F));
        PartDefinition rightupperjaw = righthead.addOrReplaceChild("rightupperjaw",
                CubeListBuilder.create().texOffs(0, 28).mirror().addBox(0F, 0F, 0F, 9F, 1F, 1F),
                PartPose.offset(-4.5F, -1F, -5.5F));
        PartDefinition rbtooth1 = rightupperjaw.addOrReplaceChild("rbtooth1",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(0F, 1F, 0F));
        PartDefinition rbtooth2 = rightupperjaw.addOrReplaceChild("rbtooth2",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(2F, 1F, 0F));
        PartDefinition rbtooth3 = rightupperjaw.addOrReplaceChild("rbtooth3",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(4F, 1F, 0F));
        PartDefinition rbtooth4 = rightupperjaw.addOrReplaceChild("rbtooth4",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(6F, 1F, 0F));
        PartDefinition rbtooth5 = rightupperjaw.addOrReplaceChild("rbtooth5",
                CubeListBuilder.create().texOffs(0, 50).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(8F, 1F, 0F));
        PartDefinition middlewall = root.addOrReplaceChild("middlewall",
                CubeListBuilder.create().texOffs(46, 0).mirror().addBox(0F, 0F, 0F, 40F, 40F, 1F),
                PartPose.offset(-18F, -15F, 17F));
        PartDefinition rightwall = root.addOrReplaceChild("rightwall",
                CubeListBuilder.create().texOffs(46, 0).mirror().addBox(0F, 0F, 0F, 40F, 40F, 1F),
                PartPose.offset(22F, -15F, 17F));
        PartDefinition leftwall = root.addOrReplaceChild("leftwall",
                CubeListBuilder.create().texOffs(46, 0).mirror().addBox(-40F, 0F, 0F, 40F, 40F, 1F),
                PartPose.offset(-18F, -15F, 17F));
        PartDefinition walltentacle1 = root.addOrReplaceChild("walltentacle1",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -1.5F, -12F, 3F, 3F, 12F),
                PartPose.offset(-30F, -3F, 9F));
        PartDefinition walltentacle2 = root.addOrReplaceChild("walltentacle2",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -1.5F, -12F, 3F, 3F, 12F),
                PartPose.offset(-33F, 9F, 7F));
        PartDefinition walltentacle3 = root.addOrReplaceChild("walltentacle3",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -1.5F, -12F, 3F, 3F, 12F),
                PartPose.offset(-42F, 0F, 0F));
        PartDefinition walltentacle4 = root.addOrReplaceChild("walltentacle4",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -1.5F, -12F, 3F, 3F, 12F),
                PartPose.offset(-23F, 6F, 15F));
        PartDefinition walltentacle5 = root.addOrReplaceChild("walltentacle5",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -1.5F, -12F, 3F, 3F, 12F),
                PartPose.offset(42F, 0F, 3F));
        PartDefinition walltentacle6 = root.addOrReplaceChild("walltentacle6",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -1.5F, -12F, 3F, 3F, 12F),
                PartPose.offset(33F, -6F, 9F));
        PartDefinition walltentacle7 = root.addOrReplaceChild("walltentacle7",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -1.5F, -12F, 3F, 3F, 12F),
                PartPose.offset(36F, 11F, 7F));
        PartDefinition walltentacle8 = root.addOrReplaceChild("walltentacle8",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -1.5F, -12F, 3F, 3F, 12F),
                PartPose.offset(46.1333F, 17F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    this.middlehead.yRot = netHeadYaw / (180F / (float)Math.PI);
    this.middlehead.xRot = headPitch / (180F / (float)Math.PI);
    this.walltentacle1.xRot = Mth.cos(headPitch * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle2.xRot = Mth.cos(headPitch * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle3.xRot = Mth.cos(headPitch * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle4.xRot = Mth.cos(headPitch * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle5.xRot = Mth.cos(headPitch * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle6.xRot = Mth.cos(headPitch * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle7.xRot = Mth.cos(headPitch * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle8.xRot = Mth.cos(headPitch * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle1.yRot = Mth.cos(netHeadYaw * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle2.yRot = Mth.cos(netHeadYaw * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle3.yRot = Mth.cos(netHeadYaw * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle4.yRot = Mth.cos(netHeadYaw * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle5.yRot = Mth.cos(netHeadYaw * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle6.yRot = Mth.cos(netHeadYaw * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle7.yRot = Mth.cos(netHeadYaw * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle8.yRot = Mth.cos(netHeadYaw * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle1.zRot = Mth.cos(1.0F * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle2.zRot = Mth.cos(1.0F * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle3.zRot = Mth.cos(1.0F * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle4.zRot = Mth.cos(1.0F * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle5.zRot = Mth.cos(1.0F * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle6.zRot = Mth.cos(1.0F * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle7.zRot = Mth.cos(1.0F * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.walltentacle8.zRot = Mth.cos(1.0F * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    if(((EntityChagaroth)entity).deathTicks <= 200 && ((EntityChagaroth)entity).deathTicks > 0){
    float rot = ageInTicks;
    this.lefthead.yRot = (180F - rot)  / (float)Math.PI;
    this.lefthead.xRot = (180F + rot) / (float)Math.PI;
    this.lefthead.zRot = (180F + rot) / (float)Math.PI;
    this.middlehead.yRot = (180F + rot) / (float)Math.PI;
    this.middlehead.xRot = (180F - rot) / (float)Math.PI;
    this.middlehead.zRot = (180F - rot) / (float)Math.PI;
    this.righthead.yRot = (180F + rot) / (float)Math.PI;
    this.righthead.xRot = (180F + rot) / (float)Math.PI;
    this.righthead.zRot = (180F + rot) / (float)Math.PI;
    walltentacle1.visible = false;
    walltentacle2.visible = false;
    walltentacle3.visible = false;
    walltentacle4.visible = false;
    walltentacle5.visible = false;
    walltentacle6.visible = false;
    walltentacle7.visible = false;
    walltentacle8.visible = false;
    leftwall.visible = false;
    rightwall.visible = false;
    }
    if(((EntityChagaroth)entity).deathTicks == 0){
    this.lefthead.zRot = 0;
    this.middlehead.yRot = netHeadYaw / (180F / (float)Math.PI);
    this.middlehead.xRot = headPitch / (180F / (float)Math.PI);
    this.middlehead.zRot = 0;
    this.middlejaw.xRot = 0.3346075F;
    this.righthead.zRot = 0;
    walltentacle1.visible = true;
    walltentacle2.visible = true;
    walltentacle3.visible = true;
    walltentacle4.visible = true;
    walltentacle5.visible = true;
    walltentacle6.visible = true;
    walltentacle7.visible = true;
    walltentacle8.visible = true;
    leftwall.visible = true;
    rightwall.visible = true;
    if (((EntityChagaroth)entity).isMouthOpen())
    {
    this.middlehead.xRot -= 0.75F + Mth.cos(ageInTicks * 2.0F) * 0.125F;
    this.middlejaw.xRot += 0.75F;
    }
    }
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
