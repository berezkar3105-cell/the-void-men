package com.thevoidmen.mod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.thevoidmen.mod.TheVoidMenMod;
import com.thevoidmen.mod.client.model.VoidManModel;
import com.thevoidmen.mod.entity.VoidManEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class VoidManRenderer extends MobRenderer<VoidManEntity, VoidManModel<VoidManEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(TheVoidMenMod.MOD_ID, "textures/entity/void_man.png");
    private static final ResourceLocation VORTEX_HEAD_TEXTURE =
            new ResourceLocation(TheVoidMenMod.MOD_ID, "textures/entity/void_vortex_head.png");

    public VoidManRenderer(EntityRendererProvider.Context context) {
        super(context, new VoidManModel<>(context.bakeLayer(VoidManModel.LAYER_LOCATION)), 0.55F);
    }

    @Override
    public ResourceLocation getTextureLocation(VoidManEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(VoidManEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        renderBlackHoleHead(entity, partialTicks, poseStack, buffer);
    }

    private void renderBlackHoleHead(VoidManEntity entity, float partialTicks,
                                     PoseStack poseStack, MultiBufferSource buffer) {
        poseStack.pushPose();
        // Position swirling black-hole vortex right above the neck stump
        poseStack.translate(0.0D, 2.75D, 0.0D);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));

        float spinSpeed = entity.isEnraged() ? 10.0F : 3.2F;
        float angle = (entity.tickCount + partialTicks) * spinSpeed;
        poseStack.mulPose(Axis.ZP.rotationDegrees(angle));

        float scale = entity.isEnraged() ? 0.88F : 0.72F;
        poseStack.scale(scale, scale, scale);

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(VORTEX_HEAD_TEXTURE));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f poseMatrix = pose.pose();
        Matrix3f normalMatrix = pose.normal();

        vertex(vertexConsumer, poseMatrix, normalMatrix, -1.0F, -1.0F, 0.0F, 0.0F, 1.0F);
        vertex(vertexConsumer, poseMatrix, normalMatrix, 1.0F, -1.0F, 0.0F, 1.0F, 1.0F);
        vertex(vertexConsumer, poseMatrix, normalMatrix, 1.0F, 1.0F, 0.0F, 1.0F, 0.0F);
        vertex(vertexConsumer, poseMatrix, normalMatrix, -1.0F, 1.0F, 0.0F, 0.0F, 0.0F);

        poseStack.popPose();
    }

    private static void vertex(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                               float x, float y, float z, float u, float v) {
        consumer.vertex(pose, x, y, z)
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(normal, 0.0F, 0.0F, 1.0F)
                .endVertex();
    }
}
