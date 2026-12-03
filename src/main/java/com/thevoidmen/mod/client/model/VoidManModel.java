package com.thevoidmen.mod.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.thevoidmen.mod.TheVoidMenMod;
import com.thevoidmen.mod.entity.VoidManEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class VoidManModel<T extends VoidManEntity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(TheVoidMenMod.MOD_ID, "void_man"), "main");

    private final ModelPart root;
    private final ModelPart torso;
    private final ModelPart headCore;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public VoidManModel(ModelPart root) {
        this.root = root;
        this.torso = root.getChild("torso");
        this.headCore = this.torso.getChild("head_core");
        this.rightArm = this.torso.getChild("right_arm");
        this.leftArm = this.torso.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        // Pelvis + gaunt ribbed torso + neck stump
        PartDefinition torso = partdefinition.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5F, -14.0F, -2.5F, 9.0F, 9.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 14).addBox(-3.0F, -5.0F, -2.0F, 6.0F, 7.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(28, 0).addBox(-2.0F, -17.0F, -1.5F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 2.0F, 0.0F));

        // Dark central singularity core inside the vortex head
        torso.addOrReplaceChild("head_core",
                CubeListBuilder.create()
                        .texOffs(42, 0).addBox(-2.5F, -23.5F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.ZERO);

        // Very long gaunt arms with oversized clawed hands
        torso.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(20, 14).addBox(-3.0F, -1.0F, -1.5F, 3.0F, 21.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(32, 14).addBox(-3.5F, 19.5F, -2.5F, 4.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-5.0F, -12.5F, 0.0F));

        torso.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(20, 14).mirror().addBox(0.0F, -1.0F, -1.5F, 3.0F, 21.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(32, 14).mirror().addBox(-0.5F, 19.5F, -2.5F, 4.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offset(5.0F, -12.5F, 0.0F));

        // Slender tall legs (from y=4 down to y=24)
        partdefinition.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 26).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 20.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-2.2F, 4.0F, 0.0F));

        partdefinition.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(0, 26).mirror().addBox(-1.5F, 0.0F, -1.5F, 3.0F, 20.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(2.2F, 4.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        boolean enraged = entity.isEnraged();
        float swingSpeed = enraged ? 0.9F : 0.55F;

        this.rightLeg.xRot = Mth.cos(limbSwing * swingSpeed) * 0.9F * limbSwingAmount;
        this.leftLeg.xRot = Mth.cos(limbSwing * swingSpeed + (float) Math.PI) * 0.9F * limbSwingAmount;

        float idleSway = Mth.sin(ageInTicks * 0.06F) * 0.05F;
        if (enraged) {
            this.torso.xRot = 0.22F;
            this.rightArm.xRot = -1.15F + Mth.cos(limbSwing * 0.9F) * 0.65F * limbSwingAmount;
            this.leftArm.xRot = -1.15F + Mth.cos(limbSwing * 0.9F + (float) Math.PI) * 0.65F * limbSwingAmount;
            this.rightArm.zRot = 0.18F;
            this.leftArm.zRot = -0.18F;
        } else {
            this.torso.xRot = 0.08F + idleSway * 0.5F;
            this.rightArm.xRot = Mth.cos(limbSwing * 0.5F + (float) Math.PI) * 0.45F * limbSwingAmount + idleSway;
            this.leftArm.xRot = Mth.cos(limbSwing * 0.5F) * 0.45F * limbSwingAmount - idleSway;
            this.rightArm.zRot = 0.07F + Math.abs(idleSway);
            this.leftArm.zRot = -0.07F - Math.abs(idleSway);
        }

        this.headCore.yRot = ageInTicks * 0.12F;
        this.headCore.zRot = Mth.sin(ageInTicks * 0.08F) * 0.15F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
