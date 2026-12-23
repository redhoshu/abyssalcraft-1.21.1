package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.common.entity.shadow.EntityShadowCreature;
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
 * ShadowCreatureModel：由 1.12 模型 ModelShadowCreature.java 自动转换（32x32 贴图）。
 */
public class ShadowCreatureModel<T extends Entity> extends EntityModel<T> {

    private final ModelPart root;
// ---- fields ----
    private final ModelPart Body;
    private final ModelPart Head1;
    private final ModelPart LeftArm1;
    private final ModelPart LeftArm2;
    private final ModelPart RightArm1;
    private final ModelPart RightArm2;
    private final ModelPart Tail1;
    private final ModelPart Tail2;
    private final ModelPart Tail3;
    private final ModelPart Tail4;
    private final ModelPart Tail5;
    private final ModelPart Tail6;
    private final ModelPart Tail7;

    public ShadowCreatureModel(ModelPart root) {
        this.root = root;
        this.Body = root.getChild("Body");
        this.Head1 = root.getChild("Head1");
        this.LeftArm1 = root.getChild("LeftArm1");
        this.LeftArm2 = root.getChild("LeftArm2");
        this.RightArm1 = root.getChild("RightArm1");
        this.RightArm2 = root.getChild("RightArm2");
        this.Tail1 = root.getChild("Tail1");
        this.Tail2 = root.getChild("Tail2");
        this.Tail3 = root.getChild("Tail3");
        this.Tail4 = root.getChild("Tail4");
        this.Tail5 = root.getChild("Tail5");
        this.Tail6 = root.getChild("Tail6");
        this.Tail7 = root.getChild("Tail7");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition Body = root.addOrReplaceChild("Body",
                CubeListBuilder.create().texOffs(12, 22).mirror().addBox(0F, 0F, 0F, 3F, 3F, 7F),
                PartPose.offset(-3F, 12F, -1F));
        PartDefinition Head1 = root.addOrReplaceChild("Head1",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-3F, -5F, -3F, 5F, 5F, 5F),
                PartPose.offset(-1F, 12F, 0F));
        PartDefinition Tail1 = root.addOrReplaceChild("Tail1",
                CubeListBuilder.create().texOffs(18, 15).mirror().addBox(0F, 0F, 0F, 2F, 2F, 5F),
                PartPose.offset(-2.46667F, 12.5F, 6F));
        PartDefinition Tail2 = root.addOrReplaceChild("Tail2",
                CubeListBuilder.create().texOffs(26, 12).mirror().addBox(0F, 0F, 0F, 1F, 1F, 2F),
                PartPose.offset(-2F, 14F, 9F));
        PartDefinition Tail3 = root.addOrReplaceChild("Tail3",
                CubeListBuilder.create().texOffs(23, 7).mirror().addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(-1F, 14.5F, 9F));
        PartDefinition Tail4 = root.addOrReplaceChild("Tail4",
                CubeListBuilder.create().texOffs(23, 7).mirror().addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(-1F, 13.5F, 7F));
        PartDefinition Tail5 = root.addOrReplaceChild("Tail5",
                CubeListBuilder.create().texOffs(23, 7).mirror().addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(-5F, 14.5F, 9F));
        PartDefinition Tail6 = root.addOrReplaceChild("Tail6",
                CubeListBuilder.create().texOffs(23, 7).mirror().addBox(0F, 0F, 0F, 3F, 1F, 1F),
                PartPose.offset(-5F, 13.5F, 7F));
        PartDefinition Tail7 = root.addOrReplaceChild("Tail7",
                CubeListBuilder.create().texOffs(26, 12).mirror().addBox(0F, 0F, 0F, 1F, 1F, 2F),
                PartPose.offset(-2F, 13F, 7F));
        PartDefinition LeftArm1 = root.addOrReplaceChild("LeftArm1",
                CubeListBuilder.create().texOffs(11, 19).mirror().addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offset(0F, 13F, 0F));
        PartDefinition RightArm1 = root.addOrReplaceChild("RightArm1",
                CubeListBuilder.create().texOffs(11, 19).mirror().addBox(0F, 0F, 0F, 2F, 1F, 1F),
                PartPose.offset(-5F, 13F, 0F));
        PartDefinition LeftArm2 = root.addOrReplaceChild("LeftArm2",
                CubeListBuilder.create().texOffs(0, 22).mirror().addBox(0F, 0F, -5F, 1F, 1F, 5F),
                PartPose.offset(1F, 13F, 0F));
        PartDefinition RightArm2 = root.addOrReplaceChild("RightArm2",
                CubeListBuilder.create().texOffs(0, 22).mirror().addBox(0F, 0F, -5F, 1F, 1F, 5F),
                PartPose.offset(-5F, 13F, 0F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    this.Head1.yRot = netHeadYaw / (180F / (float)Math.PI);
    this.Head1.xRot = headPitch / (180F / (float)Math.PI);
    this.RightArm2.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.LeftArm2.xRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.RightArm2.zRot = 0.0F;
    this.LeftArm2.zRot = 0.0F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
