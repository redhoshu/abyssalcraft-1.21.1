package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.common.entity.shoggoth.EntityLesserShoggoth;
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
 * LesserShoggothModel：由 1.12 模型 ModelLesserShoggoth.java 自动转换（128x128 贴图）。
 */
public class LesserShoggothModel<T extends Entity> extends EntityModel<T> {

    private final ModelPart root;
// ---- fields ----
    private final ModelPart bodyBase;
    private final ModelPart bodyMid;
    private final ModelPart bodyUpper;
    private final ModelPart eye01;
    private final ModelPart eye02;
    private final ModelPart eye03;
    private final ModelPart eye04;
    private final ModelPart eye04_1;
    private final ModelPart eye05;
    private final ModelPart eye06;
    private final ModelPart eye07;
    private final ModelPart eye08;
    private final ModelPart eye09;
    private final ModelPart eye10;
    private final ModelPart eye11;
    private final ModelPart eye12;
    private final ModelPart eye13;
    private final ModelPart eye14;
    private final ModelPart eye15;
    private final ModelPart eye16;
    private final ModelPart eye17;
    private final ModelPart eye18;
    private final ModelPart eye19;
    private final ModelPart eye20;
    private final ModelPart eye21;
    private final ModelPart eye22;
    private final ModelPart eye23;
    private final ModelPart eye24;
    private final ModelPart eye25;
    private final ModelPart eye26;
    private final ModelPart eye27;
    private final ModelPart eye28;
    private final ModelPart eye29;
    private final ModelPart eye30;
    private final ModelPart eye31;
    private final ModelPart eye32;
    private final ModelPart headJoint;
    private final ModelPart lArm01a;
    private final ModelPart lArm01b;
    private final ModelPart lArm01c;
    private final ModelPart lArm01d;
    private final ModelPart lBackTentacle01a;
    private final ModelPart lBackTentacle01b;
    private final ModelPart lBackTentacle01c;
    private final ModelPart lBackTentacle02a;
    private final ModelPart lBackTentacle02a_1;
    private final ModelPart lBackTentacle02b;
    private final ModelPart lBackTentacle02b_1;
    private final ModelPart lBackTentacle02c;
    private final ModelPart lBackTentacle02c_1;
    private final ModelPart lBodyTentacle01a;
    private final ModelPart lBodyTentacle01b;
    private final ModelPart lBodyTentacle01c;
    private final ModelPart lBodyTentacle02a;
    private final ModelPart lBodyTentacle02b;
    private final ModelPart lBodyTentacle02c;
    private final ModelPart lBodyTentacle03a;
    private final ModelPart lBodyTentacle03b;
    private final ModelPart lBodyTentacle04a;
    private final ModelPart lBodyTentacle04b;
    private final ModelPart lHindTentacle01a;
    private final ModelPart lHindTentacle01b;
    private final ModelPart lHindTentacle01c;
    private final ModelPart lHindTentacle01d;
    private final ModelPart lHindTentacle01e;
    private final ModelPart lHindTentacle02a;
    private final ModelPart lHindTentacle02b;
    private final ModelPart lHindTentacle02c;
    private final ModelPart lHindTentacle02d;
    private final ModelPart lHindTentacle02e;
    private final ModelPart lHindTentacle03;
    private final ModelPart lHindTentacle03a;
    private final ModelPart lHindTentacle03b;
    private final ModelPart lHindTentacle03c;
    private final ModelPart mouth01Lower;
    private final ModelPart mouth01Snout;
    private final ModelPart mouth01Teeth01;
    private final ModelPart mouth01Teeth02;
    private final ModelPart mouth01Teeth03;
    private final ModelPart mouth01Tooth01;
    private final ModelPart mouth01Tooth02;
    private final ModelPart mouth01Tooth03;
    private final ModelPart mouth01Tooth04;
    private final ModelPart mouth01Tooth05;
    private final ModelPart mouth01Tooth06;
    private final ModelPart mouth01Upper;
    private final ModelPart mouth02Lower;
    private final ModelPart mouth02Snout;
    private final ModelPart mouth02Teeth01;
    private final ModelPart mouth02Teeth02;
    private final ModelPart mouth02Teeth03;
    private final ModelPart mouth02Teeth03_1;
    private final ModelPart mouth02Tooth01;
    private final ModelPart mouth02Tooth02;
    private final ModelPart mouth02Tooth03;
    private final ModelPart mouth02Tooth04;
    private final ModelPart mouth02Tooth04_1;
    private final ModelPart mouth02Upper;
    private final ModelPart mouth03Lower;
    private final ModelPart mouth03Snout;
    private final ModelPart mouth03Teeth01;
    private final ModelPart mouth03Teeth02;
    private final ModelPart mouth03Tooth01;
    private final ModelPart mouth03Tooth02;
    private final ModelPart mouth03Tooth03;
    private final ModelPart mouth03Tooth04;
    private final ModelPart mouth03Tooth05;
    private final ModelPart mouth03Upper;
    private final ModelPart rArm01a;
    private final ModelPart rArm01b;
    private final ModelPart rArm01c;
    private final ModelPart rArm01d;
    private final ModelPart rBackTentacle01a;
    private final ModelPart rBackTentacle01b;
    private final ModelPart rBackTentacle01c;
    private final ModelPart rBackTentacle02a;
    private final ModelPart rBackTentacle02a_1;
    private final ModelPart rBackTentacle02b;
    private final ModelPart rBackTentacle02b_1;
    private final ModelPart rBackTentacle02c;
    private final ModelPart rBackTentacle02c_1;
    private final ModelPart rBodyTentacle01a;
    private final ModelPart rBodyTentacle01b;
    private final ModelPart rBodyTentacle01c;
    private final ModelPart rBodyTentacle02a;
    private final ModelPart rBodyTentacle02b;
    private final ModelPart rBodyTentacle02c;
    private final ModelPart rBodyTentacle03a;
    private final ModelPart rBodyTentacle03b;
    private final ModelPart rBodyTentacle04a;
    private final ModelPart rBodyTentacle04b;
    private final ModelPart rHindTentacle01a;
    private final ModelPart rHindTentacle01b;
    private final ModelPart rHindTentacle01c;
    private final ModelPart rHindTentacle01d;
    private final ModelPart rHindTentacle01e;
    private final ModelPart rHindTentacle02a;
    private final ModelPart rHindTentacle02b;
    private final ModelPart rHindTentacle02c;
    private final ModelPart rHindTentacle02d;
    private final ModelPart rHindTentacle02e;
    private final ModelPart rHindTentacle03;
    private final ModelPart rHindTentacle03a;
    private final ModelPart rHindTentacle03b;
    private final ModelPart rHindTentacle03c;
    private final ModelPart tail01a;
    private final ModelPart tail01b;
    private final ModelPart tail01c;
    private final ModelPart tail01d;
    private final ModelPart tail01e;

