package com.thevoidmen.mod.network;

import com.thevoidmen.mod.TheVoidMenMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class VoidNetwork {
    private static final String PROTOCOL_VERSION = "1";
    private static int packetId = 0;

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(TheVoidMenMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static void register() {
        CHANNEL.messageBuilder(VoidJumpscarePacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(VoidJumpscarePacket::encode)
                .decoder(VoidJumpscarePacket::decode)
                .consumerMainThread(VoidJumpscarePacket::handle)
                .add();

        CHANNEL.messageBuilder(VoidTremorPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(VoidTremorPacket::encode)
                .decoder(VoidTremorPacket::decode)
                .consumerMainThread(VoidTremorPacket::handle)
                .add();
    }

    public static void sendToPlayer(Object message, ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
