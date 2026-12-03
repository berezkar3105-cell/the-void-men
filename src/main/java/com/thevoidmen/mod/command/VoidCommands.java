package com.thevoidmen.mod.command;

import com.mojang.brigadier.CommandDispatcher;
import com.thevoidmen.mod.TheVoidMenMod;
import com.thevoidmen.mod.world.decay.ChunkDecayManager;
import com.thevoidmen.mod.world.dimension.VoidTransitionHandler;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TheVoidMenMod.MOD_ID)
public class VoidCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("voidmen")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("decay")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ServerLevel level = player.serverLevel();
                            if (!level.dimension().equals(Level.OVERWORLD)) {
                                ctx.getSource().sendFailure(Component.literal("Chunk decay only runs in the Overworld."));
                                return 0;
                            }
                            Direction facing = player.getDirection();
                            ChunkPos target = new ChunkPos(
                                    player.chunkPosition().x + facing.getStepX() * 2,
                                    player.chunkPosition().z + facing.getStepZ() * 2
                            );
                            boolean started = ChunkDecayManager.startDecayAtChunk(level, target);
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    started ? "Void decay started at chunk " + target : "Chunk already decayed or invalid."
                            ), true);
                            return started ? 1 : 0;
                        }))
                .then(Commands.literal("decayhere")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ServerLevel level = player.serverLevel();
                            if (!level.dimension().equals(Level.OVERWORLD)) {
                                ctx.getSource().sendFailure(Component.literal("Chunk decay only runs in the Overworld."));
                                return 0;
                            }
                            ChunkPos target = player.chunkPosition();
                            boolean started = ChunkDecayManager.startDecayAtChunk(level, target);
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    started ? "Void decay started under you at chunk " + target : "Chunk already decayed."
                            ), true);
                            return started ? 1 : 0;
                        }))
                .then(Commands.literal("enter")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            VoidTransitionHandler.teleportToTheVoid(player);
                            return 1;
                        }))
                .then(Commands.literal("return")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            VoidTransitionHandler.returnToOverworld(player);
                            return 1;
                        }))
                .then(Commands.literal("spawn")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            boolean spawned = ChunkDecayManager.spawnVoidManNearPlayer(player.serverLevel(), player);
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    spawned ? "A Void Man now watches from the dark." : "Could not find spawn spot."
                            ), true);
                            return spawned ? 1 : 0;
                        }))
        );
    }
}
