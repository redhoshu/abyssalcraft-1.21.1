package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.common.entity.boss.EntityChagarothFist;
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
 * ChagarothFistModel：由 1.12 模型 ModelChagarothFist.java 自动转换（64x32 贴图）。
 */
public class ChagarothFistModel<T extends Entity> extends EntityModel<T> {

    private final ModelPart root;
// ---- fields ----
    private final ModelPart arm1;
    private final ModelPart arm2;
    private final ModelPart arm3;
    private final ModelPart eye;
    private final ModelPart finger1;
    private final ModelPart finger12;
    private final ModelPart finger13;
    private final ModelPart finger2;
    private final ModelPart finger22;
    private final ModelPart finger23;
    private final ModelPart finger3;
    private final ModelPart finger32;
    private final ModelPart finger33;
    private final ModelPart finger4;
    private final ModelPart finger42;
    private final ModelPart finger43;
    private final ModelPart finger5;
    private final ModelPart finger52;
    private final ModelPart finger53;
    private final ModelPart ground;
    private final ModelPart palm1;
    private final ModelPart palm2;

    public ChagarothFistModel(ModelPart root) {
        this.root = root;
        this.arm1 = root.getChild("arm1");
        this.arm2 = root.getChild("arm2");
        this.arm3 = root.getChild("arm3");
        this.eye = root.getChild("eye");
        this.finger1 = root.getChild("finger1");
        this.finger12 = root.getChild("finger12");
        this.finger13 = root.getChild("finger13");
        this.finger2 = root.getChild("finger2");
        this.finger22 = root.getChild("finger22");
        this.finger23 = root.getChild("finger23");
        this.finger3 = root.getChild("finger3");
        this.finger32 = root.getChild("finger32");
        this.finger33 = root.getChild("finger33");
        this.finger4 = root.getChild("finger4");
        this.finger42 = root.getChild("finger42");
        this.finger43 = root.getChild("finger43");
        this.finger5 = root.getChild("finger5");
        this.finger52 = root.getChild("finger52");
        this.finger53 = root.getChild("finger53");
        this.ground = root.getChild("ground");
        this.palm1 = root.getChild("palm1");
        this.palm2 = root.getChild("palm2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition arm1 = root.addOrReplaceChild("arm1",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, 0F, 2F, 14F, 2F),
                PartPose.offset(-1F, 15F, -1F));
        PartDefinition ground = root.addOrReplaceChild("ground",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(0F, 0F, 0F, 6F, 1F, 6F),
                PartPose.offset(-3F, 23F, -3F));
        PartDefinition arm2 = root.addOrReplaceChild("arm2",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1F, -5F, -1F, 2F, 5F, 2F),
                PartPose.offset(0F, 15.5F, 0F));
        PartDefinition arm3 = root.addOrReplaceChild("arm3",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1F, -4F, -1F, 2F, 4F, 2F),
                PartPose.offset(0F, 11F, 1.5F));
        PartDefinition palm1 = root.addOrReplaceChild("palm1",
                CubeListBuilder.create().texOffs(26, 0).mirror().addBox(0F, 0F, 0F, 6F, 1F, 4F),
                PartPose.offset(-3F, 5F, 0.5F));
        PartDefinition palm2 = root.addOrReplaceChild("palm2",
                CubeListBuilder.create().texOffs(42, 0).mirror().addBox(0F, 0F, 0F, 4F, 1F, 3F),
                PartPose.offset(-2F, 6F, 0.5F));
        PartDefinition finger1 = root.addOrReplaceChild("finger1",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(0F, -3F, 0F, 1F, 3F, 1F),
                PartPose.offset(-3F, 5.5F, 4F));
        PartDefinition finger2 = root.addOrReplaceChild("finger2",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(0F, -3F, 0F, 1F, 3F, 1F),
                PartPose.offset(-1.5F, 5.5F, 4F));
        PartDefinition finger3 = root.addOrReplaceChild("finger3",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(0F, -3F, 0F, 1F, 3F, 1F),
                PartPose.offset(0F, 5.5F, 4F));
        PartDefinition finger4 = root.addOrReplaceChild("finger4",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(0F, -3F, 0F, 1F, 3F, 1F),
                PartPose.offset(1.5F, 5.5F, 4F));
        PartDefinition finger5 = root.addOrReplaceChild("finger5",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(0F, -3F, 0F, 1F, 3F, 1F),
                PartPose.offset(2F, 5.5F, 3F));
        PartDefinition finger12 = root.addOrReplaceChild("finger12",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(0F, -3F, 0F, 1F, 3F, 1F),
                PartPose.offset(-3F, 3.5F, 5F));
        PartDefinition finger22 = root.addOrReplaceChild("finger22",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(0F, -3F, 0F, 1F, 3F, 1F),
                PartPose.offset(-1.5F, 3.5F, 5F));
        PartDefinition finger32 = root.addOrReplaceChild("finger32",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(0F, -3F, 0F, 1F, 3F, 1F),
                PartPose.offset(0F, 3.5F, 5F));
        PartDefinition finger42 = root.addOrReplaceChild("finger42",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(0F, -3F, 0F, 1F, 3F, 1F),
                PartPose.offset(1.5F, 3.5F, 5F));
        PartDefinition finger52 = root.addOrReplaceChild("finger52",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(0F, -3F, 0F, 1F, 3F, 1F),
                PartPose.offset(3F, 3.5F, 2F));
        PartDefinition finger13 = root.addOrReplaceChild("finger13",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(0F, -3F, 0F, 1F, 3F, 1F),
                PartPose.offset(-3F, 1F, 5F));
        PartDefinition finger23 = root.addOrReplaceChild("finger23",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(0F, -3F, 0F, 1F, 3F, 1F),
                PartPose.offset(-1.5F, 1F, 5F));
        PartDefinition finger33 = root.addOrReplaceChild("finger33",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(0F, -3F, 0F, 1F, 3F, 1F),
                PartPose.offset(0F, 1F, 5F));
        PartDefinition finger43 = root.addOrReplaceChild("finger43",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(0F, -3F, 0F, 1F, 3F, 1F),
                PartPose.offset(1.5F, 1F, 5F));
        PartDefinition finger53 = root.addOrReplaceChild("finger53",
                CubeListBuilder.create().texOffs(8, 0).mirror().addBox(0F, -1F, 0F, 1F, 1F, 1F),
                PartPose.offset(3F, 1F, 3F));
        PartDefinition eye = root.addOrReplaceChild("eye",
                CubeListBuilder.create().texOffs(8, 7).mirror().addBox(-1.5F, -3F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(0F, 6F, 1F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    this.eye.yRot = netHeadYaw / (180F / (float)Math.PI);
    this.eye.xRot = netHeadYaw / (180F / (float)Math.PI);
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
