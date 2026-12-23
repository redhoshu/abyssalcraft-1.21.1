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

/**
 * 深渊之龙（小龙 / Boss 阿索拉）共用模型。
 * <p>
 * 几何严格照搬原作 {@code ModelDragonMinion} / {@code ModelDragonBoss}——两者盒体完全一致，
 * 只有贴图与渲染缩放不同（0.5 / 1.5）。
 * <p>
 * <b>关键</b>：原作是 1.12 那套「命名盒子 + setTextureOffset」写法（{@code addBox("upperlip", ...)} 配合
 * {@code setTextureOffset("head.upperlip", 176, 44)}）。自动转换时把盒子名丢了、纹理偏移全部写成了
 * {@code texOffs(0, 0)}，导致整条龙每个面都采样贴图左上角那块墨绿区域——看上去就是「一条纯绿的末影龙」。
 * 这里把每个命名盒子按原作 {@code setTextureOffset} 逐个还原，一个部件可以挂多个不同 UV 的盒子。
 * <p>
 * 渲染姿势（脖子 5 节 / 尾巴 12 节 / 双翼镜像 + 双面剔除）也照抄原作 render()：
 * 没有原作的路径历史（getMovementOffsets），摆动用动画时间合成同样形态的正弦摆动。
 */
public class DragonModel<T extends Entity> extends EntityModel<T> {

    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart neck;
    private final ModelPart body;
    private final ModelPart wing;
    private final ModelPart wingTip;
    private final ModelPart frontLeg;
    private final ModelPart frontLegTip;
    private final ModelPart frontFoot;
    private final ModelPart rearLeg;
    private final ModelPart rearLegTip;
    private final ModelPart rearFoot;

