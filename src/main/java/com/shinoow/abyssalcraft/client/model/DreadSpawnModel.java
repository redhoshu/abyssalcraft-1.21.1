package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.common.entity.dread.EntityDreadSpawn;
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
 * DreadSpawnModel：由 1.12 模型 ModelDreadSpawn.java 自动转换（32x32 贴图）。
 */
public class DreadSpawnModel<T extends Entity> extends EntityModel<T> {

    private final ModelPart root;
// ---- fields ----
    private final ModelPart arm;
    private final ModelPart arm1;
    private final ModelPart arm2;
    private final ModelPart arm3;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart t1;
    private final ModelPart t11;
    private final ModelPart t12;
    private final ModelPart t13;
    private final ModelPart t2;
    private final ModelPart t21;
    private final ModelPart t22;
    private final ModelPart t23;
    private final ModelPart t3;
    private final ModelPart t31;
    private final ModelPart t32;
    private final ModelPart t33;
    private final ModelPart thing;

    public DreadSpawnModel(ModelPart root) {
        this.root = root;
        this.arm = root.getChild("arm");
        this.arm1 = root.getChild("arm").getChild("arm1");
        this.arm2 = root.getChild("arm").getChild("arm1").getChild("arm2");
        this.arm3 = root.getChild("arm").getChild("arm1").getChild("arm2").getChild("arm3");
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.jaw = root.getChild("head").getChild("jaw");
        this.t1 = root.getChild("thing").getChild("t1");
        this.t11 = root.getChild("thing").getChild("t1").getChild("t11");
        this.t12 = root.getChild("thing").getChild("t1").getChild("t11").getChild("t12");
        this.t13 = root.getChild("thing").getChild("t1").getChild("t11").getChild("t12").getChild("t13");
        this.t2 = root.getChild("thing").getChild("t2");
        this.t21 = root.getChild("thing").getChild("t2").getChild("t21");
        this.t22 = root.getChild("thing").getChild("t2").getChild("t21").getChild("t22");
        this.t23 = root.getChild("thing").getChild("t2").getChild("t21").getChild("t22").getChild("t23");
        this.t3 = root.getChild("thing").getChild("t3");
        this.t31 = root.getChild("thing").getChild("t3").getChild("t31");
        this.t32 = root.getChild("thing").getChild("t3").getChild("t31").getChild("t32");
        this.t33 = root.getChild("thing").getChild("t3").getChild("t31").getChild("t32").getChild("t33");
        this.thing = root.getChild("thing");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 17).mirror().addBox(-3F, -3F, -3F, 6F, 5F, 6F),
                PartPose.offset(0F, 22F, 0F));
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 4).mirror().addBox(-1.5F, -4F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, 19F, 0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(12, 4).mirror().addBox(-1.5F, -1F, -1.5F, 3F, 1F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition thing = root.addOrReplaceChild("thing",
                CubeListBuilder.create().texOffs(0, 10).mirror().addBox(0F, -1F, -3F, 6F, 1F, 6F),
                PartPose.offset(3F, 21F, 2F));
        PartDefinition t1 = thing.addOrReplaceChild("t1",
                CubeListBuilder.create().texOffs(10, 5).mirror().addBox(0F, -1F, -3F, 1F, 1F, 1F),
                PartPose.offset(4F, -1F, 2F));
        PartDefinition t11 = t1.addOrReplaceChild("t11",
                CubeListBuilder.create().texOffs(10, 5).mirror().addBox(0F, -1F, -3F, 1F, 1F, 1F),
                PartPose.offset(0F, -1F, 0F));
        PartDefinition t12 = t11.addOrReplaceChild("t12",
                CubeListBuilder.create().texOffs(10, 5).mirror().addBox(0F, -1F, -3F, 1F, 1F, 1F),
                PartPose.offset(0F, -1F, 0F));
        PartDefinition t13 = t12.addOrReplaceChild("t13",
                CubeListBuilder.create().texOffs(10, 5).mirror().addBox(0F, -1F, -3F, 1F, 1F, 1F),
                PartPose.offset(0F, -1F, 0F));
        PartDefinition t2 = thing.addOrReplaceChild("t2",
                CubeListBuilder.create().texOffs(10, 5).mirror().addBox(0F, -1F, -3F, 1F, 1F, 1F),
                PartPose.offset(4F, -1F, 4F));
        PartDefinition t21 = t2.addOrReplaceChild("t21",
                CubeListBuilder.create().texOffs(10, 5).mirror().addBox(0F, -1F, -3F, 1F, 1F, 1F),
                PartPose.offset(0F, -1F, 0F));
        PartDefinition t22 = t21.addOrReplaceChild("t22",
                CubeListBuilder.create().texOffs(10, 5).mirror().addBox(0F, -1F, -3F, 1F, 1F, 1F),
                PartPose.offset(0F, -1F, 0F));
        PartDefinition t23 = t22.addOrReplaceChild("t23",
                CubeListBuilder.create().texOffs(10, 5).mirror().addBox(0F, -1F, -3F, 1F, 1F, 1F),
                PartPose.offset(0F, -1F, 0F));
        PartDefinition t3 = thing.addOrReplaceChild("t3",
                CubeListBuilder.create().texOffs(10, 5).mirror().addBox(0F, -1F, -3F, 1F, 1F, 1F),
                PartPose.offset(1F, -1F, 0F));
        PartDefinition t31 = t3.addOrReplaceChild("t31",
                CubeListBuilder.create().texOffs(10, 5).mirror().addBox(0F, -1F, -3F, 1F, 1F, 1F),
                PartPose.offset(0F, -1F, 0F));
        PartDefinition t32 = t31.addOrReplaceChild("t32",
                CubeListBuilder.create().texOffs(10, 5).mirror().addBox(0F, -1F, -3F, 1F, 1F, 1F),
                PartPose.offset(0F, -1F, 0F));
        PartDefinition t33 = t32.addOrReplaceChild("t33",
                CubeListBuilder.create().texOffs(10, 5).mirror().addBox(0F, -1F, -3F, 1F, 1F, 1F),
                PartPose.offset(0F, -1F, 0F));
        PartDefinition arm = root.addOrReplaceChild("arm",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1F, -1F, -3F, 2F, 2F, 2F),
                PartPose.offset(-2F, 22F, 0F));
        PartDefinition arm1 = arm.addOrReplaceChild("arm1",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1F, -1F, -3F, 2F, 2F, 2F),
                PartPose.offset(0F, 0F, -2F));
        PartDefinition arm2 = arm1.addOrReplaceChild("arm2",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(-1F, -1F, -2F, 2F, 2F, 2F),
                PartPose.offset(0F, 0F, -3F));
        PartDefinition arm3 = arm2.addOrReplaceChild("arm3",
                CubeListBuilder.create().texOffs(16, 0).mirror().addBox(-1F, -1F, -2F, 2F, 2F, 2F),
                PartPose.offset(0F, 0F, -2F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    this.arm.yRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    float f15 = 0.02F * (entity.getId() % 10);
    this.arm1.yRot = Mth.sin(ageInTicks * f15) * 4.5F * (float)Math.PI / 180.0F;
    this.arm2.yRot = Mth.sin(ageInTicks * f15) * 4.5F * (float)Math.PI / 180.0F;
    this.arm3.yRot = Mth.sin(ageInTicks * f15) * 4.5F * (float)Math.PI / 180.0F;
    this.thing.zRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    this.head.yRot = netHeadYaw / (180F / (float)Math.PI);
    float f16 = 0.03F;
    this.t1.zRot = Mth.cos(ageInTicks * f16) * 4.25F * (float)Math.PI / 180.0F;
    this.t11.zRot = Mth.cos(ageInTicks * f16) * 4.25F * (float)Math.PI / 180.0F;
    this.t12.zRot = Mth.cos(ageInTicks * f16) * 4.25F * (float)Math.PI / 180.0F;
    this.t13.zRot = Mth.cos(ageInTicks * f16) * 4.25F * (float)Math.PI / 180.0F;
    float f17 = 0.04F;
    this.t2.zRot = Mth.cos(ageInTicks * f17) * 4.25F * (float)Math.PI / 180.0F;
    this.t21.zRot = Mth.cos(ageInTicks * f17) * 4.25F * (float)Math.PI / 180.0F;
    this.t22.zRot = Mth.cos(ageInTicks * f17) * 4.25F * (float)Math.PI / 180.0F;
    this.t23.zRot = Mth.cos(ageInTicks * f17) * 4.25F * (float)Math.PI / 180.0F;
    float f18 = -0.04F;
    this.t3.zRot = Mth.cos(ageInTicks * f18) * 4.25F * (float)Math.PI / 180.0F;
    this.t31.zRot = Mth.cos(ageInTicks * f18) * 4.25F * (float)Math.PI / 180.0F;
    this.t32.zRot = Mth.cos(ageInTicks * f18) * 4.25F * (float)Math.PI / 180.0F;
    this.t33.zRot = Mth.cos(ageInTicks * f18) * 4.25F * (float)Math.PI / 180.0F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
