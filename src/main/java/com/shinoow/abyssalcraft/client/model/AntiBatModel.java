package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.anti.EntityAntiBat;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 反蝙蝠模型。原版 {@code BatModel} 的泛型写死在 {@code Bat} 上，无法直接喂给自定义实体，
 * 所以这里按原版几何（32×32 贴图、body/head/双翼/翼尖/脚）复制一份，
 * 翅膀扇动改由 tickCount 驱动（不依赖原版蝙蝠的 animation state）。
 */
public class AntiBatModel extends HierarchicalModel<EntityAntiBat> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "anti_bat"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart rightWingTip;
    private final ModelPart leftWingTip;

    public AntiBatModel(ModelPart root) {
        super(RenderType::entityCutout);
        this.root = root;
        ModelPart body = root.getChild("body");
        this.head = root.getChild("head");
        this.rightWing = body.getChild("right_wing");
        this.rightWingTip = this.rightWing.getChild("right_wing_tip");
        this.leftWing = body.getChild("left_wing");
        this.leftWingTip = this.leftWing.getChild("left_wing_tip");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 5.0F, 2.0F),
                PartPose.offset(0.0F, 17.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 7).addBox(-2.0F, -3.0F, -1.0F, 4.0F, 3.0F, 2.0F),
                PartPose.offset(0.0F, 17.0F, 0.0F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(1, 15).addBox(-2.5F, -4.0F, 0.0F, 3.0F, 5.0F, 0.0F),
                PartPose.offset(-1.5F, -2.0F, 0.0F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(8, 15).addBox(-0.1F, -3.0F, 0.0F, 3.0F, 5.0F, 0.0F),
                PartPose.offset(1.1F, -3.0F, 0.0F));
        PartDefinition rightWing = body.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(12, 0).addBox(-2.0F, -2.0F, 0.0F, 2.0F, 7.0F, 0.0F),
                PartPose.offset(-1.5F, 0.0F, 0.0F));
        rightWing.addOrReplaceChild("right_wing_tip",
                CubeListBuilder.create().texOffs(16, 0).addBox(-6.0F, -2.0F, 0.0F, 6.0F, 8.0F, 0.0F),
                PartPose.offset(-2.0F, 0.0F, 0.0F));
        PartDefinition leftWing = body.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(12, 7).addBox(0.0F, -2.0F, 0.0F, 2.0F, 7.0F, 0.0F),
                PartPose.offset(1.5F, 0.0F, 0.0F));
        leftWing.addOrReplaceChild("left_wing_tip",
                CubeListBuilder.create().texOffs(16, 8).addBox(0.0F, -2.0F, 0.0F, 6.0F, 8.0F, 0.0F),
                PartPose.offset(2.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("feet",
                CubeListBuilder.create().texOffs(16, 16).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 2.0F, 0.0F),
                PartPose.offset(0.0F, 5.0F, 0.0F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(EntityAntiBat entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.head.yRot = netHeadYaw * (float) (Math.PI / 180.0);
        this.head.xRot = headPitch * (float) (Math.PI / 180.0);
        float flap = Mth.cos(ageInTicks * 1.3F) * 0.6F;
        this.rightWing.zRot = flap - 0.2F;
        this.leftWing.zRot = -flap + 0.2F;
        this.rightWingTip.zRot = flap * 0.6F;
        this.leftWingTip.zRot = -flap * 0.6F;
    }
}
