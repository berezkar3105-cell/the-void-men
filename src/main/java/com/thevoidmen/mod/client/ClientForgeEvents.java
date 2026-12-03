package com.thevoidmen.mod.client;

import com.mojang.blaze3d.shaders.FogShape;
import com.thevoidmen.mod.TheVoidMenMod;
import com.thevoidmen.mod.config.VoidConfig;
import com.thevoidmen.mod.world.dimension.ModDimensions;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

@Mod.EventBusSubscriber(modid = TheVoidMenMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientForgeEvents {
    private static final Random RANDOM = new Random();
    private static int tremorTicks = 0;
    private static float tremorStrength = 0.0F;

    public static void triggerTremor(int durationTicks, float strength) {
        if (!VoidConfig.CLIENT.enableCameraTremors.get()) {
            return;
        }
        tremorTicks = Math.max(tremorTicks, durationTicks);
        tremorStrength = Math.max(tremorStrength, strength);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        VoidJumpscareOverlay.tick();
        if (tremorTicks > 0) {
            tremorTicks--;
            if (tremorTicks == 0) {
                tremorStrength = 0.0F;
            }
        }
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (tremorTicks <= 0 || !VoidConfig.CLIENT.enableCameraTremors.get()) {
            return;
        }
        float scale = tremorStrength * (tremorTicks / 25.0F);
        event.setYaw(event.getYaw() + (RANDOM.nextFloat() - 0.5F) * 2.2F * scale);
        event.setPitch(event.getPitch() + (RANDOM.nextFloat() - 0.5F) * 2.2F * scale);
        event.setRoll(event.getRoll() + (RANDOM.nextFloat() - 0.5F) * 1.5F * scale);
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.dimension().equals(ModDimensions.THE_VOID_KEY)) {
            event.setNearPlaneDistance(14.0F);
            event.setFarPlaneDistance(88.0F);
            event.setFogShape(FogShape.SPHERE);
            event.setCanceled(true);
        }
    }
}