    public LesserShoggothModel(ModelPart root) {
        this.root = root;
        this.bodyBase = root.getChild("bodyBase");
        this.bodyMid = root.getChild("bodyBase").getChild("bodyMid");
        this.bodyUpper = root.getChild("headJoint").getChild("bodyUpper");
        this.eye01 = root.getChild("headJoint").getChild("bodyUpper").getChild("eye01");
        this.eye02 = root.getChild("headJoint").getChild("bodyUpper").getChild("eye02");
        this.eye03 = root.getChild("headJoint").getChild("bodyUpper").getChild("eye03");
        this.eye04 = root.getChild("headJoint").getChild("bodyUpper").getChild("eye04");
        this.eye04_1 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth01Upper").getChild("eye04_1");
        this.eye05 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth01Upper").getChild("eye05");
        this.eye06 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth02Upper").getChild("eye06");
        this.eye07 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth03Upper").getChild("eye07");
        this.eye08 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth03Upper").getChild("eye08");
        this.eye09 = root.getChild("headJoint").getChild("bodyUpper").getChild("eye09");
        this.eye10 = root.getChild("headJoint").getChild("bodyUpper").getChild("eye10");
        this.eye11 = root.getChild("headJoint").getChild("bodyUpper").getChild("eye11");
        this.eye12 = root.getChild("headJoint").getChild("bodyUpper").getChild("eye12");
        this.eye13 = root.getChild("bodyBase").getChild("bodyMid").getChild("lArm01a").getChild("eye13");
        this.eye14 = root.getChild("bodyBase").getChild("bodyMid").getChild("lArm01a").getChild("lArm01b").getChild("lArm01c").getChild("eye14");
        this.eye15 = root.getChild("bodyBase").getChild("bodyMid").getChild("lArm01a").getChild("eye15");
        this.eye16 = root.getChild("bodyBase").getChild("bodyMid").getChild("rArm01a").getChild("rArm01b").getChild("eye16");
        this.eye17 = root.getChild("bodyBase").getChild("bodyMid").getChild("rArm01a").getChild("rArm01b").getChild("eye17");
        this.eye18 = root.getChild("bodyBase").getChild("bodyMid").getChild("rArm01a").getChild("eye18");
        this.eye19 = root.getChild("bodyBase").getChild("bodyMid").getChild("eye19");
        this.eye20 = root.getChild("bodyBase").getChild("bodyMid").getChild("eye20");
        this.eye21 = root.getChild("bodyBase").getChild("bodyMid").getChild("eye21");
        this.eye22 = root.getChild("bodyBase").getChild("lBodyTentacle01a").getChild("eye22");
        this.eye23 = root.getChild("bodyBase").getChild("lHindTentacle02a").getChild("lHindTentacle02b").getChild("eye23");
        this.eye24 = root.getChild("bodyBase").getChild("lHindTentacle02a").getChild("lHindTentacle02b").getChild("lHindTentacle02c").getChild("lHindTentacle02d").getChild("eye24");
        this.eye25 = root.getChild("bodyBase").getChild("lHindTentacle01a").getChild("lHindTentacle01b").getChild("eye25");
        this.eye26 = root.getChild("bodyBase").getChild("tail01a").getChild("tail01b").getChild("tail01c").getChild("eye26");
        this.eye27 = root.getChild("bodyBase").getChild("tail01a").getChild("tail01b").getChild("eye27");
        this.eye28 = root.getChild("bodyBase").getChild("tail01a").getChild("eye28");
        this.eye29 = root.getChild("bodyBase").getChild("rHindTentacle01a").getChild("rHindTentacle01b").getChild("rHindTentacle01c").getChild("eye29");
        this.eye30 = root.getChild("bodyBase").getChild("rHindTentacle01a").getChild("rHindTentacle01b").getChild("rHindTentacle01c").getChild("rHindTentacle01d").getChild("eye30");
        this.eye31 = root.getChild("bodyBase").getChild("rHindTentacle02a").getChild("rHindTentacle02b").getChild("rHindTentacle02c").getChild("eye31");
        this.eye32 = root.getChild("bodyBase").getChild("rHindTentacle03a").getChild("rHindTentacle03b").getChild("eye32");
        this.headJoint = root.getChild("headJoint");
        this.lArm01a = root.getChild("bodyBase").getChild("bodyMid").getChild("lArm01a");
        this.lArm01b = root.getChild("bodyBase").getChild("bodyMid").getChild("lArm01a").getChild("lArm01b");
        this.lArm01c = root.getChild("bodyBase").getChild("bodyMid").getChild("lArm01a").getChild("lArm01b").getChild("lArm01c");
        this.lArm01d = root.getChild("bodyBase").getChild("bodyMid").getChild("lArm01a").getChild("lArm01b").getChild("lArm01c").getChild("lArm01d");
        this.lBackTentacle01a = root.getChild("bodyBase").getChild("bodyMid").getChild("lBackTentacle01a");
        this.lBackTentacle01b = root.getChild("bodyBase").getChild("bodyMid").getChild("lBackTentacle01a").getChild("lBackTentacle01b");
        this.lBackTentacle01c = root.getChild("bodyBase").getChild("bodyMid").getChild("lBackTentacle01a").getChild("lBackTentacle01b").getChild("lBackTentacle01c");
        this.lBackTentacle02a = root.getChild("bodyBase").getChild("bodyMid").getChild("lBackTentacle02a");
        this.lBackTentacle02a_1 = root.getChild("bodyBase").getChild("bodyMid").getChild("lBackTentacle02a_1");
        this.lBackTentacle02b = root.getChild("bodyBase").getChild("bodyMid").getChild("lBackTentacle02a").getChild("lBackTentacle02b");
        this.lBackTentacle02b_1 = root.getChild("bodyBase").getChild("bodyMid").getChild("lBackTentacle02a_1").getChild("lBackTentacle02b_1");
        this.lBackTentacle02c = root.getChild("bodyBase").getChild("bodyMid").getChild("lBackTentacle02a").getChild("lBackTentacle02b").getChild("lBackTentacle02c");
        this.lBackTentacle02c_1 = root.getChild("bodyBase").getChild("bodyMid").getChild("lBackTentacle02a_1").getChild("lBackTentacle02b_1").getChild("lBackTentacle02c_1");
        this.lBodyTentacle01a = root.getChild("bodyBase").getChild("lBodyTentacle01a");
        this.lBodyTentacle01b = root.getChild("bodyBase").getChild("lBodyTentacle01a").getChild("lBodyTentacle01b");
        this.lBodyTentacle01c = root.getChild("bodyBase").getChild("lBodyTentacle01a").getChild("lBodyTentacle01b").getChild("lBodyTentacle01c");
        this.lBodyTentacle02a = root.getChild("bodyBase").getChild("bodyMid").getChild("lBodyTentacle02a");
        this.lBodyTentacle02b = root.getChild("bodyBase").getChild("bodyMid").getChild("lBodyTentacle02a").getChild("lBodyTentacle02b");
        this.lBodyTentacle02c = root.getChild("bodyBase").getChild("bodyMid").getChild("lBodyTentacle02a").getChild("lBodyTentacle02b").getChild("lBodyTentacle02c");
        this.lBodyTentacle03a = root.getChild("bodyBase").getChild("bodyMid").getChild("lBodyTentacle03a");
        this.lBodyTentacle03b = root.getChild("bodyBase").getChild("bodyMid").getChild("lBodyTentacle03a").getChild("lBodyTentacle03b");
        this.lBodyTentacle04a = root.getChild("bodyBase").getChild("bodyMid").getChild("lBodyTentacle04a");
        this.lBodyTentacle04b = root.getChild("bodyBase").getChild("bodyMid").getChild("lBodyTentacle04a").getChild("lBodyTentacle04b");
        this.lHindTentacle01a = root.getChild("bodyBase").getChild("lHindTentacle01a");
        this.lHindTentacle01b = root.getChild("bodyBase").getChild("lHindTentacle01a").getChild("lHindTentacle01b");
        this.lHindTentacle01c = root.getChild("bodyBase").getChild("lHindTentacle01a").getChild("lHindTentacle01b").getChild("lHindTentacle01c");
        this.lHindTentacle01d = root.getChild("bodyBase").getChild("lHindTentacle01a").getChild("lHindTentacle01b").getChild("lHindTentacle01c").getChild("lHindTentacle01d");
        this.lHindTentacle01e = root.getChild("bodyBase").getChild("lHindTentacle01a").getChild("lHindTentacle01b").getChild("lHindTentacle01c").getChild("lHindTentacle01d").getChild("lHindTentacle01e");
        this.lHindTentacle02a = root.getChild("bodyBase").getChild("lHindTentacle02a");
        this.lHindTentacle02b = root.getChild("bodyBase").getChild("lHindTentacle02a").getChild("lHindTentacle02b");
        this.lHindTentacle02c = root.getChild("bodyBase").getChild("lHindTentacle02a").getChild("lHindTentacle02b").getChild("lHindTentacle02c");
        this.lHindTentacle02d = root.getChild("bodyBase").getChild("lHindTentacle02a").getChild("lHindTentacle02b").getChild("lHindTentacle02c").getChild("lHindTentacle02d");
        this.lHindTentacle02e = root.getChild("bodyBase").getChild("lHindTentacle02a").getChild("lHindTentacle02b").getChild("lHindTentacle02c").getChild("lHindTentacle02d").getChild("lHindTentacle02e");
        this.lHindTentacle03 = root.getChild("bodyBase").getChild("lHindTentacle03a").getChild("lHindTentacle03");
        this.lHindTentacle03a = root.getChild("bodyBase").getChild("lHindTentacle03a");
        this.lHindTentacle03b = root.getChild("bodyBase").getChild("lHindTentacle03a").getChild("lHindTentacle03b");
        this.lHindTentacle03c = root.getChild("bodyBase").getChild("lHindTentacle03a").getChild("lHindTentacle03b").getChild("lHindTentacle03c");
        this.mouth01Lower = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth01Upper").getChild("mouth01Lower");
        this.mouth01Snout = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth01Upper").getChild("mouth01Snout");
        this.mouth01Teeth01 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth01Upper").getChild("mouth01Teeth01");
        this.mouth01Teeth02 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth01Upper").getChild("mouth01Lower").getChild("mouth01Teeth02");
        this.mouth01Teeth03 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth01Upper").getChild("mouth01Lower").getChild("mouth01Teeth03");
        this.mouth01Tooth01 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth01Upper").getChild("mouth01Tooth01");
        this.mouth01Tooth02 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth01Upper").getChild("mouth01Tooth02");
        this.mouth01Tooth03 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth01Upper").getChild("mouth01Tooth03");
        this.mouth01Tooth04 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth01Upper").getChild("mouth01Tooth04");
        this.mouth01Tooth05 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth01Upper").getChild("mouth01Tooth05");
        this.mouth01Tooth06 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth01Upper").getChild("mouth01Tooth06");
        this.mouth01Upper = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth01Upper");
        this.mouth02Lower = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth02Upper").getChild("mouth02Lower");
        this.mouth02Snout = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth02Upper").getChild("mouth02Snout");
        this.mouth02Teeth01 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth02Upper").getChild("mouth02Teeth01");
        this.mouth02Teeth02 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth02Upper").getChild("mouth02Lower").getChild("mouth02Teeth02");
        this.mouth02Teeth03 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth02Upper").getChild("mouth02Lower").getChild("mouth02Teeth03");
        this.mouth02Teeth03_1 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth03Upper").getChild("mouth03Lower").getChild("mouth02Teeth03_1");
        this.mouth02Tooth01 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth02Upper").getChild("mouth02Tooth01");
        this.mouth02Tooth02 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth02Upper").getChild("mouth02Tooth02");
        this.mouth02Tooth03 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth02Upper").getChild("mouth02Tooth03");
        this.mouth02Tooth04 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth02Upper").getChild("mouth02Tooth04");
        this.mouth02Tooth04_1 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth02Upper").getChild("mouth02Tooth04_1");
        this.mouth02Upper = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth02Upper");
        this.mouth03Lower = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth03Upper").getChild("mouth03Lower");
        this.mouth03Snout = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth03Upper").getChild("mouth03Snout");
        this.mouth03Teeth01 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth03Upper").getChild("mouth03Teeth01");
        this.mouth03Teeth02 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth03Upper").getChild("mouth03Lower").getChild("mouth03Teeth02");
        this.mouth03Tooth01 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth03Upper").getChild("mouth03Tooth01");
        this.mouth03Tooth02 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth03Upper").getChild("mouth03Tooth02");
        this.mouth03Tooth03 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth03Upper").getChild("mouth03Tooth03");
        this.mouth03Tooth04 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth03Upper").getChild("mouth03Tooth04");
        this.mouth03Tooth05 = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth03Upper").getChild("mouth03Tooth05");
        this.mouth03Upper = root.getChild("headJoint").getChild("bodyUpper").getChild("mouth03Upper");
        this.rArm01a = root.getChild("bodyBase").getChild("bodyMid").getChild("rArm01a");
        this.rArm01b = root.getChild("bodyBase").getChild("bodyMid").getChild("rArm01a").getChild("rArm01b");
        this.rArm01c = root.getChild("bodyBase").getChild("bodyMid").getChild("rArm01a").getChild("rArm01b").getChild("rArm01c");
        this.rArm01d = root.getChild("bodyBase").getChild("bodyMid").getChild("rArm01a").getChild("rArm01b").getChild("rArm01c").getChild("rArm01d");
        this.rBackTentacle01a = root.getChild("bodyBase").getChild("bodyMid").getChild("rBackTentacle01a");
        this.rBackTentacle01b = root.getChild("bodyBase").getChild("bodyMid").getChild("rBackTentacle01a").getChild("rBackTentacle01b");
        this.rBackTentacle01c = root.getChild("bodyBase").getChild("bodyMid").getChild("rBackTentacle01a").getChild("rBackTentacle01b").getChild("rBackTentacle01c");
        this.rBackTentacle02a = root.getChild("bodyBase").getChild("bodyMid").getChild("rBackTentacle02a");
        this.rBackTentacle02a_1 = root.getChild("bodyBase").getChild("bodyMid").getChild("rBackTentacle02a_1");
        this.rBackTentacle02b = root.getChild("bodyBase").getChild("bodyMid").getChild("rBackTentacle02a").getChild("rBackTentacle02b");
        this.rBackTentacle02b_1 = root.getChild("bodyBase").getChild("bodyMid").getChild("rBackTentacle02a_1").getChild("rBackTentacle02b_1");
        this.rBackTentacle02c = root.getChild("bodyBase").getChild("bodyMid").getChild("rBackTentacle02a").getChild("rBackTentacle02b").getChild("rBackTentacle02c");
        this.rBackTentacle02c_1 = root.getChild("bodyBase").getChild("bodyMid").getChild("rBackTentacle02a_1").getChild("rBackTentacle02b_1").getChild("rBackTentacle02c_1");
        this.rBodyTentacle01a = root.getChild("bodyBase").getChild("rBodyTentacle01a");
        this.rBodyTentacle01b = root.getChild("bodyBase").getChild("rBodyTentacle01a").getChild("rBodyTentacle01b");
        this.rBodyTentacle01c = root.getChild("bodyBase").getChild("rBodyTentacle01a").getChild("rBodyTentacle01b").getChild("rBodyTentacle01c");
        this.rBodyTentacle02a = root.getChild("bodyBase").getChild("bodyMid").getChild("rBodyTentacle02a");
        this.rBodyTentacle02b = root.getChild("bodyBase").getChild("bodyMid").getChild("rBodyTentacle02a").getChild("rBodyTentacle02b");
        this.rBodyTentacle02c = root.getChild("bodyBase").getChild("bodyMid").getChild("rBodyTentacle02a").getChild("rBodyTentacle02b").getChild("rBodyTentacle02c");
        this.rBodyTentacle03a = root.getChild("bodyBase").getChild("bodyMid").getChild("rBodyTentacle03a");
        this.rBodyTentacle03b = root.getChild("bodyBase").getChild("bodyMid").getChild("rBodyTentacle03a").getChild("rBodyTentacle03b");
        this.rBodyTentacle04a = root.getChild("bodyBase").getChild("bodyMid").getChild("rBodyTentacle04a");
        this.rBodyTentacle04b = root.getChild("bodyBase").getChild("bodyMid").getChild("rBodyTentacle04a").getChild("rBodyTentacle04b");
        this.rHindTentacle01a = root.getChild("bodyBase").getChild("rHindTentacle01a");
        this.rHindTentacle01b = root.getChild("bodyBase").getChild("rHindTentacle01a").getChild("rHindTentacle01b");
        this.rHindTentacle01c = root.getChild("bodyBase").getChild("rHindTentacle01a").getChild("rHindTentacle01b").getChild("rHindTentacle01c");
        this.rHindTentacle01d = root.getChild("bodyBase").getChild("rHindTentacle01a").getChild("rHindTentacle01b").getChild("rHindTentacle01c").getChild("rHindTentacle01d");
        this.rHindTentacle01e = root.getChild("bodyBase").getChild("rHindTentacle01a").getChild("rHindTentacle01b").getChild("rHindTentacle01c").getChild("rHindTentacle01d").getChild("rHindTentacle01e");
        this.rHindTentacle02a = root.getChild("bodyBase").getChild("rHindTentacle02a");
        this.rHindTentacle02b = root.getChild("bodyBase").getChild("rHindTentacle02a").getChild("rHindTentacle02b");
        this.rHindTentacle02c = root.getChild("bodyBase").getChild("rHindTentacle02a").getChild("rHindTentacle02b").getChild("rHindTentacle02c");
        this.rHindTentacle02d = root.getChild("bodyBase").getChild("rHindTentacle02a").getChild("rHindTentacle02b").getChild("rHindTentacle02c").getChild("rHindTentacle02d");
        this.rHindTentacle02e = root.getChild("bodyBase").getChild("rHindTentacle02a").getChild("rHindTentacle02b").getChild("rHindTentacle02c").getChild("rHindTentacle02d").getChild("rHindTentacle02e");
        this.rHindTentacle03 = root.getChild("bodyBase").getChild("rHindTentacle03a").getChild("rHindTentacle03");
        this.rHindTentacle03a = root.getChild("bodyBase").getChild("rHindTentacle03a");
        this.rHindTentacle03b = root.getChild("bodyBase").getChild("rHindTentacle03a").getChild("rHindTentacle03b");
        this.rHindTentacle03c = root.getChild("bodyBase").getChild("rHindTentacle03a").getChild("rHindTentacle03b").getChild("rHindTentacle03c");
        this.tail01a = root.getChild("bodyBase").getChild("tail01a");
        this.tail01b = root.getChild("bodyBase").getChild("tail01a").getChild("tail01b");
        this.tail01c = root.getChild("bodyBase").getChild("tail01a").getChild("tail01b").getChild("tail01c");
        this.tail01d = root.getChild("bodyBase").getChild("tail01a").getChild("tail01b").getChild("tail01c").getChild("tail01d");
        this.tail01e = root.getChild("bodyBase").getChild("tail01a").getChild("tail01b").getChild("tail01c").getChild("tail01d").getChild("tail01e");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition headJoint = root.addOrReplaceChild("headJoint",
                CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -0.5F, -0.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 1.6F, -4F));
        PartDefinition bodyUpper = headJoint.addOrReplaceChild("bodyUpper",
                CubeListBuilder.create().texOffs(0, 1).addBox(-5.5F, -17F, -5.5F, 11F, 17F, 11F),
                PartPose.offsetAndRotation(0F, 3.1F, 2F, 1.5708F, 0F, 0F));
        PartDefinition eye01 = bodyUpper.addOrReplaceChild("eye01",
                CubeListBuilder.create().texOffs(61, 30).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(5.5F, -14F, 5F));
        PartDefinition eye02 = bodyUpper.addOrReplaceChild("eye02",
                CubeListBuilder.create().texOffs(61, 30).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(-5.5F, -14F, 5F));
        PartDefinition eye03 = bodyUpper.addOrReplaceChild("eye03",
                CubeListBuilder.create().texOffs(61, 30).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(5.6F, -5.4F, 2.6F));
        PartDefinition eye04 = bodyUpper.addOrReplaceChild("eye04",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(4.8F, -16.8F, 2.7F));
        PartDefinition eye09 = bodyUpper.addOrReplaceChild("eye09",
                CubeListBuilder.create().texOffs(61, 30).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(-1.2F, -11.9F, 6.1F));
        PartDefinition eye10 = bodyUpper.addOrReplaceChild("eye10",
                CubeListBuilder.create().texOffs(61, 30).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(3.4F, -7.7F, 6F));
        PartDefinition eye11 = bodyUpper.addOrReplaceChild("eye11",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-2.1F, -3.9F, 6.3F));
        PartDefinition eye12 = bodyUpper.addOrReplaceChild("eye12",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-6F, -6.4F, 3.9F));
        PartDefinition mouth01Upper = bodyUpper.addOrReplaceChild("mouth01Upper",
                CubeListBuilder.create().texOffs(59, 0).addBox(-4F, -6F, -1F, 8F, 6F, 2F),
                PartPose.offset(0F, -15.3F, 0.3F));
        PartDefinition eye04_1 = mouth01Upper.addOrReplaceChild("eye04_1",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(2.3F, -3.2F, 2.9F));
        PartDefinition eye05 = mouth01Upper.addOrReplaceChild("eye05",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-2.3F, -3.2F, 2.9F));
        PartDefinition mouth01Lower = mouth01Upper.addOrReplaceChild("mouth01Lower",
                CubeListBuilder.create().texOffs(59, 11).addBox(-3.5F, -4F, -0.5F, 7F, 5F, 1F),
                PartPose.offsetAndRotation(0F, -1.3F, -3.5F, 0.261799F, 0F, 0F));
        PartDefinition mouth01Teeth02 = mouth01Lower.addOrReplaceChild("mouth01Teeth02",
                CubeListBuilder.create().texOffs(80, 19).addBox(-3.4F, -3.9F, 0.3F, 6F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition mouth01Teeth03 = mouth01Lower.addOrReplaceChild("mouth01Teeth03",
                CubeListBuilder.create().texOffs(96, 19).addBox(2.4F, -3.9F, 0.3F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition mouth01Snout = mouth01Upper.addOrReplaceChild("mouth01Snout",
                CubeListBuilder.create().texOffs(81, 0).addBox(-3.5F, -4.5F, -1.5F, 7F, 6F, 3F),
                PartPose.offsetAndRotation(0F, -1.3F, 2.4F, 0.523599F, 0F, 0F));
        PartDefinition mouth01Teeth01 = mouth01Upper.addOrReplaceChild("mouth01Teeth01",
                CubeListBuilder.create().texOffs(79, 10).addBox(-3.5F, -0.7F, -2.9F, 7F, 5F, 2F),
                PartPose.offset(0F, -5F, 0F));
        PartDefinition mouth01Tooth01 = mouth01Upper.addOrReplaceChild("mouth01Tooth01",
                CubeListBuilder.create().texOffs(105, 17).mirror().addBox(-0.5F, -0.5F, -3.7F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(-2F, -5.5F, -0.7F, -0.314159F, -0.279253F, -0.785398F));
        PartDefinition mouth01Tooth02 = mouth01Upper.addOrReplaceChild("mouth01Tooth02",
                CubeListBuilder.create().texOffs(105, 10).addBox(-0.5F, -0.5F, -3F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(0.4F, -5.5F, -0.5F, -0.314159F, 0.279253F, 0.785398F));
        PartDefinition mouth01Tooth03 = mouth01Upper.addOrReplaceChild("mouth01Tooth03",
                CubeListBuilder.create().texOffs(105, 10).addBox(-0.5F, -0.5F, -2.9F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(-3.1F, -3.4F, -0.4F, 0F, 0.191986F, 0F));
        PartDefinition mouth01Tooth04 = mouth01Upper.addOrReplaceChild("mouth01Tooth04",
                CubeListBuilder.create().texOffs(105, 10).addBox(-0.5F, -0.5F, -2.2F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(-3.1F, -5.3F, -0.5F, 0F, 0F, 0.261799F));
        PartDefinition mouth01Tooth05 = mouth01Upper.addOrReplaceChild("mouth01Tooth05",
                CubeListBuilder.create().texOffs(105, 10).mirror().addBox(-0.5F, -0.5F, -2.9F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(3.4F, -3.4F, -0.4F, 0F, -0.191986F, 0.523599F));
        PartDefinition mouth01Tooth06 = mouth01Upper.addOrReplaceChild("mouth01Tooth06",
                CubeListBuilder.create().texOffs(105, 17).addBox(-0.5F, -0.5F, -4.4F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(2.7F, -5.5F, -0.5F, -0.314159F, 0.279253F, 0.785398F));
        PartDefinition mouth02Upper = bodyUpper.addOrReplaceChild("mouth02Upper",
                CubeListBuilder.create().texOffs(59, 0).addBox(-4F, -6F, -1F, 8F, 6F, 2F),
                PartPose.offsetAndRotation(3.8F, -12.2F, -1.8F, 0F, 0F, 0.959931F));
        PartDefinition eye06 = mouth02Upper.addOrReplaceChild("eye06",
                CubeListBuilder.create().texOffs(61, 30).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0.4F, -3F, 3.5F));
        PartDefinition mouth02Lower = mouth02Upper.addOrReplaceChild("mouth02Lower",
                CubeListBuilder.create().texOffs(59, 11).addBox(-3.5F, -4F, -0.5F, 7F, 5F, 1F),
                PartPose.offsetAndRotation(0F, -1.3F, -3.5F, 0.261799F, 0F, 0F));
        PartDefinition mouth02Teeth02 = mouth02Lower.addOrReplaceChild("mouth02Teeth02",
                CubeListBuilder.create().texOffs(80, 19).addBox(-3.4F, -3.9F, 0.3F, 6F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition mouth02Teeth03 = mouth02Lower.addOrReplaceChild("mouth02Teeth03",
                CubeListBuilder.create().texOffs(96, 19).addBox(2.4F, -3.9F, 0.3F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition mouth02Snout = mouth02Upper.addOrReplaceChild("mouth02Snout",
                CubeListBuilder.create().texOffs(81, 0).addBox(-3.5F, -4.5F, -1.5F, 7F, 6F, 3F),
                PartPose.offsetAndRotation(0F, -1.3F, 2.4F, 0.523599F, 0F, 0F));
        PartDefinition mouth02Teeth01 = mouth02Upper.addOrReplaceChild("mouth02Teeth01",
                CubeListBuilder.create().texOffs(79, 10).addBox(-3.5F, -0.7F, -2.9F, 7F, 5F, 2F),
                PartPose.offset(0F, -5F, 0F));
        PartDefinition mouth02Tooth01 = mouth02Upper.addOrReplaceChild("mouth02Tooth01",
                CubeListBuilder.create().texOffs(105, 10).addBox(-0.5F, -0.5F, -3F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(0.3F, -5.5F, -0.5F, -0.314159F, 0.279253F, 0.785398F));
        PartDefinition mouth02Tooth02 = mouth02Upper.addOrReplaceChild("mouth02Tooth02",
                CubeListBuilder.create().texOffs(105, 17).addBox(-0.5F, -0.5F, -4.4F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(2.7F, -5.5F, -0.5F, -0.314159F, 0.279253F, 0.785398F));
        PartDefinition mouth02Tooth03 = mouth02Upper.addOrReplaceChild("mouth02Tooth03",
                CubeListBuilder.create().texOffs(105, 17).mirror().addBox(-0.5F, -0.5F, -3.7F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(-3.4F, -5.5F, -0.7F, -0.314159F, -0.279253F, -0.785398F));
        PartDefinition mouth02Tooth04 = mouth02Upper.addOrReplaceChild("mouth02Tooth04",
                CubeListBuilder.create().texOffs(105, 17).mirror().addBox(-0.5F, -0.5F, -4.7F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(-1.6F, -5.5F, -0.6F, -0.314159F, -0.279253F, -0.785398F));
        PartDefinition mouth02Tooth04_1 = mouth02Upper.addOrReplaceChild("mouth02Tooth04_1",
                CubeListBuilder.create().texOffs(105, 10).addBox(-0.5F, -0.5F, -2.9F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(-3.4F, -3.4F, -0.4F, 0.191986F, -0.191986F, 0.872665F));
        PartDefinition mouth03Upper = bodyUpper.addOrReplaceChild("mouth03Upper",
                CubeListBuilder.create().texOffs(59, 0).mirror().addBox(-4F, -6F, -1F, 8F, 6F, 2F),
                PartPose.offsetAndRotation(-3.8F, -12.2F, -1.8F, 0F, 0F, -0.959931F));
        PartDefinition eye07 = mouth03Upper.addOrReplaceChild("eye07",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-1.8F, -3F, 3.5F));
        PartDefinition eye08 = mouth03Upper.addOrReplaceChild("eye08",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(3.3F, -4.8F, 1.4F));
        PartDefinition mouth03Lower = mouth03Upper.addOrReplaceChild("mouth03Lower",
                CubeListBuilder.create().texOffs(59, 11).mirror().addBox(-3.5F, -4F, -0.5F, 7F, 5F, 1F),
                PartPose.offsetAndRotation(0F, -1.3F, -3.5F, 0.261799F, 0F, 0F));
        PartDefinition mouth02Teeth03_1 = mouth03Lower.addOrReplaceChild("mouth02Teeth03_1",
                CubeListBuilder.create().texOffs(96, 19).mirror().addBox(-3.3F, -3.9F, 0.3F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition mouth03Teeth02 = mouth03Lower.addOrReplaceChild("mouth03Teeth02",
                CubeListBuilder.create().texOffs(80, 19).mirror().addBox(-2.7F, -3.9F, 0.3F, 6F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition mouth03Snout = mouth03Upper.addOrReplaceChild("mouth03Snout",
                CubeListBuilder.create().texOffs(81, 0).mirror().addBox(-3.5F, -4.5F, -1.5F, 7F, 6F, 3F),
                PartPose.offsetAndRotation(0F, -1.3F, 2.4F, 0.523599F, 0F, 0F));
        PartDefinition mouth03Teeth01 = mouth03Upper.addOrReplaceChild("mouth03Teeth01",
                CubeListBuilder.create().texOffs(79, 10).mirror().addBox(-3.5F, -0.7F, -2.9F, 7F, 5F, 2F),
                PartPose.offset(0F, -5F, 0F));
        PartDefinition mouth03Tooth01 = mouth03Upper.addOrReplaceChild("mouth03Tooth01",
                CubeListBuilder.create().texOffs(105, 17).mirror().addBox(-0.5F, -0.5F, -4.8F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(-1.7F, -5.5F, -0.7F, -0.314159F, -0.279253F, -0.785398F));
        PartDefinition mouth03Tooth02 = mouth03Upper.addOrReplaceChild("mouth03Tooth02",
                CubeListBuilder.create().texOffs(105, 10).addBox(-0.5F, -0.5F, -3F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(0.2F, -5.5F, -0.4F, -0.314159F, 0.279253F, 0.785398F));
        PartDefinition mouth03Tooth03 = mouth03Upper.addOrReplaceChild("mouth03Tooth03",
                CubeListBuilder.create().texOffs(105, 10).mirror().addBox(-0.5F, -0.5F, -3F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(-3.3F, -5.5F, -0.4F, -0.314159F, 0.191986F, -0.956091F));
        PartDefinition mouth03Tooth04 = mouth03Upper.addOrReplaceChild("mouth03Tooth04",
                CubeListBuilder.create().texOffs(105, 10).addBox(-0.5F, -0.5F, -3F, 1F, 1F, 3F),
                PartPose.offsetAndRotation(2.2F, -5.5F, -0.4F, -0.418879F, 0.0872665F, 0.785398F));
        PartDefinition mouth03Tooth05 = mouth03Upper.addOrReplaceChild("mouth03Tooth05",
                CubeListBuilder.create().texOffs(105, 17).mirror().addBox(-0.5F, -0.5F, -3.8F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(3.4F, -5.1F, -0.4F, 0.0872665F, -0.314159F, 0.523599F));
        PartDefinition bodyBase = root.addOrReplaceChild("bodyBase",
                CubeListBuilder.create().texOffs(0, 64).addBox(-7F, 0F, -4F, 14F, 12F, 16F),
                PartPose.offset(0F, 12F, 0F));
        PartDefinition bodyMid = bodyBase.addOrReplaceChild("bodyMid",
                CubeListBuilder.create().texOffs(0, 31).addBox(-6.5F, -16F, -7F, 13F, 18F, 14F),
                PartPose.offsetAndRotation(0F, 3.6F, 4.4F, 0.785398F, 0F, 0F));
        PartDefinition eye19 = bodyMid.addOrReplaceChild("eye19",
                CubeListBuilder.create().texOffs(61, 30).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(-6.7F, -13.3F, 3.9F));
        PartDefinition eye20 = bodyMid.addOrReplaceChild("eye20",
                CubeListBuilder.create().texOffs(61, 30).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(-6.7F, -6.6F, 0.7F));
        PartDefinition eye21 = bodyMid.addOrReplaceChild("eye21",
                CubeListBuilder.create().texOffs(61, 30).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(6.7F, -10.7F, 1.7F));
        PartDefinition lArm01a = bodyMid.addOrReplaceChild("lArm01a",
                CubeListBuilder.create().texOffs(34, 96).addBox(-2.5F, -2.5F, -8.1F, 5F, 5F, 8F),
                PartPose.offsetAndRotation(4F, -11.9F, -2.7F, -0.244346F, -0.366519F, 0F));
        PartDefinition eye13 = lArm01a.addOrReplaceChild("eye13",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(2.6F, -2F, -3.8F));
        PartDefinition eye15 = lArm01a.addOrReplaceChild("eye15",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(2.6F, 1.1F, -7.6F));
        PartDefinition lArm01b = lArm01a.addOrReplaceChild("lArm01b",
                CubeListBuilder.create().texOffs(63, 96).addBox(-2F, -2F, -8F, 4F, 4F, 8F),
                PartPose.offsetAndRotation(0F, 0F, -7.8F, 0.0698132F, 0.0698132F, 0F));
        PartDefinition lArm01c = lArm01b.addOrReplaceChild("lArm01c",
                CubeListBuilder.create().texOffs(93, 97).addBox(-1.5F, -1.5F, -8F, 3F, 3F, 8F),
                PartPose.offsetAndRotation(0F, 0F, -7F, 0.174533F, 0.139626F, 0F));
        PartDefinition eye14 = lArm01c.addOrReplaceChild("eye14",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-1F, -1.2F, -3.8F));
        PartDefinition lArm01d = lArm01c.addOrReplaceChild("lArm01d",
                CubeListBuilder.create().texOffs(1, 114).addBox(-1F, -1F, -9F, 2F, 2F, 9F),
                PartPose.offsetAndRotation(0F, 0F, -7.2F, 0.139626F, 0.139626F, 0F));
        PartDefinition lBackTentacle01a = bodyMid.addOrReplaceChild("lBackTentacle01a",
                CubeListBuilder.create().texOffs(94, 98).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(4.7F, -8.9F, 3.4F, -0.523599F, 0.523599F, -0.279253F));
        PartDefinition lBackTentacle01b = lBackTentacle01a.addOrReplaceChild("lBackTentacle01b",
                CubeListBuilder.create().texOffs(3, 116).addBox(-1F, -1F, 0F, 2F, 2F, 7F),
                PartPose.offsetAndRotation(0F, 0F, 6.3F, -0.418879F, -0.226893F, 0F));
        PartDefinition lBackTentacle01c = lBackTentacle01b.addOrReplaceChild("lBackTentacle01c",
                CubeListBuilder.create().texOffs(16, 114).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 6.6F, -0.139626F, -0.226893F, 0F));
        PartDefinition lBackTentacle02a = bodyMid.addOrReplaceChild("lBackTentacle02a",
                CubeListBuilder.create().texOffs(95, 99).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F),
                PartPose.offsetAndRotation(3.5F, -14.5F, 5.9F, -0.523599F, 0.10472F, 0F));
        PartDefinition lBackTentacle02b = lBackTentacle02a.addOrReplaceChild("lBackTentacle02b",
                CubeListBuilder.create().texOffs(5, 118).addBox(-1F, -1F, 0F, 2F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 5.2F, -0.244346F, -0.0872665F, 0F));
        PartDefinition lBackTentacle02c = lBackTentacle02b.addOrReplaceChild("lBackTentacle02c",
                CubeListBuilder.create().texOffs(17, 115).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 4.7F, 0.15708F, 0.139626F, 0F));
        PartDefinition lBackTentacle02a_1 = bodyMid.addOrReplaceChild("lBackTentacle02a_1",
                CubeListBuilder.create().texOffs(94, 98).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(5.4F, -0.7F, 5.8F, -0.733038F, 0.366519F, 0F));
        PartDefinition lBackTentacle02b_1 = lBackTentacle02a_1.addOrReplaceChild("lBackTentacle02b_1",
                CubeListBuilder.create().texOffs(4, 117).addBox(-1F, -1F, 0F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 6.3F, -0.418879F, -0.0872665F, 0F));
        PartDefinition lBackTentacle02c_1 = lBackTentacle02b_1.addOrReplaceChild("lBackTentacle02c_1",
                CubeListBuilder.create().texOffs(16, 114).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 5.8F, -0.139626F, 0.139626F, 0F));
        PartDefinition lBodyTentacle02a = bodyMid.addOrReplaceChild("lBodyTentacle02a",
                CubeListBuilder.create().texOffs(96, 100).addBox(-1.5F, -1.5F, -5F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(3.5F, -10.4F, -6.8F, 0.0523599F, -0.10472F, 0F));
        PartDefinition lBodyTentacle02b = lBodyTentacle02a.addOrReplaceChild("lBodyTentacle02b",
                CubeListBuilder.create().texOffs(5, 118).addBox(-1F, -1F, -5F, 2F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 0.3F, -4.7F, 0.191986F, 0.0872665F, 0F));
        PartDefinition lBodyTentacle02c = lBodyTentacle02b.addOrReplaceChild("lBodyTentacle02c",
                CubeListBuilder.create().texOffs(17, 115).addBox(-0.5F, -0.5F, -4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, -4.8F, 0.10472F, 0F, 0F));
        PartDefinition lBodyTentacle03a = bodyMid.addOrReplaceChild("lBodyTentacle03a",
                CubeListBuilder.create().texOffs(6, 119).addBox(-1F, -1F, -4F, 2F, 2F, 4F),
                PartPose.offsetAndRotation(4.8F, -7.8F, -6.6F, 0.139626F, -0.436332F, 0F));
        PartDefinition lBodyTentacle03b = lBodyTentacle03a.addOrReplaceChild("lBodyTentacle03b",
                CubeListBuilder.create().texOffs(17, 114).addBox(-0.5F, -0.5F, -5F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(0F, 0F, -3.8F, 0.191986F, 0.261799F, 0F));
        PartDefinition lBodyTentacle04a = bodyMid.addOrReplaceChild("lBodyTentacle04a",
                CubeListBuilder.create().texOffs(6, 119).addBox(-1F, -1F, -4F, 2F, 2F, 4F),
                PartPose.offsetAndRotation(1.5F, -6F, -6.7F, 0.279253F, -0.10472F, 0F));
        PartDefinition lBodyTentacle04b = lBodyTentacle04a.addOrReplaceChild("lBodyTentacle04b",
                CubeListBuilder.create().texOffs(17, 115).addBox(-0.5F, -0.5F, -4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, -3.8F, 0.314159F, 0F, 0F));
        PartDefinition rArm01a = bodyMid.addOrReplaceChild("rArm01a",
                CubeListBuilder.create().texOffs(34, 96).mirror().addBox(-2.5F, -2.5F, -8.1F, 5F, 5F, 8F),
                PartPose.offsetAndRotation(-4F, -11.9F, -2.7F, -0.244346F, 0.366519F, 0F));
        PartDefinition eye18 = rArm01a.addOrReplaceChild("eye18",
                CubeListBuilder.create().texOffs(61, 30).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(-2.6F, 1.7F, -3.4F));
        PartDefinition rArm01b = rArm01a.addOrReplaceChild("rArm01b",
                CubeListBuilder.create().texOffs(63, 96).mirror().addBox(-2F, -2F, -8F, 4F, 4F, 8F),
                PartPose.offsetAndRotation(0F, 0F, -7.8F, 0.0698132F, -0.0698132F, 0F));
        PartDefinition eye16 = rArm01b.addOrReplaceChild("eye16",
                CubeListBuilder.create().texOffs(61, 30).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(-1.6F, -1.9F, -5.1F));
        PartDefinition eye17 = rArm01b.addOrReplaceChild("eye17",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(2F, 1.1F, -8.2F));
        PartDefinition rArm01c = rArm01b.addOrReplaceChild("rArm01c",
                CubeListBuilder.create().texOffs(93, 97).mirror().addBox(-1.5F, -1.5F, -8F, 3F, 3F, 8F),
                PartPose.offsetAndRotation(0F, 0F, -7F, 0.174533F, -0.139626F, 0F));
        PartDefinition rArm01d = rArm01c.addOrReplaceChild("rArm01d",
                CubeListBuilder.create().texOffs(1, 114).mirror().addBox(-1F, -1F, -9F, 2F, 2F, 9F),
                PartPose.offsetAndRotation(0F, 0F, -7.2F, 0.139626F, -0.139626F, 0F));
        PartDefinition rBackTentacle01a = bodyMid.addOrReplaceChild("rBackTentacle01a",
                CubeListBuilder.create().texOffs(94, 98).mirror().addBox(-1.5F, -1.5F, 0F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(-4.7F, -8.9F, 3.4F, -0.523599F, -0.523599F, 0.279253F));
        PartDefinition rBackTentacle01b = rBackTentacle01a.addOrReplaceChild("rBackTentacle01b",
                CubeListBuilder.create().texOffs(3, 116).mirror().addBox(-1F, -1F, 0F, 2F, 2F, 7F),
                PartPose.offsetAndRotation(0F, 0F, 6.3F, -0.418879F, 0.226893F, 0F));
        PartDefinition rBackTentacle01c = rBackTentacle01b.addOrReplaceChild("rBackTentacle01c",
                CubeListBuilder.create().texOffs(16, 114).mirror().addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 6.6F, -0.139626F, 0.226893F, 0F));
        PartDefinition rBackTentacle02a = bodyMid.addOrReplaceChild("rBackTentacle02a",
                CubeListBuilder.create().texOffs(94, 98).mirror().addBox(-1.5F, -1.5F, 0F, 3F, 3F, 7F),
                PartPose.offsetAndRotation(-5.4F, -0.7F, 5.8F, -0.733038F, -0.366519F, 0F));
        PartDefinition rBackTentacle02b = rBackTentacle02a.addOrReplaceChild("rBackTentacle02b",
                CubeListBuilder.create().texOffs(4, 117).mirror().addBox(-1F, -1F, 0F, 2F, 2F, 6F),
                PartPose.offsetAndRotation(0F, 0F, 6.3F, -0.418879F, 0.0872665F, 0F));
        PartDefinition rBackTentacle02c = rBackTentacle02b.addOrReplaceChild("rBackTentacle02c",
                CubeListBuilder.create().texOffs(16, 114).mirror().addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 5.8F, -0.139626F, -0.139626F, 0F));
        PartDefinition rBackTentacle02a_1 = bodyMid.addOrReplaceChild("rBackTentacle02a_1",
                CubeListBuilder.create().texOffs(95, 99).mirror().addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F),
                PartPose.offsetAndRotation(-3.5F, -14.5F, 5.9F, -0.523599F, -0.10472F, 0F));
        PartDefinition rBackTentacle02b_1 = rBackTentacle02a_1.addOrReplaceChild("rBackTentacle02b_1",
                CubeListBuilder.create().texOffs(5, 118).mirror().addBox(-1F, -1F, 0F, 2F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 5.2F, -0.244346F, 0.0872665F, 0F));
        PartDefinition rBackTentacle02c_1 = rBackTentacle02b_1.addOrReplaceChild("rBackTentacle02c_1",
                CubeListBuilder.create().texOffs(17, 115).mirror().addBox(-0.5F, -0.5F, 0F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, 4.7F, 0.15708F, -0.139626F, 0F));
        PartDefinition rBodyTentacle02a = bodyMid.addOrReplaceChild("rBodyTentacle02a",
                CubeListBuilder.create().texOffs(96, 100).mirror().addBox(-1.5F, -1.5F, -5F, 3F, 3F, 5F),
                PartPose.offsetAndRotation(-3.5F, -10.4F, -6.8F, 0.0523599F, 0.10472F, 0F));
        PartDefinition rBodyTentacle02b = rBodyTentacle02a.addOrReplaceChild("rBodyTentacle02b",
                CubeListBuilder.create().texOffs(5, 118).mirror().addBox(-1F, -1F, -5F, 2F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 0.3F, -4.7F, 0.191986F, -0.0872665F, 0F));
        PartDefinition rBodyTentacle02c = rBodyTentacle02b.addOrReplaceChild("rBodyTentacle02c",
                CubeListBuilder.create().texOffs(17, 115).mirror().addBox(-0.5F, -0.5F, -4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, -4.8F, 0.10472F, 0F, 0F));
        PartDefinition rBodyTentacle03a = bodyMid.addOrReplaceChild("rBodyTentacle03a",
                CubeListBuilder.create().texOffs(6, 119).mirror().addBox(-1F, -1F, -4F, 2F, 2F, 4F),
                PartPose.offsetAndRotation(-4.8F, -7.8F, -6.6F, 0.139626F, 0.436332F, 0F));
        PartDefinition rBodyTentacle03b = rBodyTentacle03a.addOrReplaceChild("rBodyTentacle03b",
                CubeListBuilder.create().texOffs(17, 114).mirror().addBox(-0.5F, -0.5F, -5F, 1F, 1F, 5F),
                PartPose.offsetAndRotation(0F, 0F, -3.8F, 0.191986F, -0.261799F, 0F));
        PartDefinition rBodyTentacle04a = bodyMid.addOrReplaceChild("rBodyTentacle04a",
                CubeListBuilder.create().texOffs(6, 119).mirror().addBox(-1F, -1F, -4F, 2F, 2F, 4F),
                PartPose.offsetAndRotation(-1.5F, -6F, -6.7F, 0.279253F, 0.10472F, 0F));
        PartDefinition rBodyTentacle04b = rBodyTentacle04a.addOrReplaceChild("rBodyTentacle04b",
                CubeListBuilder.create().texOffs(17, 115).mirror().addBox(-0.5F, -0.5F, -4F, 1F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 0F, -3.8F, 0.314159F, 0F, 0F));
        PartDefinition lBodyTentacle01a = bodyBase.addOrReplaceChild("lBodyTentacle01a",
                CubeListBuilder.create().texOffs(63, 96).addBox(-2F, -2F, -8F, 4F, 4F, 8F),
                PartPose.offsetAndRotation(4.8F, 4.1F, 0.7F, 0.366519F, -0.785398F, 0F));
        PartDefinition eye22 = lBodyTentacle01a.addOrReplaceChild("eye22",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(1.6F, -1.7F, -3.4F));
        PartDefinition lBodyTentacle01b = lBodyTentacle01a.addOrReplaceChild("lBodyTentacle01b",
                CubeListBuilder.create().texOffs(93, 97).addBox(-1.5F, -1.5F, -8F, 3F, 3F, 8F),
                PartPose.offsetAndRotation(0F, 0F, -7F, 0.0523599F, 0.366519F, 0F));
        PartDefinition lBodyTentacle01c = lBodyTentacle01b.addOrReplaceChild("lBodyTentacle01c",
                CubeListBuilder.create().texOffs(1, 114).addBox(-1F, -1F, -9F, 2F, 2F, 9F),
                PartPose.offsetAndRotation(0F, 0F, -7.2F, 0.453786F, -0.0872665F, 0F));
        PartDefinition lHindTentacle01a = bodyBase.addOrReplaceChild("lHindTentacle01a",
                CubeListBuilder.create().texOffs(0, 96).addBox(-3F, -3F, 0F, 6F, 6F, 10F),
                PartPose.offsetAndRotation(4.1F, 6.7F, 4.9F, -0.139626F, 0.20944F, 0F));
        PartDefinition lHindTentacle01b = lHindTentacle01a.addOrReplaceChild("lHindTentacle01b",
                CubeListBuilder.create().texOffs(34, 96).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 8F),
                PartPose.offsetAndRotation(0F, 0.4F, 9.5F, 0F, -0.139626F, 0F));
        PartDefinition eye25 = lHindTentacle01b.addOrReplaceChild("eye25",
                CubeListBuilder.create().texOffs(61, 30).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0.8F, -2.8F, 3.8F));
        PartDefinition lHindTentacle01c = lHindTentacle01b.addOrReplaceChild("lHindTentacle01c",
                CubeListBuilder.create().texOffs(63, 96).addBox(-2F, -2F, 0F, 4F, 4F, 8F),
                PartPose.offsetAndRotation(0F, 0.4F, 7.5F, 0.139626F, -0.0698132F, 0F));
        PartDefinition lHindTentacle01d = lHindTentacle01c.addOrReplaceChild("lHindTentacle01d",
                CubeListBuilder.create().texOffs(92, 96).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 9F),
                PartPose.offsetAndRotation(0F, 0.4F, 7.6F, 0F, -0.0523599F, 0F));
        PartDefinition lHindTentacle01e = lHindTentacle01d.addOrReplaceChild("lHindTentacle01e",
                CubeListBuilder.create().texOffs(0, 113).addBox(-1F, -1F, 0F, 2F, 2F, 10F),
                PartPose.offsetAndRotation(0F, 0.4F, 8.9F, 0F, 0.0698132F, 0F));
        PartDefinition lHindTentacle02a = bodyBase.addOrReplaceChild("lHindTentacle02a",
                CubeListBuilder.create().texOffs(0, 96).addBox(-3F, -3F, 0F, 6F, 6F, 10F),
                PartPose.offsetAndRotation(4.2F, 9.5F, -1.9F, 0F, 0.523599F, 0F));
        PartDefinition lHindTentacle02b = lHindTentacle02a.addOrReplaceChild("lHindTentacle02b",
                CubeListBuilder.create().texOffs(34, 96).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 8F),
                PartPose.offsetAndRotation(0F, 0.4F, 9.5F, 0F, -0.10472F, 0F));
        PartDefinition eye23 = lHindTentacle02b.addOrReplaceChild("eye23",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(2.1F, -2.5F, 3.5F));
        PartDefinition lHindTentacle02c = lHindTentacle02b.addOrReplaceChild("lHindTentacle02c",
                CubeListBuilder.create().texOffs(63, 96).addBox(-2F, -2F, 0F, 4F, 4F, 8F),
                PartPose.offsetAndRotation(0F, 0.4F, 7.5F, 0F, -0.349066F, 0F));
        PartDefinition lHindTentacle02d = lHindTentacle02c.addOrReplaceChild("lHindTentacle02d",
                CubeListBuilder.create().texOffs(92, 96).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 9F),
                PartPose.offsetAndRotation(0F, 0.4F, 7.6F, 0F, -0.0698132F, 0F));
        PartDefinition eye24 = lHindTentacle02d.addOrReplaceChild("eye24",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(1.6F, -0.2F, 3.6F));
        PartDefinition lHindTentacle02e = lHindTentacle02d.addOrReplaceChild("lHindTentacle02e",
                CubeListBuilder.create().texOffs(0, 113).addBox(-1F, -1F, 0F, 2F, 2F, 10F),
                PartPose.offsetAndRotation(0F, 0.4F, 8.9F, 0F, 0.0698132F, 0F));
        PartDefinition lHindTentacle03a = bodyBase.addOrReplaceChild("lHindTentacle03a",
                CubeListBuilder.create().texOffs(63, 96).addBox(-2F, -2F, 0F, 4F, 4F, 8F),
                PartPose.offsetAndRotation(4.2F, 10F, -3.5F, 0F, 1.0472F, 0F));
        PartDefinition lHindTentacle03 = lHindTentacle03a.addOrReplaceChild("lHindTentacle03",
                CubeListBuilder.create().texOffs(66, 99).addBox(-2F, -2F, -3.5F, 4F, 4F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.785398F, 0F));
        PartDefinition lHindTentacle03b = lHindTentacle03a.addOrReplaceChild("lHindTentacle03b",
                CubeListBuilder.create().texOffs(92, 96).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 9F),
                PartPose.offsetAndRotation(0F, 0.4F, 7.2F, 0F, -0.523599F, 0F));
        PartDefinition lHindTentacle03c = lHindTentacle03b.addOrReplaceChild("lHindTentacle03c",
                CubeListBuilder.create().texOffs(0, 113).addBox(-1F, -1F, 0F, 2F, 2F, 10F),
                PartPose.offsetAndRotation(0F, 0.4F, 8.6F, 0F, -0.261799F, 0F));
        PartDefinition rBodyTentacle01a = bodyBase.addOrReplaceChild("rBodyTentacle01a",
                CubeListBuilder.create().texOffs(63, 96).mirror().addBox(-2F, -2F, -8F, 4F, 4F, 8F),
                PartPose.offsetAndRotation(-4.8F, 4.1F, 0.7F, 0.366519F, 0.785398F, 0F));
        PartDefinition rBodyTentacle01b = rBodyTentacle01a.addOrReplaceChild("rBodyTentacle01b",
                CubeListBuilder.create().texOffs(93, 97).mirror().addBox(-1.5F, -1.5F, -8F, 3F, 3F, 8F),
                PartPose.offsetAndRotation(0F, 0F, -7F, 0.0523599F, -0.366519F, 0F));
        PartDefinition rBodyTentacle01c = rBodyTentacle01b.addOrReplaceChild("rBodyTentacle01c",
                CubeListBuilder.create().texOffs(1, 114).mirror().addBox(-1F, -1F, -9F, 2F, 2F, 9F),
                PartPose.offsetAndRotation(0F, 0F, -7.2F, 0.453786F, 0.0872665F, 0F));
        PartDefinition rHindTentacle01a = bodyBase.addOrReplaceChild("rHindTentacle01a",
                CubeListBuilder.create().texOffs(0, 96).mirror().addBox(-3F, -3F, 0F, 6F, 6F, 10F),
                PartPose.offsetAndRotation(-4.1F, 6.7F, 4.9F, -0.139626F, -0.20944F, 0F));
        PartDefinition rHindTentacle01b = rHindTentacle01a.addOrReplaceChild("rHindTentacle01b",
                CubeListBuilder.create().texOffs(34, 96).mirror().addBox(-2.5F, -2.5F, 0F, 5F, 5F, 8F),
                PartPose.offsetAndRotation(0F, 0.4F, 9.5F, 0F, 0.139626F, 0F));
        PartDefinition rHindTentacle01c = rHindTentacle01b.addOrReplaceChild("rHindTentacle01c",
                CubeListBuilder.create().texOffs(63, 96).mirror().addBox(-2F, -2F, 0F, 4F, 4F, 8F),
                PartPose.offsetAndRotation(0F, 0.4F, 7.5F, 0.139626F, 0.0698132F, 0F));
        PartDefinition eye29 = rHindTentacle01c.addOrReplaceChild("eye29",
                CubeListBuilder.create().texOffs(61, 30).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(-1F, -2F, 0.7F));
        PartDefinition rHindTentacle01d = rHindTentacle01c.addOrReplaceChild("rHindTentacle01d",
                CubeListBuilder.create().texOffs(92, 96).mirror().addBox(-1.5F, -1.5F, 0F, 3F, 3F, 9F),
                PartPose.offsetAndRotation(0F, 0.4F, 7.6F, 0F, 0.0523599F, 0F));
        PartDefinition eye30 = rHindTentacle01d.addOrReplaceChild("eye30",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-0.1F, -1.8F, 3.8F));
        PartDefinition rHindTentacle01e = rHindTentacle01d.addOrReplaceChild("rHindTentacle01e",
                CubeListBuilder.create().texOffs(0, 113).mirror().addBox(-1F, -1F, 0F, 2F, 2F, 10F),
                PartPose.offsetAndRotation(0F, 0.4F, 8.9F, 0F, -0.0698132F, 0F));
        PartDefinition rHindTentacle02a = bodyBase.addOrReplaceChild("rHindTentacle02a",
                CubeListBuilder.create().texOffs(0, 96).mirror().addBox(-3F, -3F, 0F, 6F, 6F, 10F),
                PartPose.offsetAndRotation(-4.2F, 9.5F, -1.9F, 0F, -0.523599F, 0F));
        PartDefinition rHindTentacle02b = rHindTentacle02a.addOrReplaceChild("rHindTentacle02b",
                CubeListBuilder.create().texOffs(34, 96).mirror().addBox(-2.5F, -2.5F, 0F, 5F, 5F, 8F),
                PartPose.offsetAndRotation(0F, 0.4F, 9.5F, 0F, 0.10472F, 0F));
        PartDefinition rHindTentacle02c = rHindTentacle02b.addOrReplaceChild("rHindTentacle02c",
                CubeListBuilder.create().texOffs(63, 96).mirror().addBox(-2F, -2F, 0F, 4F, 4F, 8F),
                PartPose.offsetAndRotation(0F, 0.4F, 7.5F, 0F, 0.349066F, 0F));
        PartDefinition eye31 = rHindTentacle02c.addOrReplaceChild("eye31",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-1.5F, -1.8F, 3.8F));
        PartDefinition rHindTentacle02d = rHindTentacle02c.addOrReplaceChild("rHindTentacle02d",
                CubeListBuilder.create().texOffs(92, 96).mirror().addBox(-1.5F, -1.5F, 0F, 3F, 3F, 9F),
                PartPose.offsetAndRotation(0F, 0.4F, 7.6F, 0F, 0.0698132F, 0F));
        PartDefinition rHindTentacle02e = rHindTentacle02d.addOrReplaceChild("rHindTentacle02e",
                CubeListBuilder.create().texOffs(0, 113).mirror().addBox(-1F, -1F, 0F, 2F, 2F, 10F),
                PartPose.offsetAndRotation(0F, 0.4F, 8.9F, 0F, -0.0698132F, 0F));
        PartDefinition rHindTentacle03a = bodyBase.addOrReplaceChild("rHindTentacle03a",
                CubeListBuilder.create().texOffs(63, 96).mirror().addBox(-2F, -2F, 0F, 4F, 4F, 8F),
                PartPose.offsetAndRotation(-4.2F, 10F, -3.5F, 0F, -1.0472F, 0F));
        PartDefinition rHindTentacle03 = rHindTentacle03a.addOrReplaceChild("rHindTentacle03",
                CubeListBuilder.create().texOffs(66, 99).mirror().addBox(-2F, -2F, -3.5F, 4F, 4F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.785398F, 0F));
        PartDefinition rHindTentacle03b = rHindTentacle03a.addOrReplaceChild("rHindTentacle03b",
                CubeListBuilder.create().texOffs(92, 96).mirror().addBox(-1.5F, -1.5F, 0F, 3F, 3F, 9F),
                PartPose.offsetAndRotation(0F, 0.4F, 7.2F, 0F, 0.523599F, 0F));
        PartDefinition eye32 = rHindTentacle03b.addOrReplaceChild("eye32",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-1.1F, -1.2F, 3.4F));
        PartDefinition rHindTentacle03c = rHindTentacle03b.addOrReplaceChild("rHindTentacle03c",
                CubeListBuilder.create().texOffs(0, 113).mirror().addBox(-1F, -1F, 0F, 2F, 2F, 10F),
                PartPose.offsetAndRotation(0F, 0.4F, 8.6F, 0F, 0.261799F, 0F));
        PartDefinition tail01a = bodyBase.addOrReplaceChild("tail01a",
                CubeListBuilder.create().texOffs(0, 96).addBox(-3F, -3F, 0F, 6F, 6F, 10F),
                PartPose.offsetAndRotation(0F, 3.7F, 11.3F, -0.279253F, 0F, 0F));
        PartDefinition eye28 = tail01a.addOrReplaceChild("eye28",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-0.9F, -3.3F, 3.8F));
        PartDefinition tail01b = tail01a.addOrReplaceChild("tail01b",
                CubeListBuilder.create().texOffs(34, 96).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 8F),
                PartPose.offsetAndRotation(0F, 0.4F, 9.5F, -0.0698132F, 0F, 0F));
        PartDefinition eye27 = tail01b.addOrReplaceChild("eye27",
                CubeListBuilder.create().texOffs(75, 30).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(-2F, -2.5F, 3.8F));
        PartDefinition tail01c = tail01b.addOrReplaceChild("tail01c",
                CubeListBuilder.create().texOffs(63, 96).addBox(-2F, -2F, 0F, 4F, 4F, 8F),
                PartPose.offsetAndRotation(0F, 0.4F, 7.5F, 0.279253F, 0F, 0F));
        PartDefinition eye26 = tail01c.addOrReplaceChild("eye26",
                CubeListBuilder.create().texOffs(61, 30).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(1F, -2F, 3.8F));
        PartDefinition tail01d = tail01c.addOrReplaceChild("tail01d",
                CubeListBuilder.create().texOffs(92, 96).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 9F),
                PartPose.offsetAndRotation(0F, 0.4F, 7.6F, 0.0872665F, 0F, 0F));
        PartDefinition tail01e = tail01d.addOrReplaceChild("tail01e",
                CubeListBuilder.create().texOffs(0, 113).addBox(-1F, -1F, 0F, 2F, 2F, 10F),
                PartPose.offset(0F, 0.4F, 8.9F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    this.headJoint.yRot = netHeadYaw / (180F / (float)Math.PI);
    this.headJoint.xRot = headPitch / (180F / (float)Math.PI);
    this.mouth01Upper.xRot = -Mth.cos(ageInTicks * 0.25F) * 0.2F + 0.25F;
    this.mouth01Upper.yRot = 0.0F;
    this.mouth01Lower.xRot = 0.2617993877991494F + (Mth.cos(ageInTicks * 0.25F) * 0.2F + 0.25F) * 2;
    this.mouth01Lower.yRot = 0.0F;
    this.mouth02Upper.xRot = -Mth.cos(ageInTicks * 0.23F) * 0.2F + 0.25F;
    this.mouth02Upper.yRot = 0.0F;
    this.mouth02Lower.xRot = 0.2617993877991494F + (Mth.cos(ageInTicks * 0.23F) * 0.2F + 0.25F) * 2;
    this.mouth02Lower.yRot = 0.0F;
    this.mouth03Upper.xRot = -Mth.cos(ageInTicks * 0.27F) * 0.2F + 0.25F;
    this.mouth03Upper.yRot = 0.0F;
    this.mouth03Lower.xRot = 0.2617993877991494F + (Mth.cos(ageInTicks * 0.27F) * 0.2F + 0.25F) * 2;
    this.mouth03Lower.yRot = 0.0F;
    float animation = Mth.sin((limbSwing * 0.4F + 2) * 1.5F) * 0.3F * limbSwingAmount * 0.3F;
    float flap = Mth.sin(ageInTicks * 0.2F) * 0.3F;
    float flap2 = Mth.cos(ageInTicks * 0.2F) * 0.4F;
    this.lHindTentacle01a.yRot = flap *0.05F + 0.1f + animation * 0.4f;// + 0.20943951023931953F
    this.lHindTentacle01b.yRot = this.lHindTentacle01a.yRot * 1.5F - 0.1f;
    this.lHindTentacle01c.yRot = this.lHindTentacle01b.yRot * 1.75F - 0.1f;
    this.lHindTentacle01d.yRot = this.lHindTentacle01c.yRot * 2F;
    this.lHindTentacle01e.yRot = this.lHindTentacle01d.yRot * 2.25F;
    this.lHindTentacle02a.yRot = flap *0.05F + 0.3f + animation * 0.4f;// + 0.20943951023931953F
    this.lHindTentacle02b.yRot = this.lHindTentacle02a.yRot * 1.5F - 0.35f;
    this.lHindTentacle02c.yRot = this.lHindTentacle02b.yRot * 1.65F - 0.2f;
    this.lHindTentacle02d.yRot = this.lHindTentacle02c.yRot * 1.8F - 0.1f;
    this.lHindTentacle02e.yRot = this.lHindTentacle02d.yRot * 2.05F;
    this.lHindTentacle03a.yRot = flap *0.05F + 0.9f + animation * 0.4f;// + 0.20943951023931953F
    this.lHindTentacle03b.yRot = this.lHindTentacle03a.yRot * 1.5F - 1.7f;
    this.lHindTentacle03c.yRot = this.lHindTentacle03b.yRot * 1.75F + 0.3f;
    this.rHindTentacle01a.yRot = flap *0.05F - 0.1f + animation * 0.4f;// + 0.20943951023931953F
    this.rHindTentacle01b.yRot = this.rHindTentacle01a.yRot * 1.5F + 0.1f;
    this.rHindTentacle01c.yRot = this.rHindTentacle01b.yRot * 1.75F + 0.1f;
    this.rHindTentacle01d.yRot = this.rHindTentacle01c.yRot * 2F;
    this.rHindTentacle01e.yRot = this.rHindTentacle01d.yRot * 2.25F;
    this.rHindTentacle02a.yRot = flap *0.05F - 0.3f + animation * 0.4f;// + 0.20943951023931953F
    this.rHindTentacle02b.yRot = this.rHindTentacle02a.yRot * 1.5F + 0.35f;
    this.rHindTentacle02c.yRot = this.rHindTentacle02b.yRot * 1.65F + 0.2f;
    this.rHindTentacle02d.yRot = this.rHindTentacle02c.yRot * 1.8F + 0.1f;
    this.rHindTentacle02e.yRot = this.rHindTentacle02d.yRot * 2.05F;
    this.rHindTentacle03a.yRot = flap *0.05F - 0.9f + animation * 0.4f;// + 0.20943951023931953F
    this.rHindTentacle03b.yRot = this.rHindTentacle03a.yRot * 1.5F + 1.7f;
    this.rHindTentacle03c.yRot = this.rHindTentacle03b.yRot * 1.75F - 0.3f;
    this.tail01a.yRot = flap *0.1F + animation * 0.4f;// + 0.20943951023931953F
    this.tail01b.yRot = this.tail01a.yRot * 1.5F;
    this.tail01c.yRot = this.tail01b.yRot * 1.75F;
    this.tail01d.yRot = this.tail01c.yRot * 2F;
    this.tail01e.yRot = this.tail01d.yRot * 2.25F;
    this.lBackTentacle01a.yRot = flap *0.2F + animation * 0.5f;// + 0.5235987755982988F
    this.lBackTentacle01b.yRot = this.lBackTentacle01a.yRot * 1.5F;
    this.lBackTentacle01c.yRot = this.lBackTentacle01b.yRot * 1.75F;
    this.lBackTentacle01a.xRot = -0.13962634015954636F - flap2 * 0.5F;
    this.lBackTentacle01b.xRot = -0.41887902047863906F - flap2 * 0.75F;
    this.lBackTentacle01c.xRot = -0.13962634015954636F - flap2 * 1F;
    this.lBackTentacle02a.yRot = flap *0.2F + animation * 0.5f;// + 0.5235987755982988F
    this.lBackTentacle02b.yRot = this.lBackTentacle02a.yRot * 1.5F;
    this.lBackTentacle02c.yRot = this.lBackTentacle02b.yRot * 1.75F;
    this.lBackTentacle02a.xRot = -0.5235987755982988F - flap2 * 0.5F;
    this.lBackTentacle02b.xRot = -0.24434609527920614F - flap2 * 0.75F;
    this.lBackTentacle02c.xRot = 0.15707963267948966F - flap2 * 1F;
    this.lBackTentacle02a_1.yRot = flap *0.2F + animation * 0.5f;// + 0.5235987755982988F
    this.lBackTentacle02b_1.yRot = this.lBackTentacle02a_1.yRot * 1.5F;
    this.lBackTentacle02c_1.yRot = this.lBackTentacle02b_1.yRot * 1.75F;
    this.lBackTentacle02a_1.xRot = -0.7330382858376184F - flap2 * 0.5F;
    this.lBackTentacle02b_1.xRot = -0.41887902047863906F - flap2 * 0.75F;
    this.lBackTentacle02c_1.xRot = -0.13962634015954636F - flap2 * 1F;
    this.rBackTentacle01a.yRot = -flap *0.2F + animation * 0.5f;// + 0.5235987755982988F
    this.rBackTentacle01b.yRot = this.rBackTentacle01a.yRot * 1.5F;
    this.rBackTentacle01c.yRot = this.rBackTentacle01b.yRot * 1.75F;
    this.rBackTentacle01a.xRot = -0.13962634015954636F - flap2 * 0.5F;
    this.rBackTentacle01b.xRot = -0.41887902047863906F - flap2 * 0.75F;
    this.rBackTentacle01c.xRot = -0.13962634015954636F - flap2 * 1F;
    this.rBackTentacle02a.yRot = -flap *0.2F + animation * 0.5f;// + 0.5235987755982988F
    this.rBackTentacle02b.yRot = this.rBackTentacle02a.yRot * 1.5F;
    this.rBackTentacle02c.yRot = this.rBackTentacle02b.yRot * 1.75F;
    this.rBackTentacle02a.xRot = -0.7330382858376184F - flap2 * 0.5F;
    this.rBackTentacle02b.xRot = -0.41887902047863906F - flap2 * 0.75F;
    this.rBackTentacle02c.xRot = -0.13962634015954636F - flap2 * 1F;
    this.rBackTentacle02a_1.yRot = -flap *0.2F + animation * 0.5f;// + 0.5235987755982988F
    this.rBackTentacle02b_1.yRot = this.rBackTentacle02a_1.yRot * 1.5F;
    this.rBackTentacle02c_1.yRot = this.rBackTentacle02b_1.yRot * 1.75F;
    this.rBackTentacle02a_1.xRot = -0.5235987755982988F - flap2 * 0.5F;
    this.rBackTentacle02b_1.xRot = -0.24434609527920614F - flap2 * 0.75F;
    this.rBackTentacle02c_1.xRot = 0.15707963267948966F - flap2 * 1F;
    this.rArm01a.xRot = -0.24434609527920614F + Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.lArm01a.xRot = -0.24434609527920614F + Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.lArm01a.yRot = flap *0.1F - 0.3f;// + 0.20943951023931953F
    this.lArm01b.yRot = this.lArm01a.yRot * 1.5F + 0.36f;
    this.lArm01c.yRot = this.lArm01b.yRot * 1.75F + 0.2f;
    this.lArm01d.yRot = this.lArm01c.yRot * 2F + 0.1f;
    this.rArm01a.yRot = -flap *0.1F + 0.3f;// + 0.20943951023931953F
    this.rArm01b.yRot = this.rArm01a.yRot * 1.5F - 0.36f;
    this.rArm01c.yRot = this.rArm01b.yRot * 1.75F - 0.2f;
    this.rArm01d.yRot = this.rArm01c.yRot * 2F - 0.1f;
    this.rArm01a.zRot = 0.0F;
    this.lArm01a.zRot = 0.0F;
    this.rBodyTentacle01a.xRot = 0.3665191429188092F + Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.lBodyTentacle01a.xRot = 0.3665191429188092F + Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.rBodyTentacle01a.yRot = -flap *0.1F + 0.78f;// + 0.20943951023931953F
    this.rBodyTentacle01b.yRot = this.rBodyTentacle01a.yRot * 1.5F - 1.26f;
    this.rBodyTentacle01c.yRot = this.rBodyTentacle01b.yRot * 1.75F + 0.1f;
    this.lBodyTentacle01a.yRot = flap *0.1F - 0.78f;// + 0.20943951023931953F
    this.lBodyTentacle01b.yRot = this.lBodyTentacle01a.yRot * 1.5F + 1.26f;
    this.lBodyTentacle01c.yRot = this.lBodyTentacle01b.yRot * 1.75F - 0.1f;
    this.rBodyTentacle01a.zRot = 0.0F;
    this.lBodyTentacle01a.zRot = 0.0F;
    this.lBodyTentacle02a.yRot = flap *0.2F + animation;// + 0.20943951023931953F
    this.lBodyTentacle02b.yRot = this.lBodyTentacle02a.yRot * 1.5F;
    this.lBodyTentacle02c.yRot = this.lBodyTentacle02b.yRot * 1.75F;
    this.lBodyTentacle03a.yRot = -flap *0.3F - 0.4f + 0.05f + animation;// + 0.20943951023931953F
    this.lBodyTentacle03b.yRot = this.lBodyTentacle03a.yRot * 1.5F + 0.8f;
    this.lBodyTentacle04a.yRot = -flap *0.4F - 0.08f + animation;// + 0.20943951023931953F
    this.lBodyTentacle04b.yRot = this.lBodyTentacle04a.yRot * 1.5F;
    this.rBodyTentacle02a.yRot = -flap *0.2F + animation;// + 0.20943951023931953F
    this.rBodyTentacle02b.yRot = this.rBodyTentacle02a.yRot * 1.5F;
    this.rBodyTentacle02c.yRot = this.rBodyTentacle02b.yRot * 1.75F;
    this.rBodyTentacle03a.yRot = flap *0.3F + 0.4f - 0.07f + animation;// + 0.20943951023931953F
    this.rBodyTentacle03b.yRot = this.rBodyTentacle03a.yRot * 1.5F - 0.8f;
    this.rBodyTentacle04a.yRot = flap *0.4F + 0.03f + animation;// + 0.20943951023931953F
    this.rBodyTentacle04b.yRot = this.rBodyTentacle04a.yRot * 1.5F;
    float f6;
    float f7;
    if (this.attackTime > -9990.0F)
    {
    f6 = this.attackTime;
    f6 = 1.0F - this.attackTime;
    f6 *= f6;
    f6 *= f6;
    f6 = 1.0F - f6;
    f7 = Mth.sin(f6 * (float)Math.PI);
    float f8 = Mth.sin(this.attackTime * (float)Math.PI) * -(this.headJoint.xRot - 0.7F) * 0.75F;
    this.rArm01a.xRot = (float)(this.rArm01a.xRot + (f7 * 1.2D +  f8));
    this.rBodyTentacle01a.xRot = (float)(this.rBodyTentacle01a.xRot + (f7 * 1.2D + f8));
    this.rArm01a.zRot = Mth.sin(this.attackTime * (float)Math.PI) * -0.4F;
    this.rBodyTentacle01a.zRot = Mth.sin(this.attackTime * (float)Math.PI) * -0.4F;
    this.lArm01a.xRot = (float)(this.lArm01a.xRot + (f7 * 1.2D + f8));
    this.lBodyTentacle01a.xRot = (float)(this.lBodyTentacle01a.xRot + (f7 * 1.2D + f8));
    this.lArm01a.zRot = Mth.sin(this.attackTime * (float)Math.PI) * 0.4F;
    this.lBodyTentacle01a.zRot = Mth.sin(this.attackTime * (float)Math.PI) * 0.4F;
    }
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
