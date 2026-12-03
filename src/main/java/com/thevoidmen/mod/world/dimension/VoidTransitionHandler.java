package com.thevoidmen.mod.world.dimension;

import com.thevoidmen.mod.TheVoidMenMod;
import com.thevoidmen.mod.network.VoidJumpscarePacket;
import com.thevoidmen.mod.network.VoidNetwork;
import com.thevoidmen.mod.network.VoidTremorPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TheVoidMenMod.MOD_ID)
public class VoidTransitionHandler {
    private static final String TAG_RETURN_POS = "thevoidmen_return_pos";
    private static final String TAG_COOLDOWN = "thevoidmen_portal_cd";

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide()) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player)) {
            return;
        }

        CompoundTag data = player.getPersistentData();
        int cooldown = data.getInt(TAG_COOLDOWN);
        if (cooldown > 0) {
            data.putInt(TAG_COOLDOWN, cooldown - 1);
            return;
        }

        ServerLevel currentLevel = player.serverLevel();

        if (currentLevel.dimension().equals(Level.OVERWORLD)) {
            if (player.onGround() && player.getY() > currentLevel.getMinBuildHeight() + 4) {
                BlockPos below = player.blockPosition().below();
                if (!currentLevel.isEmptyBlock(below)) {
                    saveReturnPos(player, player.blockPosition());
                }
            }

            if (player.getY() < currentLevel.getMinBuildHeight() - 3) {
                teleportToTheVoid(player);
            }
        } else if (currentLevel.dimension().equals(ModDimensions.THE_VOID_KEY)) {
            if (player.getY() < currentLevel.getMinBuildHeight() - 4) {
                loopVoidSkyFall(player);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)) {
            return;
        }
        if (player.level().dimension().equals(Level.OVERWORLD)
                || player.level().dimension().equals(ModDimensions.THE_VOID_KEY)) {
            event.setCanceled(true);
        }
    }

    public static void teleportToTheVoid(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ServerLevel voidLevel = server.getLevel(ModDimensions.THE_VOID_KEY);
        if (voidLevel == null) {
            return;
        }

        if (!player.getPersistentData().contains(TAG_RETURN_POS)) {
            saveReturnPos(player, player.serverLevel().getSharedSpawnPos());
        }

        int tx = player.getBlockX();
        int tz = player.getBlockZ();
        int landingY = VoidIslandHelper.findOrCreateLandingY(voidLevel, tx, tz);

        player.getPersistentData().putInt(TAG_COOLDOWN, 40);
        player.fallDistance = 0.0F;
        player.teleportTo(voidLevel, tx + 0.5, landingY, tz + 0.5, player.getYRot(), player.getXRot());

        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false));

        voidLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PORTAL_TRAVEL, SoundSource.AMBIENT, 0.85F, 0.55F);
        voidLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 0.7F, 0.5F);

        VoidNetwork.sendToPlayer(new VoidJumpscarePacket(22, 0.8F), player);
        VoidNetwork.sendToPlayer(new VoidTremorPacket(30, 1.3F), player);

        player.displayClientMessage(
                Component.translatable("message.thevoidmen.entered_void").withStyle(ChatFormatting.DARK_PURPLE),
                true
        );
    }

    private static void loopVoidSkyFall(ServerPlayer player) {
        ServerLevel voidLevel = player.serverLevel();
        player.getPersistentData().putInt(TAG_COOLDOWN, 30);
        player.fallDistance = 0.0F;

        int tx = player.getBlockX();
        int tz = player.getBlockZ();
        int safeY = VoidIslandHelper.findSolidSurfaceY(voidLevel, tx, tz);
        double dropY = safeY != Integer.MIN_VALUE ? 195.0 : 145.0;
        if (safeY == Integer.MIN_VALUE) {
            VoidIslandHelper.generateFloatingIsland(voidLevel, tx, 92, tz);
        }

        player.teleportTo(voidLevel, tx + 0.5, dropY, tz + 0.5, player.getYRot(), player.getXRot());
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 140, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0, false, false));

        voidLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 1.0F, 0.55F);
        VoidNetwork.sendToPlayer(new VoidTremorPacket(25, 1.5F), player);
    }

    public static void returnToOverworld(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        if (overworld == null) {
            return;
        }

        BlockPos targetPos = readReturnPos(player, overworld);
        if (overworld.isEmptyBlock(targetPos.below()) && targetPos.getY() <= overworld.getMinBuildHeight() + 2) {
            targetPos = overworld.getSharedSpawnPos();
        }

        int surfaceY = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, targetPos.getX(), targetPos.getZ());
        if (surfaceY <= overworld.getMinBuildHeight() + 1) {
            targetPos = overworld.getSharedSpawnPos();
            surfaceY = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, targetPos.getX(), targetPos.getZ());
        }

        int finalY = Math.max(targetPos.getY(), surfaceY);
        player.getPersistentData().putInt(TAG_COOLDOWN, 40);
        player.fallDistance = 0.0F;
        player.teleportTo(overworld, targetPos.getX() + 0.5, finalY + 0.2, targetPos.getZ() + 0.5,
                player.getYRot(), player.getXRot());

        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false));
        overworld.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 0.75F);
        VoidNetwork.sendToPlayer(new VoidTremorPacket(20, 0.9F), player);

        player.displayClientMessage(
                Component.translatable("message.thevoidmen.returned_overworld").withStyle(ChatFormatting.AQUA),
                true
        );
    }

    private static void saveReturnPos(ServerPlayer player, BlockPos pos) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("x", pos.getX());
        tag.putInt("y", pos.getY());
        tag.putInt("z", pos.getZ());
        player.getPersistentData().put(TAG_RETURN_POS, tag);
    }

    private static BlockPos readReturnPos(ServerPlayer player, ServerLevel overworld) {
        CompoundTag data = player.getPersistentData();
        if (data.contains(TAG_RETURN_POS)) {
            CompoundTag tag = data.getCompound(TAG_RETURN_POS);
            return new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
        }
        BlockPos respawn = player.getRespawnPosition();
        return respawn != null ? respawn : overworld.getSharedSpawnPos();
    }
}
