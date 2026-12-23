package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.common.entity.shadow.EntityShadowMonster;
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
 * ShadowMonsterModel：由 1.12 模型 ModelShadowMonster.java 自动转换（64x32 贴图）。
 */
public class ShadowMonsterModel<T extends Entity> extends EntityModel<T> {

    private final ModelPart root;
// ---- fields ----
    private final ModelPart Back1;
    private final ModelPart Back2;
    private final ModelPart Back3;
    private final ModelPart Back4;
    private final ModelPart Back5;
    private final ModelPart Back6;
    private final ModelPart Back7;
    private final ModelPart Back8;
    private final ModelPart Back9;
    private final ModelPart Body1;
    private final ModelPart Body2;
    private final ModelPart Body3;
    private final ModelPart Head;
    private final ModelPart Larm1;
    private final ModelPart Larm2;
    private final ModelPart Lshoulder1;
    private final ModelPart Lshoulder2;
    private final ModelPart Rarm1;
    private final ModelPart Rarm2;
    private final ModelPart Rshoulder1;
    private final ModelPart Rshoulder2;

    public ShadowMonsterModel(ModelPart root) {
        this.root = root;
        this.Back1 = root.getChild("Back1");
        this.Back2 = root.getChild("Back2");
        this.Back3 = root.getChild("Back3");
        this.Back4 = root.getChild("Back4");
        this.Back5 = root.getChild("Back5");
        this.Back6 = root.getChild("Back6");
        this.Back7 = root.getChild("Back7");
        this.Back8 = root.getChild("Back8");
        this.Back9 = root.getChild("Back9");
        this.Body1 = root.getChild("Body1");
        this.Body2 = root.getChild("Body2");
        this.Body3 = root.getChild("Body3");
        this.Head = root.getChild("Head");
        this.Larm1 = root.getChild("Larm1");
        this.Larm2 = root.getChild("Larm2");
        this.Lshoulder1 = root.getChild("Lshoulder1");
        this.Lshoulder2 = root.getChild("Lshoulder2");
        this.Rarm1 = root.getChild("Rarm1");
        this.Rarm2 = root.getChild("Rarm2");
        this.Rshoulder1 = root.getChild("Rshoulder1");
        this.Rshoulder2 = root.getChild("Rshoulder2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition Head = root.addOrReplaceChild("Head",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-3.5F, -7F, -3.5F, 7F, 7F, 7F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition Body1 = root.addOrReplaceChild("Body1",
                CubeListBuilder.create().texOffs(20, 14).mirror().addBox(-1.5F, -1F, -1.5F, 3F, 10F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition Body2 = root.addOrReplaceChild("Body2",
                CubeListBuilder.create().texOffs(28, 0).mirror().addBox(0F, 0F, 0F, 3F, 6F, 3F),
                PartPose.offset(-1.5F, 7F, 2F));
        PartDefinition Body3 = root.addOrReplaceChild("Body3",
                CubeListBuilder.create().texOffs(28, 0).mirror().addBox(0F, 0F, 0F, 3F, 6F, 3F),
                PartPose.offset(-1.5F, 11F, 2.5F));
        PartDefinition Lshoulder1 = root.addOrReplaceChild("Lshoulder1",
                CubeListBuilder.create().texOffs(40, 0).mirror().addBox(0F, 0F, 0F, 3F, 2F, 2F),
                PartPose.offset(1.5F, 0F, 0F));
        PartDefinition Rshoulder1 = root.addOrReplaceChild("Rshoulder1",
                CubeListBuilder.create().texOffs(40, 0).mirror().addBox(0F, 0F, 0F, 3F, 2F, 2F),
                PartPose.offset(-4.5F, 0F, 0F));
        PartDefinition Lshoulder2 = root.addOrReplaceChild("Lshoulder2",
                CubeListBuilder.create().texOffs(40, 0).mirror().addBox(0F, 0F, 0F, 3F, 2F, 2F),
                PartPose.offset(1.5F, 5F, 2F));
        PartDefinition Rshoulder2 = root.addOrReplaceChild("Rshoulder2",
                CubeListBuilder.create().texOffs(40, 0).mirror().addBox(0F, 0F, 0F, 3F, 2F, 2F),
                PartPose.offset(-4.5F, 5F, 2F));
        PartDefinition Larm1 = root.addOrReplaceChild("Larm1",
                CubeListBuilder.create().texOffs(0, 14).mirror().addBox(0F, -1F, -7F, 2F, 2F, 8F),
                PartPose.offset(4.5F, 1F, 1F));
        PartDefinition Larm2 = root.addOrReplaceChild("Larm2",
                CubeListBuilder.create().texOffs(0, 14).mirror().addBox(0F, -1F, -7F, 2F, 2F, 8F),
                PartPose.offset(4.5F, 6F, 3F));
        PartDefinition Rarm1 = root.addOrReplaceChild("Rarm1",
                CubeListBuilder.create().texOffs(0, 14).mirror().addBox(-2F, -1F, -7F, 2F, 2F, 8F),
                PartPose.offset(-4.5F, 1F, 1F));
        PartDefinition Rarm2 = root.addOrReplaceChild("Rarm2",
                CubeListBuilder.create().texOffs(0, 14).mirror().addBox(-2F, -1F, -7F, 2F, 2F, 8F),
                PartPose.offset(-4.5F, 6F, 3F));
        PartDefinition Back1 = root.addOrReplaceChild("Back1",
                CubeListBuilder.create().texOffs(50, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-0.5F, 2F, 4F));
        PartDefinition Back2 = root.addOrReplaceChild("Back2",
                CubeListBuilder.create().texOffs(50, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-0.5F, 4F, 5F));
        PartDefinition Back3 = root.addOrReplaceChild("Back3",
                CubeListBuilder.create().texOffs(50, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-0.5F, 0F, 3F));
        PartDefinition Back4 = root.addOrReplaceChild("Back4",
                CubeListBuilder.create().texOffs(50, 0).mirror().addBox(0F, 0F, 0F, 1F, 1F, 2F),
                PartPose.offset(-0.5F, 8F, 4.5F));
        PartDefinition Back5 = root.addOrReplaceChild("Back5",
                CubeListBuilder.create().texOffs(50, 0).mirror().addBox(0F, 0F, 0F, 1F, 1F, 2F),
                PartPose.offset(-0.5F, 10F, 4.5F));
        PartDefinition Back6 = root.addOrReplaceChild("Back6",
                CubeListBuilder.create().texOffs(50, 0).mirror().addBox(0F, 0F, 0F, 1F, 1F, 2F),
                PartPose.offset(-0.5F, 12F, 4.5F));
        PartDefinition Back7 = root.addOrReplaceChild("Back7",
                CubeListBuilder.create().texOffs(50, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-0.5F, 14F, 3.5F));
        PartDefinition Back8 = root.addOrReplaceChild("Back8",
                CubeListBuilder.create().texOffs(50, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-0.5F, 15.5F, 2.5F));
        PartDefinition Back9 = root.addOrReplaceChild("Back9",
                CubeListBuilder.create().texOffs(50, 0).mirror().addBox(0F, 0F, 0F, 1F, 2F, 1F),
                PartPose.offset(-0.5F, 17F, 1.5F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    this.Head.yRot = netHeadYaw / (180F / (float)Math.PI);
    this.Head.xRot = headPitch / (180F / (float)Math.PI);
    this.Rarm1.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.Larm1.xRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.Rarm2.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F * 0.1F;
    this.Larm2.xRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F * 0.1F;
    this.Rarm1.zRot = 0.0F;
    this.Larm1.zRot = 0.0F;
    this.Rarm2.zRot = 0.0F;
    this.Larm2.zRot = 0.0F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
