package com.thevoidmen.mod.network;

import com.thevoidmen.mod.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class VoidTremorPacket {
    private final int durationTicks;
    private final float strength;

    public VoidTremorPacket(int durationTicks, float strength) {
        this.durationTicks = durationTicks;
        this.strength = strength;
    }

    public static void encode(VoidTremorPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.durationTicks);
        buf.writeFloat(msg.strength);
    }

    public static VoidTremorPacket decode(FriendlyByteBuf buf) {
        return new VoidTremorPacket(buf.readInt(), buf.readFloat());
    }

    public static void handle(VoidTremorPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleTremor(msg.durationTicks, msg.strength)));
        ctx.setPacketHandled(true);
    }
}
