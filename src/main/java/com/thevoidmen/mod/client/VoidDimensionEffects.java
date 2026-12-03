package com.thevoidmen.mod.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.thevoidmen.mod.TheVoidMenMod;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import javax.annotation.Nullable;

public class VoidDimensionEffects extends DimensionSpecialEffects {
    private static final ResourceLocation VOID_VORTEX_SKY =
            new ResourceLocation(TheVoidMenMod.MOD_ID, "textures/environment/void_vortex.png");

    public VoidDimensionEffects() {
        super(Float.NaN, false, SkyType.NONE, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
        // Dark teal-indigo void atmosphere matching concept art
        return new Vec3(0.035D, 0.068D, 0.105D);
    }

    @Override
    public boolean isFoggyAt(int x, int y) {
        return false;
    }

    @Nullable
    @Override
    public float[] getSunriseColor(float timeOfDay, float partialTicks) {
        return null;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick, PoseStack poseStack,
                             Camera camera, Matrix4f projectionMatrix, boolean isFoggy, Runnable setupFog) {
        setupFog.run();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();

        // 1. Deep void sky dome backdrop
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        poseStack.pushPose();
        Matrix4f domeMat = poseStack.last().pose();
        float d = 120.0F;
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        // Bottom dark abyss
        addColoredQuad(buffer, domeMat, -d, -d, -d, d, -d, -d, d, -d, d, -d, -d, d, 4, 6, 12, 255);
        // Top cosmic dark teal
        addColoredQuad(buffer, domeMat, -d, d, d, d, d, d, d, d, -d, -d, d, -d, 7, 14, 24, 255);
        // Four horizon walls
        addColoredQuad(buffer, domeMat, -d, -d, -d, -d, d, -d, d, d, -d, d, -d, -d, 10, 22, 34, 255);
        addColoredQuad(buffer, domeMat, d, -d, d, d, d, d, -d, d, d, -d, -d, d, 10, 22, 34, 255);
        addColoredQuad(buffer, domeMat, -d, -d, d, -d, d, d, -d, d, -d, -d, -d, -d, 10, 22, 34, 255);
        addColoredQuad(buffer, domeMat, d, -d, -d, d, d, -d, d, d, d, d, -d, d, 10, 22, 34, 255);
        tesselator.end();
        poseStack.popPose();

        // 2. Massive swirling Black Hole Vortex in the sky
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, VOID_VORTEX_SKY);

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(22.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(-62.0F));
        float spin = (ticks + partialTick) * 0.45F;
        poseStack.mulPose(Axis.YP.rotationDegrees(spin));

        Matrix4f vortexMat = poseStack.last().pose();
        float size = 46.0F;
        float height = 75.0F;
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        buffer.vertex(vortexMat, -size, height, -size).uv(0.0F, 0.0F).color(255, 255, 255, 255).endVertex();
        buffer.vertex(vortexMat, size, height, -size).uv(1.0F, 0.0F).color(255, 255, 255, 255).endVertex();
        buffer.vertex(vortexMat, size, height, size).uv(1.0F, 1.0F).color(255, 255, 255, 255).endVertex();
        buffer.vertex(vortexMat, -size, height, size).uv(0.0F, 1.0F).color(255, 255, 255, 255).endVertex();
        tesselator.end();
        poseStack.popPose();

        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        return true;
    }

    private static void addColoredQuad(BufferBuilder buffer, Matrix4f mat,
                                       float x1, float y1, float z1,
                                       float x2, float y2, float z2,
                                       float x3, float y3, float z3,
                                       float x4, float y4, float z4,
                                       int r, int g, int b, int a) {
        buffer.vertex(mat, x1, y1, z1).color(r, g, b, a).endVertex();
        buffer.vertex(mat, x2, y2, z2).color(r, g, b, a).endVertex();
        buffer.vertex(mat, x3, y3, z3).color(r, g, b, a).endVertex();
        buffer.vertex(mat, x4, y4, z4).color(r, g, b, a).endVertex();
    }
}
