package com.thevoidmen.mod.client;

public class ClientPacketHandler {
    public static void handleJumpscare(int durationTicks, float intensity) {
        VoidJumpscareOverlay.trigger(durationTicks, intensity);
    }

    public static void handleTremor(int durationTicks, float strength) {
        ClientForgeEvents.triggerTremor(durationTicks, strength);
    }
}
