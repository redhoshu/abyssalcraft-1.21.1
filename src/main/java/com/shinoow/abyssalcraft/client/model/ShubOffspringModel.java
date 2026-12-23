package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.common.entity.EntityShubOffspring;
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
 * ShubOffspringModel：由 1.12 模型 ModelShubOffspring.java 自动转换（128x64 贴图）。
 */
public class ShubOffspringModel<T extends Entity> extends EntityModel<T> {

    private final ModelPart root;
// ---- fields ----
    private final ModelPart body01;
    private final ModelPart body02;
    private final ModelPart fur01;
    private final ModelPart fur02;
    private final ModelPart fur03;
    private final ModelPart fur04;
    private final ModelPart head;
    private final ModelPart headJoint;
    private final ModelPart jawLower;
    private final ModelPart jawUpper01;
    private final ModelPart jawUpper02;
    private final ModelPart lEar;
    private final ModelPart lHorn01;
    private final ModelPart lHorn02;
    private final ModelPart lHorn03a;
    private final ModelPart lHorn03b;
    private final ModelPart lHorn03c;
    private final ModelPart lHorn03d;
    private final ModelPart lHorn04;
    private final ModelPart lLeg01Fur;
    private final ModelPart lLeg01Hoof;
    private final ModelPart lLeg01HoofClaw01;
    private final ModelPart lLeg01HoofClaw02;
    private final ModelPart lLeg01HoofClaw03;
    private final ModelPart lLeg01HoofClaw03_1;
    private final ModelPart lLeg01HoofClaw04;
    private final ModelPart lLeg01a;
    private final ModelPart lLeg01b;
    private final ModelPart lLeg01c;
    private final ModelPart lLeg02Hoof;
    private final ModelPart lLeg02HoofClaw01;
    private final ModelPart lLeg02HoofClaw02;
    private final ModelPart lLeg02HoofClaw03;
    private final ModelPart lLeg02HoofClaw04;
    private final ModelPart lLeg02a;
    private final ModelPart lLeg02b;
    private final ModelPart lLeg02c;
    private final ModelPart lLeg0Fur;
    private final ModelPart lTentacle01a;
    private final ModelPart lTentacle01b01;
    private final ModelPart lTentacle01b02;
    private final ModelPart lTentacle01b03;
    private final ModelPart lTentacle01b04;
    private final ModelPart lTentacle01c;
    private final ModelPart lTentacle02b01;
    private final ModelPart lTentacle02b02;
    private final ModelPart lTentacle02b03;
    private final ModelPart lTentacle02b04;
    private final ModelPart lTentacle02c;
    private final ModelPart lspike01a;
    private final ModelPart lspike01b;
    private final ModelPart lspike01c;
    private final ModelPart lspike01d;
    private final ModelPart lspike02a;
    private final ModelPart lspike02b;
    private final ModelPart lspike02c;
    private final ModelPart lspike02d;
    private final ModelPart lspike03a;
    private final ModelPart lspike03b;
    private final ModelPart lspike03c;
    private final ModelPart lspike03d;
    private final ModelPart lspike04a;
    private final ModelPart lspike04b;
    private final ModelPart lspike04c;
    private final ModelPart lspike04d;
    private final ModelPart lspike05a;
    private final ModelPart lspike05b;
    private final ModelPart lspike05c;
    private final ModelPart lspike05d;
    private final ModelPart lspike06a;
    private final ModelPart lspike06b;
    private final ModelPart lspike06c;
    private final ModelPart lspike06d;
    private final ModelPart neck;
    private final ModelPart rEar;
    private final ModelPart rHorn01;
    private final ModelPart rHorn02;
    private final ModelPart rHorn03a;
    private final ModelPart rHorn03b;
    private final ModelPart rHorn03c;
    private final ModelPart rHorn03d;
    private final ModelPart rHorn04;
    private final ModelPart rLeg01Fur;
    private final ModelPart rLeg01Hoof;
    private final ModelPart rLeg01HoofClaw01;
    private final ModelPart rLeg01HoofClaw02;
    private final ModelPart rLeg01HoofClaw04;
    private final ModelPart rLeg01a;
    private final ModelPart rLeg01b;
    private final ModelPart rLeg01c;
    private final ModelPart rTentacle01a;
    private final ModelPart rTentacle01b01;
    private final ModelPart rTentacle01b02;
    private final ModelPart rTentacle01b03;
    private final ModelPart rTentacle01b04;
    private final ModelPart rTentacle01c;
    private final ModelPart rTentacle02b01;
    private final ModelPart rTentacle02b02;
    private final ModelPart rTentacle02b03;
    private final ModelPart rTentacle02b04;
    private final ModelPart rTentacle02c;
    private final ModelPart rspike01a;
    private final ModelPart rspike01b;
    private final ModelPart rspike01c;
    private final ModelPart rspike01d;
    private final ModelPart rspike02a;
    private final ModelPart rspike02b;
    private final ModelPart rspike02c;
    private final ModelPart rspike02d;
    private final ModelPart rspike03a;
    private final ModelPart rspike03b;
    private final ModelPart rspike03c;
    private final ModelPart rspike03d;
    private final ModelPart rspike04a;
    private final ModelPart rspike04b;
    private final ModelPart rspike04c;
    private final ModelPart rspike04d;
    private final ModelPart rspike05a;
    private final ModelPart rspike05b;
    private final ModelPart rspike05c;
    private final ModelPart rspike05d;
    private final ModelPart rspike06a;
    private final ModelPart rspike06b;
    private final ModelPart rspike06c;
    private final ModelPart rspike06d;
    private final ModelPart snout;

