package com.thevoidmen.mod.network;

import com.thevoidmen.mod.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class VoidJumpscarePacket {
    private final int durationTicks;
    private final float intensity;

    public VoidJumpscarePacket(int durationTicks, float intensity) {
        this.durationTicks = durationTicks;
        this.intensity = intensity;
    }

    public static void encode(VoidJumpscarePacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.durationTicks);
        buf.writeFloat(msg.intensity);
    }

    public static VoidJumpscarePacket decode(FriendlyByteBuf buf) {
        return new VoidJumpscarePacket(buf.readInt(), buf.readFloat());
    }

    public static void handle(VoidJumpscarePacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleJumpscare(msg.durationTicks, msg.intensity)));
        ctx.setPacketHandled(true);
    }
}
