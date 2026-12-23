package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.common.entity.dread.EntityDreadling;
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
 * DreadlingModel：由 1.12 模型 ModelDreadling.java 自动转换（64x32 贴图）。
 */
public class DreadlingModel<T extends Entity> extends EntityModel<T> {

    private final ModelPart root;
// ---- fields ----
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftarm;
    private final ModelPart leftleg;
    private final ModelPart rightarm;
    private final ModelPart rightleg;

    public DreadlingModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.leftarm = root.getChild("leftarm");
        this.leftleg = root.getChild("leftleg");
        this.rightarm = root.getChild("rightarm");
        this.rightleg = root.getChild("rightleg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-4F, -8F, -4F, 8F, 8F, 8F),
                PartPose.offset(0F, 10F, 0F));
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 16).mirror().addBox(-4F, 0F, -2F, 8F, 12F, 4F),
                PartPose.offset(0F, 10F, 0F));
        PartDefinition rightarm = root.addOrReplaceChild("rightarm",
                CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-3F, -2F, -2F, 4F, 7F, 4F),
                PartPose.offset(-5F, 12F, 0F));
        PartDefinition leftarm = root.addOrReplaceChild("leftarm",
                CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1F, -2F, -2F, 4F, 11F, 4F),
                PartPose.offset(5F, 12F, 0F));
        PartDefinition rightleg = root.addOrReplaceChild("rightleg",
                CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2F, 0F, -2F, 4F, 12F, 4F),
                PartPose.offset(-2F, 21F, 0F));
        PartDefinition leftleg = root.addOrReplaceChild("leftleg",
                CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2F, 0F, -2F, 4F, 8F, 4F),
                PartPose.offset(2F, 21F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    this.head.yRot = netHeadYaw / (180F / (float)Math.PI);
    this.head.xRot = headPitch / (180F / (float)Math.PI);
    this.rightarm.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
    this.leftarm.xRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
    this.rightarm.zRot = 0.0F;
    this.leftarm.zRot = 0.0F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
