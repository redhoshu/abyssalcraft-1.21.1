package com.shinoow.abyssalcraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * 食尸鬼模型（1.12 {@code ModelGhoul} 的 1:1 结构移植）。
 * 由 {@code build/tools/modelbase2layer.py} 自动生成骨架，动画按原作 {@code setRotationAngles} 逐行搬运。
 */
public class GhoulModel<T extends Entity> extends EntityModel<T> {

    public static final int TEXTURE_WIDTH = 128;
    public static final int TEXTURE_HEIGHT = 64;

    private final ModelPart root;
    private float attackAnim;

// ---- fields ----
    private final ModelPart back;
    private final ModelPart head;
    private final ModelPart headJoint;
    private final ModelPart jaw;
    private final ModelPart larm1;
    private final ModelPart larm2;
    private final ModelPart lfinger1;
    private final ModelPart lfinger2;
    private final ModelPart lfinger3;
    private final ModelPart lfinger4;
    private final ModelPart lleg;
    private final ModelPart lleg2;
    private final ModelPart lrib1;
    private final ModelPart lrib2;
    private final ModelPart lrib3;
    private final ModelPart lside;
    private final ModelPart neck;
    private final ModelPart pelvis;
    private final ModelPart rarm1;
    private final ModelPart rarm2;
    private final ModelPart rfinger1;
    private final ModelPart rfinger2;
    private final ModelPart rfinger3;
    private final ModelPart rfinger4;
    private final ModelPart rleg;
    private final ModelPart rleg2;
    private final ModelPart rrib1;
    private final ModelPart rrib2;
    private final ModelPart rrib3;
    private final ModelPart rside;
    private final ModelPart shoulders;
    private final ModelPart spine;
    private final ModelPart tooth1;
    private final ModelPart tooth2;
    private final ModelPart tooth3;
    private final ModelPart tooth4;
    private final ModelPart tooth5;