    public ShubOffspringModel(ModelPart root) {
        this.root = root;
        this.body01 = root.getChild("body01");
        this.body02 = root.getChild("body01").getChild("body02");
        this.fur01 = root.getChild("body01").getChild("fur01");
        this.fur02 = root.getChild("body01").getChild("fur02");
        this.fur03 = root.getChild("body01").getChild("fur03");
        this.fur04 = root.getChild("body01").getChild("fur04");
        this.head = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head");
        this.headJoint = root.getChild("body01").getChild("body02").getChild("headJoint");
        this.jawLower = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("jawLower");
        this.jawUpper01 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("jawUpper01");
        this.jawUpper02 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("jawUpper01").getChild("jawUpper02");
        this.lEar = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("lEar");
        this.lHorn01 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("lHorn01");
        this.lHorn02 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("lHorn01").getChild("lHorn02");
        this.lHorn03a = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("lHorn01").getChild("lHorn02").getChild("lHorn03a");
        this.lHorn03b = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("lHorn01").getChild("lHorn02").getChild("lHorn03a").getChild("lHorn03b");
        this.lHorn03c = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("lHorn01").getChild("lHorn02").getChild("lHorn03a").getChild("lHorn03c");
        this.lHorn03d = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("lHorn01").getChild("lHorn02").getChild("lHorn03a").getChild("lHorn03d");
        this.lHorn04 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("lHorn01").getChild("lHorn02").getChild("lHorn03a").getChild("lHorn04");
        this.lLeg01Fur = root.getChild("body01").getChild("lLeg01a").getChild("lLeg01b").getChild("lLeg01c").getChild("lLeg01Fur");
        this.lLeg01Hoof = root.getChild("body01").getChild("lLeg01a").getChild("lLeg01b").getChild("lLeg01c").getChild("lLeg01Hoof");
        this.lLeg01HoofClaw01 = root.getChild("body01").getChild("lLeg01a").getChild("lLeg01b").getChild("lLeg01c").getChild("lLeg01Hoof").getChild("lLeg01HoofClaw01");
        this.lLeg01HoofClaw02 = root.getChild("body01").getChild("lLeg01a").getChild("lLeg01b").getChild("lLeg01c").getChild("lLeg01Hoof").getChild("lLeg01HoofClaw02");
        this.lLeg01HoofClaw03 = root.getChild("body01").getChild("lLeg01a").getChild("lLeg01b").getChild("lLeg01c").getChild("lLeg01Hoof").getChild("lLeg01HoofClaw01").getChild("lLeg01HoofClaw03");
        this.lLeg01HoofClaw03_1 = root.getChild("body01").getChild("rLeg01a").getChild("rLeg01b").getChild("rLeg01c").getChild("rLeg01Hoof").getChild("rLeg01HoofClaw01").getChild("lLeg01HoofClaw03_1");
        this.lLeg01HoofClaw04 = root.getChild("body01").getChild("lLeg01a").getChild("lLeg01b").getChild("lLeg01c").getChild("lLeg01Hoof").getChild("lLeg01HoofClaw02").getChild("lLeg01HoofClaw04");
        this.lLeg01a = root.getChild("body01").getChild("lLeg01a");
        this.lLeg01b = root.getChild("body01").getChild("lLeg01a").getChild("lLeg01b");
        this.lLeg01c = root.getChild("body01").getChild("lLeg01a").getChild("lLeg01b").getChild("lLeg01c");
        this.lLeg02Hoof = root.getChild("body01").getChild("lLeg02a").getChild("lLeg02b").getChild("lLeg02c").getChild("lLeg02Hoof");
        this.lLeg02HoofClaw01 = root.getChild("body01").getChild("lLeg02a").getChild("lLeg02b").getChild("lLeg02c").getChild("lLeg02Hoof").getChild("lLeg02HoofClaw01");
        this.lLeg02HoofClaw02 = root.getChild("body01").getChild("lLeg02a").getChild("lLeg02b").getChild("lLeg02c").getChild("lLeg02Hoof").getChild("lLeg02HoofClaw02");
        this.lLeg02HoofClaw03 = root.getChild("body01").getChild("lLeg02a").getChild("lLeg02b").getChild("lLeg02c").getChild("lLeg02Hoof").getChild("lLeg02HoofClaw01").getChild("lLeg02HoofClaw03");
        this.lLeg02HoofClaw04 = root.getChild("body01").getChild("lLeg02a").getChild("lLeg02b").getChild("lLeg02c").getChild("lLeg02Hoof").getChild("lLeg02HoofClaw02").getChild("lLeg02HoofClaw04");
        this.lLeg02a = root.getChild("body01").getChild("lLeg02a");
        this.lLeg02b = root.getChild("body01").getChild("lLeg02a").getChild("lLeg02b");
        this.lLeg02c = root.getChild("body01").getChild("lLeg02a").getChild("lLeg02b").getChild("lLeg02c");
        this.lLeg0Fur = root.getChild("body01").getChild("lLeg02a").getChild("lLeg02b").getChild("lLeg02c").getChild("lLeg0Fur");
        this.lTentacle01a = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("lTentacle01a");
        this.lTentacle01b01 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("lTentacle01a").getChild("lTentacle01b01");
        this.lTentacle01b02 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("lTentacle01a").getChild("lTentacle01b01").getChild("lTentacle01b02");
        this.lTentacle01b03 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("lTentacle01a").getChild("lTentacle01b01").getChild("lTentacle01b03");
        this.lTentacle01b04 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("lTentacle01a").getChild("lTentacle01b01").getChild("lTentacle01b04");
        this.lTentacle01c = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("lTentacle01a").getChild("lTentacle01b01").getChild("lTentacle01c");
        this.lTentacle02b01 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("jawLower").getChild("lTentacle02b01");
        this.lTentacle02b02 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("jawLower").getChild("lTentacle02b01").getChild("lTentacle02b02");
        this.lTentacle02b03 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("jawLower").getChild("lTentacle02b01").getChild("lTentacle02b03");
        this.lTentacle02b04 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("jawLower").getChild("lTentacle02b01").getChild("lTentacle02b04");
        this.lTentacle02c = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("jawLower").getChild("lTentacle02b01").getChild("lTentacle02c");
        this.lspike01a = root.getChild("body01").getChild("lspike01a");
        this.lspike01b = root.getChild("body01").getChild("lspike01a").getChild("lspike01b");
        this.lspike01c = root.getChild("body01").getChild("lspike01a").getChild("lspike01b").getChild("lspike01c");
        this.lspike01d = root.getChild("body01").getChild("lspike01a").getChild("lspike01b").getChild("lspike01c").getChild("lspike01d");
        this.lspike02a = root.getChild("body01").getChild("lspike02a");
        this.lspike02b = root.getChild("body01").getChild("lspike02a").getChild("lspike02b");
        this.lspike02c = root.getChild("body01").getChild("lspike02a").getChild("lspike02b").getChild("lspike02c");
        this.lspike02d = root.getChild("body01").getChild("lspike02a").getChild("lspike02b").getChild("lspike02c").getChild("lspike02d");
        this.lspike03a = root.getChild("body01").getChild("lspike03a");
        this.lspike03b = root.getChild("body01").getChild("lspike03a").getChild("lspike03b");
        this.lspike03c = root.getChild("body01").getChild("lspike03a").getChild("lspike03b").getChild("lspike03c");
        this.lspike03d = root.getChild("body01").getChild("lspike03a").getChild("lspike03b").getChild("lspike03c").getChild("lspike03d");
        this.lspike04a = root.getChild("body01").getChild("lspike04a");
        this.lspike04b = root.getChild("body01").getChild("lspike04a").getChild("lspike04b");
        this.lspike04c = root.getChild("body01").getChild("lspike04a").getChild("lspike04b").getChild("lspike04c");
        this.lspike04d = root.getChild("body01").getChild("lspike04a").getChild("lspike04b").getChild("lspike04c").getChild("lspike04d");
        this.lspike05a = root.getChild("body01").getChild("body02").getChild("lspike05a");
        this.lspike05b = root.getChild("body01").getChild("body02").getChild("lspike05a").getChild("lspike05b");
        this.lspike05c = root.getChild("body01").getChild("body02").getChild("lspike05a").getChild("lspike05b").getChild("lspike05c");
        this.lspike05d = root.getChild("body01").getChild("body02").getChild("lspike05a").getChild("lspike05b").getChild("lspike05c").getChild("lspike05d");
        this.lspike06a = root.getChild("body01").getChild("body02").getChild("lspike06a");
        this.lspike06b = root.getChild("body01").getChild("body02").getChild("lspike06a").getChild("lspike06b");
        this.lspike06c = root.getChild("body01").getChild("body02").getChild("lspike06a").getChild("lspike06b").getChild("lspike06c");
        this.lspike06d = root.getChild("body01").getChild("body02").getChild("lspike06a").getChild("lspike06b").getChild("lspike06c").getChild("lspike06d");
        this.neck = root.getChild("body01").getChild("body02").getChild("neck");
        this.rEar = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("rEar");
        this.rHorn01 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("rHorn01");
        this.rHorn02 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("rHorn01").getChild("rHorn02");
        this.rHorn03a = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("rHorn01").getChild("rHorn02").getChild("rHorn03a");
        this.rHorn03b = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("rHorn01").getChild("rHorn02").getChild("rHorn03a").getChild("rHorn03b");
        this.rHorn03c = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("rHorn01").getChild("rHorn02").getChild("rHorn03a").getChild("rHorn03c");
        this.rHorn03d = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("rHorn01").getChild("rHorn02").getChild("rHorn03a").getChild("rHorn03d");
        this.rHorn04 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("rHorn01").getChild("rHorn02").getChild("rHorn03a").getChild("rHorn04");
        this.rLeg01Fur = root.getChild("body01").getChild("rLeg01a").getChild("rLeg01b").getChild("rLeg01c").getChild("rLeg01Fur");
        this.rLeg01Hoof = root.getChild("body01").getChild("rLeg01a").getChild("rLeg01b").getChild("rLeg01c").getChild("rLeg01Hoof");
        this.rLeg01HoofClaw01 = root.getChild("body01").getChild("rLeg01a").getChild("rLeg01b").getChild("rLeg01c").getChild("rLeg01Hoof").getChild("rLeg01HoofClaw01");
        this.rLeg01HoofClaw02 = root.getChild("body01").getChild("rLeg01a").getChild("rLeg01b").getChild("rLeg01c").getChild("rLeg01Hoof").getChild("rLeg01HoofClaw02");
        this.rLeg01HoofClaw04 = root.getChild("body01").getChild("rLeg01a").getChild("rLeg01b").getChild("rLeg01c").getChild("rLeg01Hoof").getChild("rLeg01HoofClaw02").getChild("rLeg01HoofClaw04");
        this.rLeg01a = root.getChild("body01").getChild("rLeg01a");
        this.rLeg01b = root.getChild("body01").getChild("rLeg01a").getChild("rLeg01b");
        this.rLeg01c = root.getChild("body01").getChild("rLeg01a").getChild("rLeg01b").getChild("rLeg01c");
        this.rTentacle01a = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("rTentacle01a");
        this.rTentacle01b01 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("rTentacle01a").getChild("rTentacle01b01");
        this.rTentacle01b02 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("rTentacle01a").getChild("rTentacle01b01").getChild("rTentacle01b02");
        this.rTentacle01b03 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("rTentacle01a").getChild("rTentacle01b01").getChild("rTentacle01b03");
        this.rTentacle01b04 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("rTentacle01a").getChild("rTentacle01b01").getChild("rTentacle01b04");
        this.rTentacle01c = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("rTentacle01a").getChild("rTentacle01b01").getChild("rTentacle01c");
        this.rTentacle02b01 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("jawLower").getChild("rTentacle02b01");
        this.rTentacle02b02 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("jawLower").getChild("rTentacle02b01").getChild("rTentacle02b02");
        this.rTentacle02b03 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("jawLower").getChild("rTentacle02b01").getChild("rTentacle02b03");
        this.rTentacle02b04 = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("jawLower").getChild("rTentacle02b01").getChild("rTentacle02b04");
        this.rTentacle02c = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("jawLower").getChild("rTentacle02b01").getChild("rTentacle02c");
        this.rspike01a = root.getChild("body01").getChild("rspike01a");
        this.rspike01b = root.getChild("body01").getChild("rspike01a").getChild("rspike01b");
        this.rspike01c = root.getChild("body01").getChild("rspike01a").getChild("rspike01b").getChild("rspike01c");
        this.rspike01d = root.getChild("body01").getChild("rspike01a").getChild("rspike01b").getChild("rspike01c").getChild("rspike01d");
        this.rspike02a = root.getChild("body01").getChild("rspike02a");
        this.rspike02b = root.getChild("body01").getChild("rspike02a").getChild("rspike02b");
        this.rspike02c = root.getChild("body01").getChild("rspike02a").getChild("rspike02b").getChild("rspike02c");
        this.rspike02d = root.getChild("body01").getChild("rspike02a").getChild("rspike02b").getChild("rspike02c").getChild("rspike02d");
        this.rspike03a = root.getChild("body01").getChild("rspike03a");
        this.rspike03b = root.getChild("body01").getChild("rspike03a").getChild("rspike03b");
        this.rspike03c = root.getChild("body01").getChild("rspike03a").getChild("rspike03b").getChild("rspike03c");
        this.rspike03d = root.getChild("body01").getChild("rspike03a").getChild("rspike03b").getChild("rspike03c").getChild("rspike03d");
        this.rspike04a = root.getChild("body01").getChild("rspike04a");
        this.rspike04b = root.getChild("body01").getChild("rspike04a").getChild("rspike04b");
        this.rspike04c = root.getChild("body01").getChild("rspike04a").getChild("rspike04b").getChild("rspike04c");
        this.rspike04d = root.getChild("body01").getChild("rspike04a").getChild("rspike04b").getChild("rspike04c").getChild("rspike04d");
        this.rspike05a = root.getChild("body01").getChild("body02").getChild("rspike05a");
        this.rspike05b = root.getChild("body01").getChild("body02").getChild("rspike05a").getChild("rspike05b");
        this.rspike05c = root.getChild("body01").getChild("body02").getChild("rspike05a").getChild("rspike05b").getChild("rspike05c");
        this.rspike05d = root.getChild("body01").getChild("body02").getChild("rspike05a").getChild("rspike05b").getChild("rspike05c").getChild("rspike05d");
        this.rspike06a = root.getChild("body01").getChild("body02").getChild("rspike06a");
        this.rspike06b = root.getChild("body01").getChild("body02").getChild("rspike06a").getChild("rspike06b");
        this.rspike06c = root.getChild("body01").getChild("body02").getChild("rspike06a").getChild("rspike06b").getChild("rspike06c");
        this.rspike06d = root.getChild("body01").getChild("body02").getChild("rspike06a").getChild("rspike06b").getChild("rspike06c").getChild("rspike06d");
        this.snout = root.getChild("body01").getChild("body02").getChild("headJoint").getChild("head").getChild("snout");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body01 = root.addOrReplaceChild("body01",
                CubeListBuilder.create().texOffs(0, 0).addBox(-7F, 0F, -7F, 14F, 12F, 14F),
                PartPose.offset(0F, -6.5F, -3F));
        PartDefinition body02 = body01.addOrReplaceChild("body02",
                CubeListBuilder.create().texOffs(0, 26).addBox(-6F, -8F, -6F, 12F, 8F, 12F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition headJoint = body02.addOrReplaceChild("headJoint",
                CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offset(0F, -3.3F, -5.8F));
        PartDefinition head = headJoint.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(24, 46).addBox(-3.5F, -3.5F, -5F, 7F, 7F, 6F),
                PartPose.offsetAndRotation(0F, -1.6F, -1.8F, 0.623781F, 0F, 0F));
        PartDefinition jawLower = head.addOrReplaceChild("jawLower",
                CubeListBuilder.create().texOffs(53, 57).addBox(-2F, -0.5F, -4F, 4F, 1F, 4F),
                PartPose.offsetAndRotation(0F, 2.3F, -5F, 0.0698132F, 0F, 0F));
        PartDefinition lTentacle02b01 = jawLower.addOrReplaceChild("lTentacle02b01",
                CubeListBuilder.create().texOffs(45, 7).addBox(-0.2F, 0.1F, -0.8F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0.7F, -0.1F, -1.5F, -0.383972F, -0.174533F, 0F));
        PartDefinition lTentacle02b02 = lTentacle02b01.addOrReplaceChild("lTentacle02b02",
                CubeListBuilder.create().texOffs(45, 7).addBox(-0.8F, 0.1F, -0.8F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition lTentacle02b03 = lTentacle02b01.addOrReplaceChild("lTentacle02b03",
                CubeListBuilder.create().texOffs(45, 7).addBox(-0.2F, 0.1F, -0.2F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition lTentacle02b04 = lTentacle02b01.addOrReplaceChild("lTentacle02b04",
                CubeListBuilder.create().texOffs(45, 7).addBox(-0.8F, 0.1F, -0.2F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition lTentacle02c = lTentacle02b01.addOrReplaceChild("lTentacle02c",
                CubeListBuilder.create().texOffs(51, 6).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 3.9F, 0F, -0.20944F, 0F, 0.0872665F));
        PartDefinition rTentacle02b01 = jawLower.addOrReplaceChild("rTentacle02b01",
                CubeListBuilder.create().texOffs(45, 7).mirror().addBox(-0.2F, 0.1F, -0.8F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(-0.7F, -0.1F, -1.5F, -0.383972F, 0.174533F, 0F));
        PartDefinition rTentacle02b02 = rTentacle02b01.addOrReplaceChild("rTentacle02b02",
                CubeListBuilder.create().texOffs(45, 7).mirror().addBox(-0.8F, 0.1F, -0.8F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rTentacle02b03 = rTentacle02b01.addOrReplaceChild("rTentacle02b03",
                CubeListBuilder.create().texOffs(45, 7).mirror().addBox(-0.2F, 0.1F, -0.2F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rTentacle02b04 = rTentacle02b01.addOrReplaceChild("rTentacle02b04",
                CubeListBuilder.create().texOffs(45, 7).mirror().addBox(-0.8F, 0.1F, -0.2F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rTentacle02c = rTentacle02b01.addOrReplaceChild("rTentacle02c",
                CubeListBuilder.create().texOffs(51, 6).mirror().addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 3.9F, 0F, -0.20944F, 0F, -0.0872665F));
        PartDefinition jawUpper01 = head.addOrReplaceChild("jawUpper01",
                CubeListBuilder.create().texOffs(0, 55).addBox(-1.6F, -1F, -5F, 4F, 2F, 5F),
                PartPose.offsetAndRotation(0F, 0.9F, -4.4F, 0.0698132F, 0F, 0F));
        PartDefinition jawUpper02 = jawUpper01.addOrReplaceChild("jawUpper02",
                CubeListBuilder.create().texOffs(71, 49).addBox(-2.3F, -1F, -5F, 1F, 2F, 5F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition lEar = head.addOrReplaceChild("lEar",
                CubeListBuilder.create().texOffs(40, 26).addBox(0F, -0.5F, -1.5F, 5F, 1F, 3F),
                PartPose.offsetAndRotation(2.6F, -2.2F, -1.6F, -0.698132F, 0F, -0.0872665F));
        PartDefinition lHorn01 = head.addOrReplaceChild("lHorn01",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1F, -3.9F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(2.2F, -2.6F, -0.3F, -0.733038F, 0F, 0.401426F));
        PartDefinition lHorn02 = lHorn01.addOrReplaceChild("lHorn02",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -3.3F, 0F, -0.139626F, 0F, 0.139626F));
        PartDefinition lHorn03a = lHorn02.addOrReplaceChild("lHorn03a",
                CubeListBuilder.create().texOffs(0, 6).addBox(-0.8F, -2.8F, -0.8F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, -0.314159F, 0F, -0.139626F));
        PartDefinition lHorn03b = lHorn03a.addOrReplaceChild("lHorn03b",
                CubeListBuilder.create().texOffs(0, 6).addBox(-0.2F, -2.8F, -0.8F, 1F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition lHorn03c = lHorn03a.addOrReplaceChild("lHorn03c",
                CubeListBuilder.create().texOffs(0, 6).addBox(-0.8F, -2.8F, -0.2F, 1F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition lHorn03d = lHorn03a.addOrReplaceChild("lHorn03d",
                CubeListBuilder.create().texOffs(0, 6).addBox(-0.2F, -2.8F, -0.2F, 1F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition lHorn04 = lHorn03a.addOrReplaceChild("lHorn04",
                CubeListBuilder.create().texOffs(5, 6).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, 0F, 0F, -0.174533F));
        PartDefinition lTentacle01a = head.addOrReplaceChild("lTentacle01a",
                CubeListBuilder.create().texOffs(45, 0).addBox(-1F, 0F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(1.5F, 2.7F, -4.3F, -0.575959F, -0.279253F, 0F));
        PartDefinition lTentacle01b01 = lTentacle01a.addOrReplaceChild("lTentacle01b01",
                CubeListBuilder.create().texOffs(45, 7).addBox(-0.2F, 0.1F, -0.8F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 2.5F, 0F, -0.174533F, 0F, 0F));
        PartDefinition lTentacle01b02 = lTentacle01b01.addOrReplaceChild("lTentacle01b02",
                CubeListBuilder.create().texOffs(45, 7).addBox(-0.8F, 0.1F, -0.8F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition lTentacle01b03 = lTentacle01b01.addOrReplaceChild("lTentacle01b03",
                CubeListBuilder.create().texOffs(45, 7).addBox(-0.2F, 0.1F, -0.2F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition lTentacle01b04 = lTentacle01b01.addOrReplaceChild("lTentacle01b04",
                CubeListBuilder.create().texOffs(45, 7).addBox(-0.8F, 0.1F, -0.2F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition lTentacle01c = lTentacle01b01.addOrReplaceChild("lTentacle01c",
                CubeListBuilder.create().texOffs(51, 6).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 3.9F, 0F, 0.314159F, 0F, 0F));
        PartDefinition rEar = head.addOrReplaceChild("rEar",
                CubeListBuilder.create().texOffs(40, 26).mirror().addBox(-5F, -0.5F, -1.5F, 5F, 1F, 3F),
                PartPose.offsetAndRotation(-2.6F, -2.2F, -1.6F, -0.698132F, 0F, 0.0872665F));
        PartDefinition rHorn01 = head.addOrReplaceChild("rHorn01",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1F, -3.9F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(-2.2F, -2.6F, -0.3F, -0.733038F, 0F, -0.401426F));
        PartDefinition rHorn02 = rHorn01.addOrReplaceChild("rHorn02",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1F, -3F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -3.3F, 0F, -0.139626F, 0F, -0.139626F));
        PartDefinition rHorn03a = rHorn02.addOrReplaceChild("rHorn03a",
                CubeListBuilder.create().texOffs(0, 6).mirror().addBox(-0.8F, -2.8F, -0.8F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, -0.314159F, 0F, 0.139626F));
        PartDefinition rHorn03b = rHorn03a.addOrReplaceChild("rHorn03b",
                CubeListBuilder.create().texOffs(0, 6).mirror().addBox(-0.2F, -2.8F, -0.8F, 1F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rHorn03c = rHorn03a.addOrReplaceChild("rHorn03c",
                CubeListBuilder.create().texOffs(0, 6).mirror().addBox(-0.8F, -2.8F, -0.2F, 1F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rHorn03d = rHorn03a.addOrReplaceChild("rHorn03d",
                CubeListBuilder.create().texOffs(0, 6).mirror().addBox(-0.2F, -2.8F, -0.2F, 1F, 3F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rHorn04 = rHorn03a.addOrReplaceChild("rHorn04",
                CubeListBuilder.create().texOffs(5, 6).mirror().addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(0F, -2.7F, 0F, 0F, 0F, 0.174533F));
        PartDefinition rTentacle01a = head.addOrReplaceChild("rTentacle01a",
                CubeListBuilder.create().texOffs(45, 0).mirror().addBox(-1F, 0F, -1F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(-1.5F, 2.7F, -4.3F, -0.575959F, 0.279253F, 0F));
        PartDefinition rTentacle01b01 = rTentacle01a.addOrReplaceChild("rTentacle01b01",
                CubeListBuilder.create().texOffs(45, 7).mirror().addBox(-0.2F, 0.1F, -0.8F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 2.5F, 0F, -0.174533F, 0F, 0F));
        PartDefinition rTentacle01b02 = rTentacle01b01.addOrReplaceChild("rTentacle01b02",
                CubeListBuilder.create().texOffs(45, 7).mirror().addBox(-0.8F, 0.1F, -0.8F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rTentacle01b03 = rTentacle01b01.addOrReplaceChild("rTentacle01b03",
                CubeListBuilder.create().texOffs(45, 7).mirror().addBox(-0.2F, 0.1F, -0.2F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rTentacle01b04 = rTentacle01b01.addOrReplaceChild("rTentacle01b04",
                CubeListBuilder.create().texOffs(45, 7).mirror().addBox(-0.8F, 0.1F, -0.2F, 1F, 4F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition rTentacle01c = rTentacle01b01.addOrReplaceChild("rTentacle01c",
                CubeListBuilder.create().texOffs(51, 6).mirror().addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F),
                PartPose.offsetAndRotation(0F, 3.9F, 0F, 0.314159F, 0F, 0F));
        PartDefinition snout = head.addOrReplaceChild("snout",
                CubeListBuilder.create().texOffs(0, 46).addBox(-2F, -1.9F, -6F, 4F, 3F, 6F),
                PartPose.offsetAndRotation(0F, -1.3F, -3.8F, 0.436332F, 0F, 0F));
        PartDefinition lspike05a = body02.addOrReplaceChild("lspike05a",
                CubeListBuilder.create().texOffs(96, 0).addBox(-2F, -9F, -2F, 4F, 9F, 4F),
                PartPose.offsetAndRotation(3.8F, -3.8F, -1.9F, 0.0872665F, 0.279253F, 0.279253F));
        PartDefinition lspike05b = lspike05a.addOrReplaceChild("lspike05b",
                CubeListBuilder.create().texOffs(96, 14).addBox(-1.6F, -9F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.20944F));
        PartDefinition lspike05c = lspike05b.addOrReplaceChild("lspike05c",
                CubeListBuilder.create().texOffs(113, 0).addBox(-1F, -9F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.139626F));
        PartDefinition lspike05d = lspike05c.addOrReplaceChild("lspike05d",
                CubeListBuilder.create().texOffs(113, 13).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.0872665F));
        PartDefinition lspike06a = body02.addOrReplaceChild("lspike06a",
                CubeListBuilder.create().texOffs(96, 0).addBox(-2F, -9F, -2F, 4F, 9F, 4F),
                PartPose.offsetAndRotation(3.8F, -3.8F, 2.9F, -0.0872665F, -0.279253F, 0.279253F));
        PartDefinition lspike06b = lspike06a.addOrReplaceChild("lspike06b",
                CubeListBuilder.create().texOffs(96, 14).addBox(-1.6F, -9F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.20944F));
        PartDefinition lspike06c = lspike06b.addOrReplaceChild("lspike06c",
                CubeListBuilder.create().texOffs(113, 0).addBox(-1F, -9F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.139626F));
        PartDefinition lspike06d = lspike06c.addOrReplaceChild("lspike06d",
                CubeListBuilder.create().texOffs(113, 13).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.0872665F));
        PartDefinition neck = body02.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(50, 30).addBox(-3F, -3F, -3.3F, 6F, 6F, 3F),
                PartPose.offsetAndRotation(0F, -2.3F, -5.4F, -0.318697F, 0F, 0F));
        PartDefinition rspike05a = body02.addOrReplaceChild("rspike05a",
                CubeListBuilder.create().texOffs(96, 0).mirror().addBox(-2F, -9F, -2F, 4F, 9F, 4F),
                PartPose.offsetAndRotation(-3.8F, -3.8F, -1.9F, 0.0872665F, -0.279253F, -0.279253F));
        PartDefinition rspike05b = rspike05a.addOrReplaceChild("rspike05b",
                CubeListBuilder.create().texOffs(96, 14).mirror().addBox(-1.6F, -9F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.20944F));
        PartDefinition rspike05c = rspike05b.addOrReplaceChild("rspike05c",
                CubeListBuilder.create().texOffs(113, 0).mirror().addBox(-1F, -9F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.139626F));
        PartDefinition rspike05d = rspike05c.addOrReplaceChild("rspike05d",
                CubeListBuilder.create().texOffs(113, 13).mirror().addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.0872665F));
        PartDefinition rspike06a = body02.addOrReplaceChild("rspike06a",
                CubeListBuilder.create().texOffs(96, 0).mirror().addBox(-2F, -9F, -2F, 4F, 9F, 4F),
                PartPose.offsetAndRotation(-3.8F, -3.8F, 2.9F, -0.0872665F, 0.279253F, -0.279253F));
        PartDefinition rspike06b = rspike06a.addOrReplaceChild("rspike06b",
                CubeListBuilder.create().texOffs(96, 14).mirror().addBox(-1.6F, -9F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.20944F));
        PartDefinition rspike06c = rspike06b.addOrReplaceChild("rspike06c",
                CubeListBuilder.create().texOffs(113, 0).mirror().addBox(-1F, -9F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.139626F));
        PartDefinition rspike06d = rspike06c.addOrReplaceChild("rspike06d",
                CubeListBuilder.create().texOffs(113, 13).mirror().addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.0872665F));
        PartDefinition fur01 = body01.addOrReplaceChild("fur01",
                CubeListBuilder.create().texOffs(99, 28).addBox(-4F, 0F, -0.9F, 8F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 4.5F, -6.4F, -0.191986F, 0F, 0F));
        PartDefinition fur02 = body01.addOrReplaceChild("fur02",
                CubeListBuilder.create().texOffs(99, 39).addBox(-4.5F, 0F, -0.9F, 9F, 6F, 2F),
                PartPose.offset(0F, 11.4F, -4.3F));
        PartDefinition fur03 = body01.addOrReplaceChild("fur03",
                CubeListBuilder.create().texOffs(99, 47).addBox(-1F, 0F, -4.5F, 2F, 6F, 9F),
                PartPose.offsetAndRotation(3.9F, 11.4F, 2.7F, 0F, -0.418879F, 0F));
        PartDefinition fur04 = body01.addOrReplaceChild("fur04",
                CubeListBuilder.create().texOffs(99, 47).addBox(-1F, 0F, -4.5F, 2F, 6F, 9F),
                PartPose.offsetAndRotation(-3.9F, 11.4F, 2.7F, 0F, 0.418879F, 0F));
        PartDefinition lLeg01a = body01.addOrReplaceChild("lLeg01a",
                CubeListBuilder.create().texOffs(69, 0).mirror().addBox(-3.5F, -0.1F, -2.5F, 7F, 13F, 5F),
                PartPose.offsetAndRotation(3.1F, 6.4F, -0.5F, -0.453786F, 0.279253F, -1.0472F));
        PartDefinition lLeg01b = lLeg01a.addOrReplaceChild("lLeg01b",
                CubeListBuilder.create().texOffs(69, 21).mirror().addBox(-8F, -2.5F, -2F, 8F, 5F, 4F),
                PartPose.offsetAndRotation(-2.7F, 10F, 0F, 0F, 0F, -0.174533F));
        PartDefinition lLeg01c = lLeg01b.addOrReplaceChild("lLeg01c",
                CubeListBuilder.create().texOffs(69, 32).mirror().addBox(-9F, -1.5F, -1.5F, 9F, 3F, 3F),
                PartPose.offsetAndRotation(-7.2F, -0.5F, 0F, 0F, 0F, -0.418879F));
        PartDefinition lLeg01Fur = lLeg01c.addOrReplaceChild("lLeg01Fur",
                CubeListBuilder.create().texOffs(86, 49).addBox(-4.5F, -2.9F, 0F, 9F, 4F, 0F),
                PartPose.offsetAndRotation(-4.7F, -1.2F, 0F, 0F, 0F, 0.174533F));
        PartDefinition lLeg01Hoof = lLeg01c.addOrReplaceChild("lLeg01Hoof",
                CubeListBuilder.create().texOffs(69, 39).mirror().addBox(-1.2F, -1.4F, -1.5F, 2F, 3F, 3F),
                PartPose.offset(-8.8F, 0.6F, -0.3F));
        PartDefinition lLeg01HoofClaw01 = lLeg01Hoof.addOrReplaceChild("lLeg01HoofClaw01",
                CubeListBuilder.create().texOffs(81, 39).addBox(-1.2F, 0F, -1.5F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 0.2F, 0F, -0.20944F, 0F, 0.0872665F));
        PartDefinition lLeg01HoofClaw03 = lLeg01HoofClaw01.addOrReplaceChild("lLeg01HoofClaw03",
                CubeListBuilder.create().texOffs(81, 45).mirror().addBox(-2.3F, -0.5F, -0.5F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0.2F, 3F, -0.5F, 0.785398F, 0F, -0.523599F));
        PartDefinition lLeg01HoofClaw02 = lLeg01Hoof.addOrReplaceChild("lLeg01HoofClaw02",
                CubeListBuilder.create().texOffs(81, 39).addBox(-1.2F, 0F, -1.5F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -0.2F, 1.2F, 0.20944F, 0F, 0.0872665F));
        PartDefinition lLeg01HoofClaw04 = lLeg01HoofClaw02.addOrReplaceChild("lLeg01HoofClaw04",
                CubeListBuilder.create().texOffs(81, 45).mirror().addBox(-2.3F, -0.5F, -0.5F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0.2F, 3F, -0.5F, 0.785398F, 0F, -0.523599F));
        PartDefinition lLeg02a = body01.addOrReplaceChild("lLeg02a",
                CubeListBuilder.create().texOffs(69, 0).mirror().addBox(-3.5F, -0.1F, -2.5F, 7F, 13F, 5F),
                PartPose.offsetAndRotation(0F, 7F, 4.4F, 1.5708F, -0.488692F, -1.5708F));
        PartDefinition lLeg02b = lLeg02a.addOrReplaceChild("lLeg02b",
                CubeListBuilder.create().texOffs(69, 21).mirror().addBox(-8F, -2.5F, -2F, 8F, 5F, 4F),
                PartPose.offsetAndRotation(-2.7F, 10F, 0F, 0F, 0F, -0.174533F));
        PartDefinition lLeg02c = lLeg02b.addOrReplaceChild("lLeg02c",
                CubeListBuilder.create().texOffs(69, 32).mirror().addBox(-9F, -1.5F, -1.5F, 9F, 3F, 3F),
                PartPose.offsetAndRotation(-7.2F, -0.5F, 0F, 0F, 0F, -0.418879F));
        PartDefinition lLeg02Hoof = lLeg02c.addOrReplaceChild("lLeg02Hoof",
                CubeListBuilder.create().texOffs(69, 39).mirror().addBox(-1.2F, -1.4F, -1.5F, 2F, 3F, 3F),
                PartPose.offsetAndRotation(-8.8F, 0.6F, -0F, 0F, 0F, 0.0872665F));
        PartDefinition lLeg02HoofClaw01 = lLeg02Hoof.addOrReplaceChild("lLeg02HoofClaw01",
                CubeListBuilder.create().texOffs(81, 39).addBox(-1.2F, 0F, -1.5F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 0.2F, 0F, -0.20944F, 0F, 0.0872665F));
        PartDefinition lLeg02HoofClaw03 = lLeg02HoofClaw01.addOrReplaceChild("lLeg02HoofClaw03",
                CubeListBuilder.create().texOffs(81, 45).mirror().addBox(-2.3F, -0.5F, -0.5F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0.2F, 3F, -0.5F, 0.785398F, 0F, -0.523599F));
        PartDefinition lLeg02HoofClaw02 = lLeg02Hoof.addOrReplaceChild("lLeg02HoofClaw02",
                CubeListBuilder.create().texOffs(81, 39).addBox(-1.2F, 0F, -1.5F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -0.2F, 1.2F, 0.20944F, 0F, 0.0872665F));
        PartDefinition lLeg02HoofClaw04 = lLeg02HoofClaw02.addOrReplaceChild("lLeg02HoofClaw04",
                CubeListBuilder.create().texOffs(81, 45).mirror().addBox(-2.3F, -0.5F, -0.5F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0.2F, 3F, -0.5F, 0.785398F, 0F, -0.523599F));
        PartDefinition lLeg0Fur = lLeg02c.addOrReplaceChild("lLeg0Fur",
                CubeListBuilder.create().texOffs(86, 49).addBox(-4.5F, -2.9F, 0F, 9F, 4F, 0F),
                PartPose.offsetAndRotation(-4.7F, -1.2F, 0F, 0F, 0F, 0.174533F));
        PartDefinition lspike01a = body01.addOrReplaceChild("lspike01a",
                CubeListBuilder.create().texOffs(96, 0).addBox(-2F, -9F, -2F, 4F, 9F, 4F),
                PartPose.offsetAndRotation(5.4F, 0.7F, -4.4F, 0.174533F, 0.279253F, 0.418879F));
        PartDefinition lspike01b = lspike01a.addOrReplaceChild("lspike01b",
                CubeListBuilder.create().texOffs(96, 14).addBox(-1.6F, -9F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.20944F));
        PartDefinition lspike01c = lspike01b.addOrReplaceChild("lspike01c",
                CubeListBuilder.create().texOffs(113, 0).addBox(-1F, -9F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.139626F));
        PartDefinition lspike01d = lspike01c.addOrReplaceChild("lspike01d",
                CubeListBuilder.create().texOffs(113, 13).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.0872665F));
        PartDefinition lspike02a = body01.addOrReplaceChild("lspike02a",
                CubeListBuilder.create().texOffs(96, 0).addBox(-2F, -9F, -2F, 4F, 9F, 4F),
                PartPose.offsetAndRotation(5.4F, 0.7F, 0F, 0F, 0F, 0.523599F));
        PartDefinition lspike02b = lspike02a.addOrReplaceChild("lspike02b",
                CubeListBuilder.create().texOffs(96, 14).addBox(-1.6F, -9F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.261799F));
        PartDefinition lspike02c = lspike02b.addOrReplaceChild("lspike02c",
                CubeListBuilder.create().texOffs(113, 0).addBox(-1F, -9F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.0698132F));
        PartDefinition lspike02d = lspike02c.addOrReplaceChild("lspike02d",
                CubeListBuilder.create().texOffs(113, 13).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.0872665F));
        PartDefinition lspike03a = body01.addOrReplaceChild("lspike03a",
                CubeListBuilder.create().texOffs(96, 0).addBox(-2F, -9F, -2F, 4F, 9F, 4F),
                PartPose.offsetAndRotation(5.4F, 0.7F, 4.9F, -0.261799F, -0.436332F, 0.418879F));
        PartDefinition lspike03b = lspike03a.addOrReplaceChild("lspike03b",
                CubeListBuilder.create().texOffs(96, 14).addBox(-1.6F, -9F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.20944F));
        PartDefinition lspike03c = lspike03b.addOrReplaceChild("lspike03c",
                CubeListBuilder.create().texOffs(113, 0).addBox(-1F, -9F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.139626F));
        PartDefinition lspike03d = lspike03c.addOrReplaceChild("lspike03d",
                CubeListBuilder.create().texOffs(113, 13).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.0872665F));
        PartDefinition lspike04a = body01.addOrReplaceChild("lspike04a",
                CubeListBuilder.create().texOffs(96, 0).addBox(-2F, -9F, -2F, 4F, 9F, 4F),
                PartPose.offsetAndRotation(1.8F, 0.7F, 5.7F, -0.715585F, -0.715585F, 0.698132F));
        PartDefinition lspike04b = lspike04a.addOrReplaceChild("lspike04b",
                CubeListBuilder.create().texOffs(96, 14).addBox(-1.6F, -9F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.20944F));
        PartDefinition lspike04c = lspike04b.addOrReplaceChild("lspike04c",
                CubeListBuilder.create().texOffs(113, 0).addBox(-1F, -9F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.139626F));
        PartDefinition lspike04d = lspike04c.addOrReplaceChild("lspike04d",
                CubeListBuilder.create().texOffs(113, 13).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.0872665F));
        PartDefinition rLeg01a = body01.addOrReplaceChild("rLeg01a",
                CubeListBuilder.create().texOffs(69, 0).mirror().addBox(-3.5F, -0.1F, -2.5F, 7F, 13F, 5F),
                PartPose.offsetAndRotation(-3.1F, 6.4F, -0.5F, 0.453786F, 2.86234F, 1.0472F));
        PartDefinition rLeg01b = rLeg01a.addOrReplaceChild("rLeg01b",
                CubeListBuilder.create().texOffs(69, 21).mirror().addBox(-8F, -2.5F, -2F, 8F, 5F, 4F),
                PartPose.offsetAndRotation(-2.7F, 10F, 0F, 0F, 0F, -0.174533F));
        PartDefinition rLeg01c = rLeg01b.addOrReplaceChild("rLeg01c",
                CubeListBuilder.create().texOffs(69, 32).mirror().addBox(-9F, -1.5F, -1.5F, 9F, 3F, 3F),
                PartPose.offsetAndRotation(-7.2F, -0.5F, 0F, 0F, 0F, -0.418879F));
        PartDefinition rLeg01Fur = rLeg01c.addOrReplaceChild("rLeg01Fur",
                CubeListBuilder.create().texOffs(86, 49).addBox(-4.5F, -2.9F, 0F, 9F, 4F, 0F),
                PartPose.offsetAndRotation(-4.7F, -1.2F, 0F, 0F, 0F, 0.174533F));
        PartDefinition rLeg01Hoof = rLeg01c.addOrReplaceChild("rLeg01Hoof",
                CubeListBuilder.create().texOffs(69, 39).mirror().addBox(-1.2F, -1.4F, -1.5F, 2F, 3F, 3F),
                PartPose.offset(-9.2F, 0.8F, 0.3F));
        PartDefinition rLeg01HoofClaw01 = rLeg01Hoof.addOrReplaceChild("rLeg01HoofClaw01",
                CubeListBuilder.create().texOffs(81, 39).addBox(-1.2F, 0F, -1.5F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 0.2F, 0F, -0.20944F, 0F, 0.0872665F));
        PartDefinition lLeg01HoofClaw03_1 = rLeg01HoofClaw01.addOrReplaceChild("lLeg01HoofClaw03_1",
                CubeListBuilder.create().texOffs(81, 45).mirror().addBox(-2.3F, -0.5F, -0.5F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0.2F, 3F, -0.5F, 0.785398F, 0F, -0.523599F));
        PartDefinition rLeg01HoofClaw02 = rLeg01Hoof.addOrReplaceChild("rLeg01HoofClaw02",
                CubeListBuilder.create().texOffs(81, 39).addBox(-1.2F, 0F, -1.5F, 2F, 3F, 2F),
                PartPose.offsetAndRotation(0F, -0.2F, 1.2F, 0.20944F, 0F, 0.0872665F));
        PartDefinition rLeg01HoofClaw04 = rLeg01HoofClaw02.addOrReplaceChild("rLeg01HoofClaw04",
                CubeListBuilder.create().texOffs(81, 45).mirror().addBox(-2.3F, -0.5F, -0.5F, 3F, 1F, 1F),
                PartPose.offsetAndRotation(0.2F, 3F, -0.5F, 0.785398F, 0F, -0.523599F));
        PartDefinition rspike01a = body01.addOrReplaceChild("rspike01a",
                CubeListBuilder.create().texOffs(96, 0).mirror().addBox(-2F, -9F, -2F, 4F, 9F, 4F),
                PartPose.offsetAndRotation(-5.4F, 0.7F, -4.4F, 0.174533F, -0.279253F, -0.418879F));
        PartDefinition rspike01b = rspike01a.addOrReplaceChild("rspike01b",
                CubeListBuilder.create().texOffs(96, 14).mirror().addBox(-1.6F, -9F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.20944F));
        PartDefinition rspike01c = rspike01b.addOrReplaceChild("rspike01c",
                CubeListBuilder.create().texOffs(113, 0).mirror().addBox(-1F, -9F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.139626F));
        PartDefinition rspike01d = rspike01c.addOrReplaceChild("rspike01d",
                CubeListBuilder.create().texOffs(113, 13).mirror().addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.0872665F));
        PartDefinition rspike02a = body01.addOrReplaceChild("rspike02a",
                CubeListBuilder.create().texOffs(96, 0).mirror().addBox(-2F, -9F, -2F, 4F, 9F, 4F),
                PartPose.offsetAndRotation(-5.4F, 0.7F, 0F, 0F, 0F, -0.523599F));
        PartDefinition rspike02b = rspike02a.addOrReplaceChild("rspike02b",
                CubeListBuilder.create().texOffs(96, 14).mirror().addBox(-1.6F, -9F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.261799F));
        PartDefinition rspike02c = rspike02b.addOrReplaceChild("rspike02c",
                CubeListBuilder.create().texOffs(113, 0).mirror().addBox(-1F, -9F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.0698132F));
        PartDefinition rspike02d = rspike02c.addOrReplaceChild("rspike02d",
                CubeListBuilder.create().texOffs(113, 13).mirror().addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.0872665F));
        PartDefinition rspike03a = body01.addOrReplaceChild("rspike03a",
                CubeListBuilder.create().texOffs(96, 0).mirror().addBox(-2F, -9F, -2F, 4F, 9F, 4F),
                PartPose.offsetAndRotation(-5.4F, 0.7F, 4.9F, -0.261799F, 0.436332F, -0.418879F));
        PartDefinition rspike03b = rspike03a.addOrReplaceChild("rspike03b",
                CubeListBuilder.create().texOffs(96, 14).mirror().addBox(-1.6F, -9F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.20944F));
        PartDefinition rspike03c = rspike03b.addOrReplaceChild("rspike03c",
                CubeListBuilder.create().texOffs(113, 0).mirror().addBox(-1F, -9F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.139626F));
        PartDefinition rspike03d = rspike03c.addOrReplaceChild("rspike03d",
                CubeListBuilder.create().texOffs(113, 13).mirror().addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.0872665F));
        PartDefinition rspike04a = body01.addOrReplaceChild("rspike04a",
                CubeListBuilder.create().texOffs(96, 0).mirror().addBox(-2F, -9F, -2F, 4F, 9F, 4F),
                PartPose.offsetAndRotation(-1.8F, 0.7F, 5.7F, -0.715585F, 0.715585F, -0.698132F));
        PartDefinition rspike04b = rspike04a.addOrReplaceChild("rspike04b",
                CubeListBuilder.create().texOffs(96, 14).mirror().addBox(-1.6F, -9F, -1.5F, 3F, 9F, 3F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.20944F));
        PartDefinition rspike04c = rspike04b.addOrReplaceChild("rspike04c",
                CubeListBuilder.create().texOffs(113, 0).mirror().addBox(-1F, -9F, -1F, 2F, 9F, 2F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, 0.139626F));
        PartDefinition rspike04d = rspike04c.addOrReplaceChild("rspike04d",
                CubeListBuilder.create().texOffs(113, 13).mirror().addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F),
                PartPose.offsetAndRotation(0F, -8.6F, 0F, 0F, 0F, -0.0872665F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    this.headJoint.yRot = netHeadYaw / (180F / (float)Math.PI);
    this.headJoint.xRot = headPitch / (180F / (float)Math.PI);
    this.rLeg01a.zRot = Mth.cos(limbSwing * 0.6662F) * 0.7F * limbSwingAmount + 1.0471975511965976F;
    this.lLeg01a.zRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 0.7F * limbSwingAmount -1.0471975511965976F;
    this.lLeg02a.yRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 0.7F * limbSwingAmount -0.4886921905584123F;
    float animation = Mth.sin((limbSwing * 0.4F + 2) * 1.5F) * 0.3F * limbSwingAmount * 0.3F;
    float flap = Mth.sin(ageInTicks * 0.2F) * 0.3F;
    float flap2 = Mth.cos(ageInTicks * 0.2F) * 0.4F;
    float flap3 = Mth.cos(ageInTicks * 0.2F) * 0.5F;
    this.lspike01a.yRot = flap *0.1F + 0.1f + animation * 0.4f + 0.2792526803190927F;
    this.lspike02a.yRot = flap2 *0.1F + 0.1f + animation * 0.4f;
    this.lspike03a.yRot = flap3 *0.1F + 0.1f + animation * 0.4f -0.4363323129985824F;
    this.lspike04a.yRot = flap *0.1F + 0.1f + animation * 0.4f -0.7155849933176751F;
    this.lspike05a.yRot = flap2 *0.1F + 0.1f + animation * 0.4f + 0.2792526803190927F;
    this.lspike06a.yRot = flap3 *0.1F + 0.1f + animation * 0.4f -0.2792526803190927F;
    this.rspike01a.yRot = flap *0.05F - 0.1f + animation * 0.4f -0.2792526803190927F;
    this.rspike02a.yRot = flap2 *0.05F - 0.1f + animation * 0.4f;
    this.rspike03a.yRot = flap3 *0.05F - 0.1f + animation * 0.4f + 0.4363323129985824F;
    this.rspike04a.yRot = flap *0.05F - 0.1f + animation * 0.4f + 0.7155849933176751F;
    this.rspike05a.yRot = flap2 *0.05F - 0.1f + animation * 0.4f -0.2792526803190927F;
    this.rspike06a.yRot = flap3 *0.05F - 0.1f + animation * 0.4f + 0.2792526803190927F;
    //		lspike01a;
    //		lspike02a;
    //		lspike03a;
    //		lspike04a;
    //		lspike05a;
    //		lspike06a;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