    public DragonModel(ModelPart root) {
        this.head = root.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.neck = root.getChild("neck");
        this.body = root.getChild("body");
        this.wing = root.getChild("wing");
        this.wingTip = this.wing.getChild("wingTip");
        this.frontLeg = root.getChild("frontLeg");
        this.frontLegTip = this.frontLeg.getChild("frontLegTip");
        this.frontFoot = this.frontLegTip.getChild("frontFoot");
        this.rearLeg = root.getChild("rearLeg");
        this.rearLegTip = this.rearLeg.getChild("rearLegTip");
        this.rearFoot = this.rearLegTip.getChild("rearFoot");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // 头：f1 = -16 的原作坐标已经折算进 z
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(176, 44).addBox(-6.0F, -1.0F, -24.0F, 12.0F, 5.0F, 16.0F)
                .texOffs(112, 30).addBox(-8.0F, -8.0F, -10.0F, 16.0F, 16.0F, 16.0F)
                .texOffs(0, 0).mirror().addBox(-5.0F, -12.0F, -4.0F, 2.0F, 4.0F, 6.0F)
                .texOffs(112, 0).addBox(-5.0F, -3.0F, -22.0F, 2.0F, 2.0F, 4.0F)
                .mirror(false).texOffs(0, 0).addBox(3.0F, -12.0F, -4.0F, 2.0F, 4.0F, 6.0F)
                .texOffs(112, 0).addBox(3.0F, -3.0F, -22.0F, 2.0F, 2.0F, 4.0F),
                PartPose.ZERO);
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(176, 65).addBox(-6.0F, 0.0F, -16.0F, 12.0F, 4.0F, 16.0F),
                PartPose.offset(0.0F, 4.0F, -8.0F));

        // 脖子：渲染时按段实例化 5 次，位置由 renderDragon 逐帧计算
        root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(192, 104).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F)
                .texOffs(48, 0).addBox(-1.0F, -9.0F, -3.0F, 2.0F, 4.0F, 6.0F),
                PartPose.ZERO);

        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-12.0F, 0.0F, -16.0F, 24.0F, 24.0F, 64.0F)
                .texOffs(220, 53).addBox(-1.0F, -6.0F, -10.0F, 2.0F, 6.0F, 12.0F)
                .texOffs(220, 53).addBox(-1.0F, -6.0F, 10.0F, 2.0F, 6.0F, 12.0F)
                .texOffs(220, 53).addBox(-1.0F, -6.0F, 30.0F, 2.0F, 6.0F, 12.0F),
                PartPose.offset(0.0F, 4.0F, 8.0F));

        PartDefinition wing = root.addOrReplaceChild("wing", CubeListBuilder.create()
                .texOffs(112, 88).addBox(-56.0F, -4.0F, -4.0F, 56.0F, 8.0F, 8.0F)
                .texOffs(-56, 88).addBox(-56.0F, 0.0F, 2.0F, 56.0F, 0.0F, 56.0F),
                PartPose.offset(-12.0F, 5.0F, 2.0F));
        wing.addOrReplaceChild("wingTip", CubeListBuilder.create()
                .texOffs(112, 136).addBox(-56.0F, -2.0F, -2.0F, 56.0F, 4.0F, 4.0F)
                .texOffs(-56, 144).addBox(-56.0F, 0.0F, 2.0F, 56.0F, 0.0F, 56.0F),
                PartPose.offset(-56.0F, 0.0F, 0.0F));

        PartDefinition frontLeg = root.addOrReplaceChild("frontLeg", CubeListBuilder.create()
                .texOffs(112, 104).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 24.0F, 8.0F),
                PartPose.offset(-12.0F, 20.0F, 2.0F));
        PartDefinition frontLegTip = frontLeg.addOrReplaceChild("frontLegTip", CubeListBuilder.create()
                .texOffs(226, 138).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 24.0F, 6.0F),
                PartPose.offset(0.0F, 20.0F, -1.0F));
        frontLegTip.addOrReplaceChild("frontFoot", CubeListBuilder.create()
                .texOffs(144, 104).addBox(-4.0F, 0.0F, -12.0F, 8.0F, 4.0F, 16.0F),
                PartPose.offset(0.0F, 23.0F, 0.0F));

        PartDefinition rearLeg = root.addOrReplaceChild("rearLeg", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8.0F, -4.0F, -8.0F, 16.0F, 32.0F, 16.0F),
                PartPose.offset(-16.0F, 16.0F, 42.0F));
        PartDefinition rearLegTip = rearLeg.addOrReplaceChild("rearLegTip", CubeListBuilder.create()
                .texOffs(196, 0).addBox(-6.0F, -2.0F, 0.0F, 12.0F, 32.0F, 12.0F),
                PartPose.offset(0.0F, 32.0F, -4.0F));
        rearLegTip.addOrReplaceChild("rearFoot", CubeListBuilder.create()
                .texOffs(112, 0).addBox(-9.0F, 0.0F, -20.0F, 18.0F, 6.0F, 24.0F),
                PartPose.offset(0.0F, 31.0F, 4.0F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // 姿势完全在 renderDragon 里按原作 render() 逐帧计算
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        renderDragon(pose, buffer, packedLight, packedOverlay, 0.0F);
    }

    /** 原作 {@code ModelDragonMinion#render} / {@code ModelDragonBoss#render} 的等价实现。 */
    public void renderDragon(PoseStack pose, VertexConsumer buffer, int packedLight, int packedOverlay, float t) {
        float f13 = t * (float) Math.PI * 2.0F;

        // 下巴：原作 jaw.rotateAngleX = (sin(f*2π)+1)*0.2
        jaw.resetPose();
        jaw.setRotation((Mth.sin(f13) + 1.0F) * 0.2F, 0.0F, 0.0F);

        // 身体起伏
        float f7 = Mth.sin(f13 - 1.0F) + 1.0F;
        f7 = (f7 * f7 + f7 * 2.0F) * 0.05F;

        pose.pushPose();
        pose.translate(0.0F, f7 - 2.0F, -3.0F);
        pose.mulPose(com.mojang.math.Axis.XP.rotation(f7 * 2.0F * Mth.DEG_TO_RAD));

        // ---- 脖子：5 节，逐节前移并轻微上下摆 ----
        float py = 20.0F;
        float pz = -12.0F;
        float px = 0.0F;
        for (int i = 0; i < 5; i++) {
            float wobble = Mth.cos(i * 0.45F + f13) * 0.15F;
            neck.resetPose();
            neck.setRotation(wobble, 0.0F, 0.0F);
            neck.setPos(px, py, pz);
            neck.render(pose, buffer, packedLight, packedOverlay);
            py += Mth.sin(wobble) * 10.0F;
            pz -= Mth.cos(wobble) * 10.0F;
        }

        head.resetPose();
        head.setPos(px, py, pz);
        head.render(pose, buffer, packedLight, packedOverlay);

        // ---- 躯干 ----
        pose.pushPose();
        pose.translate(0.0F, 1.0F, 0.0F);
        pose.translate(0.0F, -1.0F, 0.0F);
        body.resetPose();
        body.setRotation(0.0F, 0.0F, 0.0F);
        body.render(pose, buffer, packedLight, packedOverlay);

        // ---- 双翼与四肢：画完一侧后镜像画另一侧（原作 GlStateManager.scale(-1,1,1)）----
        for (int side = 0; side < 2; side++) {
            wing.resetPose();
            wing.setRotation(0.125F - Mth.cos(f13) * 0.2F, 0.25F, (Mth.sin(f13) + 0.125F) * 0.8F);
            wingTip.resetPose();
            wingTip.setRotation(0.0F, 0.0F, -(Mth.sin(f13 + 2.0F) + 0.5F) * 0.75F);
            rearLeg.resetPose();
            rearLeg.setRotation(1.0F + f7 * 0.1F, 0.0F, 0.0F);
            rearLegTip.resetPose();
            rearLegTip.setRotation(0.5F + f7 * 0.1F, 0.0F, 0.0F);
            rearFoot.resetPose();
            rearFoot.setRotation(0.75F + f7 * 0.1F, 0.0F, 0.0F);
            frontLeg.resetPose();
            frontLeg.setRotation(1.3F + f7 * 0.1F, 0.0F, 0.0F);
            frontLegTip.resetPose();
            frontLegTip.setRotation(-0.5F - f7 * 0.1F, 0.0F, 0.0F);
            frontFoot.resetPose();
            frontFoot.setRotation(0.75F + f7 * 0.1F, 0.0F, 0.0F);

            wing.render(pose, buffer, packedLight, packedOverlay);
            frontLeg.render(pose, buffer, packedLight, packedOverlay);
            rearLeg.render(pose, buffer, packedLight, packedOverlay);
            pose.scale(-1.0F, 1.0F, 1.0F);
        }
        pose.popPose();

        // ---- 尾巴：12 节向后延伸 ----
        float ty = 10.0F;
        float tz = 60.0F;
        float tx = 0.0F;
        for (int k = 0; k < 12; k++) {
            float curl = Mth.sin(k * 0.45F + f13) * 0.05F * (k + 1);
            neck.resetPose();
            neck.setRotation(curl, (float) Math.PI, 0.0F);
            neck.setPos(tx, ty, tz);
            neck.render(pose, buffer, packedLight, packedOverlay);
            ty += Mth.sin(curl) * 10.0F;
            tz += Mth.cos(curl) * 10.0F;
        }

        pose.popPose();
    }
}