    public GhoulModel(ModelPart root) {
        this.root = root;
        this.back = root.getChild("pelvis").getChild("spine").getChild("back");
        this.head = root.getChild("head");
        this.headJoint = root.getChild("pelvis").getChild("spine").getChild("neck").getChild("headJoint");
        this.jaw = root.getChild("head").getChild("jaw");
        this.larm1 = root.getChild("shoulders").getChild("larm1");
        this.larm2 = root.getChild("shoulders").getChild("larm1").getChild("larm2");
        this.lfinger1 = root.getChild("shoulders").getChild("larm1").getChild("larm2").getChild("lfinger1");
        this.lfinger2 = root.getChild("shoulders").getChild("larm1").getChild("larm2").getChild("lfinger2");
        this.lfinger3 = root.getChild("shoulders").getChild("larm1").getChild("larm2").getChild("lfinger3");
        this.lfinger4 = root.getChild("shoulders").getChild("larm1").getChild("larm2").getChild("lfinger4");
        this.lleg = root.getChild("lleg");
        this.lleg2 = root.getChild("lleg").getChild("lleg2");
        this.lrib1 = root.getChild("pelvis").getChild("spine").getChild("lrib1");
        this.lrib2 = root.getChild("pelvis").getChild("spine").getChild("lrib2");
        this.lrib3 = root.getChild("pelvis").getChild("spine").getChild("lrib3");
        this.lside = root.getChild("pelvis").getChild("spine").getChild("lside");
        this.neck = root.getChild("pelvis").getChild("spine").getChild("neck");
        this.pelvis = root.getChild("pelvis");
        this.rarm1 = root.getChild("shoulders").getChild("rarm1");
        this.rarm2 = root.getChild("shoulders").getChild("rarm1").getChild("rarm2");
        this.rfinger1 = root.getChild("shoulders").getChild("rarm1").getChild("rarm2").getChild("rfinger1");
        this.rfinger2 = root.getChild("shoulders").getChild("rarm1").getChild("rarm2").getChild("rfinger2");
        this.rfinger3 = root.getChild("shoulders").getChild("rarm1").getChild("rarm2").getChild("rfinger3");
        this.rfinger4 = root.getChild("shoulders").getChild("rarm1").getChild("rarm2").getChild("rfinger4");
        this.rleg = root.getChild("rleg");
        this.rleg2 = root.getChild("rleg").getChild("rleg2");
        this.rrib1 = root.getChild("pelvis").getChild("spine").getChild("rrib1");
        this.rrib2 = root.getChild("pelvis").getChild("spine").getChild("rrib2");
        this.rrib3 = root.getChild("pelvis").getChild("spine").getChild("rrib3");
        this.rside = root.getChild("pelvis").getChild("spine").getChild("rside");
        this.shoulders = root.getChild("shoulders");
        this.spine = root.getChild("pelvis").getChild("spine");
        this.tooth1 = root.getChild("head").getChild("jaw").getChild("tooth1");
        this.tooth2 = root.getChild("head").getChild("jaw").getChild("tooth2");
        this.tooth3 = root.getChild("head").getChild("jaw").getChild("tooth3");
        this.tooth4 = root.getChild("head").getChild("jaw").getChild("tooth4");
        this.tooth5 = root.getChild("head").getChild("jaw").getChild("tooth5");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition pelvis = root.addOrReplaceChild("pelvis",
                CubeListBuilder.create().texOffs(72, 0).addBox(-5F, -1F, -3F, 10F, 6F, 5F),
                PartPose.offsetAndRotation(0F, 4.69F, 1F, 1.5708F, 0F, 0F));
        PartDefinition spine = pelvis.addOrReplaceChild("spine",
                CubeListBuilder.create().texOffs(0, 44).addBox(-2F, -8F, -3F, 4F, 14F, 4F),
                PartPose.offset(0F, -7F, 0.5F));
        PartDefinition back = spine.addOrReplaceChild("back",
                CubeListBuilder.create().texOffs(0, 18).addBox(-5F, -5.5F, -1F, 10F, 13F, 0F),
                PartPose.offset(0F, -1.5F, 2.51F));
        PartDefinition lrib1 = spine.addOrReplaceChild("lrib1",
                CubeListBuilder.create().texOffs(39, 35).mirror().addBox(-2F, -1F, -1F, 3F, 2F, 2F),
                PartPose.offset(4F, -3.58F, -0.5F));
        PartDefinition lrib2 = spine.addOrReplaceChild("lrib2",
                CubeListBuilder.create().texOffs(39, 35).mirror().addBox(-2F, -1F, -1F, 3F, 2F, 2F),
                PartPose.offset(4F, -0.38F, -0.5F));
        PartDefinition lrib3 = spine.addOrReplaceChild("lrib3",
                CubeListBuilder.create().texOffs(39, 35).mirror().addBox(-2F, -1F, -1F, 3F, 2F, 2F),
                PartPose.offset(4F, 2.82F, -0.5F));
        PartDefinition lside = spine.addOrReplaceChild("lside",
                CubeListBuilder.create().texOffs(30, 13).addBox(-0.99F, -5.5F, -3F, 0F, 13F, 5F),
                PartPose.offset(6F, -1.5F, -0.49F));
        PartDefinition neck = spine.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(0, 44).addBox(-2F, -4F, -3F, 4F, 8F, 4F),
                PartPose.offsetAndRotation(0F, -11F, -0.95F, 0.261799F, 0F, 0F));
        PartDefinition headJoint = neck.addOrReplaceChild("headJoint",
                CubeListBuilder.create().texOffs(0, 0).addBox(0F, 0F, 0F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, -3F, 0F, -1.0472F, 0F, 0F));
        PartDefinition rrib1 = spine.addOrReplaceChild("rrib1",
                CubeListBuilder.create().texOffs(39, 35).addBox(-1F, -1F, -1F, 3F, 2F, 2F),
                PartPose.offset(-4F, -3.58F, -0.5F));
        PartDefinition rrib2 = spine.addOrReplaceChild("rrib2",
                CubeListBuilder.create().texOffs(39, 35).addBox(-1F, -1F, -1F, 3F, 2F, 2F),
                PartPose.offset(-4F, -0.38F, -0.5F));
        PartDefinition rrib3 = spine.addOrReplaceChild("rrib3",
                CubeListBuilder.create().texOffs(39, 35).addBox(-1F, -1F, -1F, 3F, 2F, 2F),
                PartPose.offset(-4F, 2.82F, -0.5F));
        PartDefinition rside = spine.addOrReplaceChild("rside",
                CubeListBuilder.create().texOffs(40, 13).addBox(0.99F, -5.5F, -3F, 0F, 13F, 5F),
                PartPose.offset(-6F, -1.5F, -0.49F));
        PartDefinition lleg = root.addOrReplaceChild("lleg",
                CubeListBuilder.create().texOffs(16, 40).mirror().addBox(-2.1F, 0F, -2.1F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(3.5F, 6.4F, 4F, -0.872665F, -0.785398F, 0F));
        PartDefinition lleg2 = lleg.addOrReplaceChild("lleg2",
                CubeListBuilder.create().texOffs(32, 40).mirror().addBox(-2.1F, 0.1F, -3.2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(0F, 9.4F, -0.2F, 0.872665F, 0F, 0F));
        PartDefinition rleg = root.addOrReplaceChild("rleg",
                CubeListBuilder.create().texOffs(16, 40).addBox(-2.1F, 0F, -2.2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(-3.3F, 6.4F, 4.1F, -0.872665F, 0.785398F, 0F));
        PartDefinition rleg2 = rleg.addOrReplaceChild("rleg2",
                CubeListBuilder.create().texOffs(32, 40).addBox(-2.1F, 0.1F, -3.3F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(0F, 9.4F, -0.2F, 0.872665F, 0F, 0F));
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -9.5F, -4.5F, 9F, 9F, 9F),
                PartPose.offset(0F, 6.5F, -20.2F));
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(36, 0).addBox(-4.5F, -0.5F, -4.5F, 9F, 1F, 9F),
                PartPose.offsetAndRotation(0F, 1F, 0F, 0.236556F, 0F, 0.0F));
        PartDefinition tooth1 = jaw.addOrReplaceChild("tooth1",
                CubeListBuilder.create().texOffs(48, 11).addBox(-0.5F, -1F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-4F, -1.5F, -4F));
        PartDefinition tooth2 = jaw.addOrReplaceChild("tooth2",
                CubeListBuilder.create().texOffs(48, 11).addBox(-0.5F, -1F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(-2F, -1.5F, -4F));
        PartDefinition tooth3 = jaw.addOrReplaceChild("tooth3",
                CubeListBuilder.create().texOffs(48, 11).addBox(-0.5F, -1F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -1.5F, -4F));
        PartDefinition tooth4 = jaw.addOrReplaceChild("tooth4",
                CubeListBuilder.create().texOffs(48, 11).addBox(-0.5F, -1F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(2F, -1.5F, -4F));
        PartDefinition tooth5 = jaw.addOrReplaceChild("tooth5",
                CubeListBuilder.create().texOffs(48, 11).addBox(-0.5F, -1F, -0.5F, 1F, 2F, 1F),
                PartPose.offset(4F, -1.5F, -4F));
        PartDefinition shoulders = root.addOrReplaceChild("shoulders",
                CubeListBuilder.create().texOffs(54, 12).addBox(-8F, -2F, -2F, 16F, 4F, 4F),
                PartPose.offsetAndRotation(0F, 5.5F, -14.53F, 1.69978F, 0F, 0F));
        PartDefinition larm1 = shoulders.addOrReplaceChild("larm1",
                CubeListBuilder.create().texOffs(56, 22).mirror().addBox(0F, -2F, -2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(8F, 0.8F, -0.8F, -1.48353F, 0F, 0F));
        PartDefinition larm2 = larm1.addOrReplaceChild("larm2",
                CubeListBuilder.create().texOffs(72, 26).mirror().addBox(-2F, 1F, 3F, 4F, 8F, 4F),
                PartPose.offsetAndRotation(2F, 4F, -2F, -0.829031F, 0F, 0F));
        PartDefinition lfinger1 = larm2.addOrReplaceChild("lfinger1",
                CubeListBuilder.create().texOffs(50, 34).mirror().addBox(-0.5F, -0.5F, -1F, 1F, 5F, 1F),
                PartPose.offset(-1F, 8F, 3F));
        PartDefinition lfinger2 = larm2.addOrReplaceChild("lfinger2",
                CubeListBuilder.create().texOffs(50, 34).mirror().addBox(-0.5F, -0.5F, -1F, 1F, 5F, 1F),
                PartPose.offset(1F, 8F, 3F));
        PartDefinition lfinger3 = larm2.addOrReplaceChild("lfinger3",
                CubeListBuilder.create().texOffs(50, 34).mirror().addBox(-1F, -0.5F, -1F, 1F, 5F, 1F),
                PartPose.offset(-2F, 8F, 5F));
        PartDefinition lfinger4 = larm2.addOrReplaceChild("lfinger4",
                CubeListBuilder.create().texOffs(50, 34).mirror().addBox(0F, -0.5F, -1F, 1F, 5F, 1F),
                PartPose.offset(2F, 8F, 5F));
        PartDefinition rarm1 = shoulders.addOrReplaceChild("rarm1",
                CubeListBuilder.create().texOffs(56, 22).addBox(-4F, -2F, -2F, 4F, 12F, 4F),
                PartPose.offsetAndRotation(-8F, 0.8F, -0.8F, -1.48353F, 0F, 0F));
        PartDefinition rarm2 = rarm1.addOrReplaceChild("rarm2",
                CubeListBuilder.create().texOffs(72, 26).addBox(-2F, 1F, 3F, 4F, 8F, 4F),
                PartPose.offsetAndRotation(-2F, 4F, -2F, -0.829031F, 0F, 0F));
        PartDefinition rfinger1 = rarm2.addOrReplaceChild("rfinger1",
                CubeListBuilder.create().texOffs(50, 34).addBox(-0.5F, -0.5F, -1F, 1F, 5F, 1F),
                PartPose.offset(-1F, 8F, 3F));
        PartDefinition rfinger2 = rarm2.addOrReplaceChild("rfinger2",
                CubeListBuilder.create().texOffs(50, 34).addBox(-0.5F, -0.5F, -1F, 1F, 5F, 1F),
                PartPose.offset(1F, 8F, 3F));
        PartDefinition rfinger3 = rarm2.addOrReplaceChild("rfinger3",
                CubeListBuilder.create().texOffs(50, 34).addBox(0F, -0.5F, -1F, 1F, 5F, 1F),
                PartPose.offset(-3F, 8F, 5F));
        PartDefinition rfinger4 = rarm2.addOrReplaceChild("rfinger4",
                CubeListBuilder.create().texOffs(50, 34).addBox(-1F, -0.5F, -1F, 1F, 5F, 1F),
                PartPose.offset(3F, 8F, 5F));
        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    @Override
    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
        this.attackAnim = entity instanceof LivingEntity living ? living.getAttackAnim(partialTick) : 0.0F;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // 原作用一个「这一 tick 是否位移」的开关切换站立/行走姿态，这里用摆动量近似
        float moving = limbSwingAmount > 0.01F ? 1.0F : 0.0F;

        head.yRot = netHeadYaw / (180F / (float) Math.PI);
        head.xRot = headPitch / (180F / (float) Math.PI);
        head.y = moving == 0 ? -10F : 6.5F;
        head.z = moving == 0 ? -9.20F : -14.2F;

        shoulders.y = (moving == 0 ? -7.5F : 5.50F) + (moving == 0 ? 0.35F : 0F);
        shoulders.z = moving == 0 ? -4.7F : -8.53F;
        shoulders.xRot = moving == 0 ? 0.9143779951198293F : 1.6997761585172775F;

        rleg.xRot = moving == 0 ? -1.4726646259971648F
                : -0.8726646259971648F + Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        rleg.yRot = 0.7853981633974483F;
        lleg.xRot = moving == 0 ? -1.4726646259971648F
                : -0.8726646259971648F + Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        lleg.yRot = -0.7853981633974483F;

        pelvis.xRot = moving == 0 ? 0.7853981633974483F : 1.5707963267948966F;

        pelvis.y = 4.69F + (moving == 0 ? 0.25F : 0F);
        lleg.y = 6.4F + (moving == 0 ? 0.25F : 0F);
        rleg.y = 6.4F + (moving == 0 ? 0.25F : 0F);

        lleg2.xRot = 0.8726646259971648F + (moving == 0 ? 1.3F : 0F);
        rleg2.xRot = 0.8726646259971648F + (moving == 0 ? 1.3F : 0F);

        pelvis.z = moving == 1 ? 5.0F : 7.0F;
        lleg.z = moving == 1 ? 8.5F : 9.5F;
        rleg.z = moving == 1 ? 8.5F : 9.5F;

        float f6 = Mth.sin(attackAnim * (float) Math.PI);
        float f7 = Mth.sin((1.0F - (1.0F - attackAnim) * (1.0F - attackAnim)) * (float) Math.PI);
        rarm1.zRot = 0.0F;
        larm1.zRot = 0.0F;
        rarm1.yRot = 0.1F - f6;
        larm1.yRot = -(0.1F - f6);
        rarm1.xRot = (moving == 0 ? -0.5F : -1.48352986419518F)
                + Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 2.0F * limbSwingAmount * 0.5F;
        larm1.xRot = (moving == 0 ? -0.5F : -1.48352986419518F)
                + Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
        rarm1.xRot -= f6 * 1.2F - f7 * 0.4F;
        larm1.xRot -= f6 * 1.2F - f7 * 0.4F;
        rarm1.zRot += Mth.cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
        larm1.zRot -= Mth.cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
        rarm1.xRot += Mth.sin(ageInTicks * 0.067F) * 0.05F;
        larm1.xRot -= Mth.sin(ageInTicks * 0.067F) * 0.05F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}

