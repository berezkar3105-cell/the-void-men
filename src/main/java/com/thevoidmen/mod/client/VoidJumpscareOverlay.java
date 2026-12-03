package com.thevoidmen.mod.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.thevoidmen.mod.TheVoidMenMod;
import com.thevoidmen.mod.config.VoidConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class VoidJumpscareOverlay {
    private static final ResourceLocation JUMPSCARE_TEXTURE =
            new ResourceLocation(TheVoidMenMod.MOD_ID, "textures/gui/void_jumpscare.png");

    private static int remainingTicks = 0;
    private static int maxTicks = 1;
    private static float intensity = 1.0F;

    public static void trigger(int durationTicks, float power) {
        if (!VoidConfig.CLIENT.enableJumpscareOverlay.get()) {
            return;
        }
        remainingTicks = Math.max(remainingTicks, durationTicks);
        maxTicks = Math.max(1, durationTicks);
        intensity = Math.min(1.0F, Math.max(0.2F, power));
    }

    public static void tick() {
        if (remainingTicks > 0) {
            remainingTicks--;
        }
    }

    public static final IGuiOverlay HUD_JUMPSCARE = (gui, guiGraphics, partialTick, screenWidth, screenHeight) -> {
        if (remainingTicks <= 0) {
            return;
        }
        float progress = (remainingTicks - partialTick) / (float) maxTicks;
        float alpha = Math.max(0.0F, Math.min(0.92F, progress * intensity));

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
        guiGraphics.blit(JUMPSCARE_TEXTURE, 0, 0, 0.0F, 0.0F, screenWidth, screenHeight, screenWidth, screenHeight);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    };
}
