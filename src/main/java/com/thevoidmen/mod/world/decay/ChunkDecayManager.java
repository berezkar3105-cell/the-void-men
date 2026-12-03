package com.thevoidmen.mod.world.decay;

import com.thevoidmen.mod.TheVoidMenMod;
import com.thevoidmen.mod.config.VoidConfig;
import com.thevoidmen.mod.entity.VoidManEntity;
import com.thevoidmen.mod.network.VoidNetwork;
import com.thevoidmen.mod.network.VoidTremorPacket;
import com.thevoidmen.mod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Iterator;
import java.util.List;

@Mod.EventBusSubscriber(modid = TheVoidMenMod.MOD_ID)
public class ChunkDecayManager {

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.level.isClientSide()) {
            return;
        }
        if (!(event.level instanceof ServerLevel level) || !level.dimension().equals(Level.OVERWORLD)) {
            return;
        }

        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) {
            return;
        }

        VoidDecaySavedData data = VoidDecaySavedData.get(level);

        if (VoidConfig.COMMON.enableChunkDecay.get()) {
            long graceTicks = VoidConfig.COMMON.gracePeriodSeconds.get() * 20L;
            if (level.getGameTime() >= graceTicks) {
                long nextPick = data.getTicksUntilNextPick() - 1;
                if (nextPick <= 0) {
                    if (data.getActiveDecays().size() < VoidConfig.COMMON.maxConcurrentDecayingChunks.get()) {
                        tryStartDecayNearRandomPlayer(level, data, players);
                    }
                    long interval = Math.max(100L, VoidConfig.COMMON.decayIntervalSeconds.get() * 20L);
                    data.setTicksUntilNextPick(interval);
                } else {
                    data.setTicksUntilNextPick(nextPick);
                }
            }
        }

        processActiveDecays(level, data);
        processOverworldStalker(level, data, players);
    }

    public static boolean startDecayAtChunk(ServerLevel level, ChunkPos targetPos) {
        VoidDecaySavedData data = VoidDecaySavedData.get(level);
        if (data.isDecayedOrActive(targetPos)) {
            return false;
        }
        if (!level.hasChunk(targetPos.x, targetPos.z)) {
            return false;
        }

        int startY = findChunkMaxSolidY(level, targetPos);
        data.addActiveDecay(new VoidDecaySavedData.ActiveDecay(targetPos.x, targetPos.z, startY, 0));

        BlockPos center = targetPos.getMiddleBlockPosition(Math.max(level.getMinBuildHeight() + 10, startY));
        level.playSound(null, center, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.AMBIENT, 1.4F, 0.45F);
        level.playSound(null, center, SoundEvents.WARDEN_NEARBY_CLOSEST, SoundSource.AMBIENT, 1.2F, 0.6F);

        for (ServerPlayer player : level.players()) {
            if (player.blockPosition().distSqr(center) < 160 * 160) {
                VoidNetwork.sendToPlayer(new VoidTremorPacket(25, 0.9F), player);
            }
        }
        return true;
    }

    private static void tryStartDecayNearRandomPlayer(ServerLevel level, VoidDecaySavedData data, List<ServerPlayer> players) {
        RandomSource random = level.random;
        ServerPlayer chosen = players.get(random.nextInt(players.size()));
        ChunkPos playerChunk = chosen.chunkPosition();
        ChunkPos spawnChunk = new ChunkPos(level.getSharedSpawnPos());

        int minDist = VoidConfig.COMMON.minChunkDistanceFromPlayer.get();
        int maxDist = Math.max(minDist, VoidConfig.COMMON.maxChunkDistanceFromPlayer.get());
        int safeSpawn = VoidConfig.COMMON.spawnSafeRadiusChunks.get();

        for (int attempt = 0; attempt < 16; attempt++) {
            int dx = random.nextIntBetweenInclusive(-maxDist, maxDist);
            int dz = random.nextIntBetweenInclusive(-maxDist, maxDist);
            if (Math.abs(dx) < minDist && Math.abs(dz) < minDist) {
                continue;
            }

            ChunkPos candidate = new ChunkPos(playerChunk.x + dx, playerChunk.z + dz);
            if (Math.abs(candidate.x - spawnChunk.x) <= safeSpawn
                    && Math.abs(candidate.z - spawnChunk.z) <= safeSpawn) {
                continue;
            }
            if (startDecayAtChunk(level, candidate)) {
                return;
            }
        }
    }

    private static int findChunkMaxSolidY(ServerLevel level, ChunkPos chunkPos) {
        int maxY = level.getMinBuildHeight() + 64;
        for (int lx = 0; lx < 16; lx += 3) {
            for (int lz = 0; lz < 16; lz += 3) {
                int h = level.getHeight(Heightmap.Types.WORLD_SURFACE,
                        chunkPos.getMinBlockX() + lx, chunkPos.getMinBlockZ() + lz);
                if (h > maxY) {
                    maxY = h;
                }
            }
        }
        return Math.min(level.getMaxBuildHeight() - 1, maxY + 2);
    }

    private static void processActiveDecays(ServerLevel level, VoidDecaySavedData data) {
        List<VoidDecaySavedData.ActiveDecay> activeList = data.getActiveDecays();
        if (activeList.isEmpty()) {
            return;
        }

        int stepDelay = VoidConfig.COMMON.stepTickDelay.get();
        int layersPerStep = VoidConfig.COMMON.layersPerStep.get();
        int minY = level.getMinBuildHeight();

        Iterator<VoidDecaySavedData.ActiveDecay> it = activeList.iterator();
        while (it.hasNext()) {
            VoidDecaySavedData.ActiveDecay decay = it.next();
            decay.tickCounter++;
            if (decay.tickCounter < stepDelay) {
                continue;
            }
            decay.tickCounter = 0;

            if (!level.hasChunk(decay.chunkX, decay.chunkZ)) {
                continue;
            }

            LevelChunk chunk = level.getChunk(decay.chunkX, decay.chunkZ);
            int topY = decay.currentY;
            int bottomY = Math.max(minY, topY - layersPerStep + 1);
            carveChunkLayers(level, chunk, topY, bottomY);

            if (level.random.nextFloat() < 0.45F) {
                BlockPos fxPos = new BlockPos(
                        chunk.getPos().getMinBlockX() + level.random.nextInt(16),
                        Math.max(minY + 2, bottomY),
                        chunk.getPos().getMinBlockZ() + level.random.nextInt(16)
                );
                level.sendParticles(ParticleTypes.SQUID_INK,
                        fxPos.getX() + 0.5, fxPos.getY() + 0.5, fxPos.getZ() + 0.5,
                        10, 4.0, 1.5, 4.0, 0.02);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                        fxPos.getX() + 0.5, fxPos.getY() + 0.5, fxPos.getZ() + 0.5,
                        8, 3.5, 1.0, 3.5, 0.04);
                level.playSound(null, fxPos, SoundEvents.DEEPSLATE_BREAK, SoundSource.BLOCKS, 1.0F, 0.5F);
            }

            decay.currentY = bottomY - 1;
            data.setDirty();

            if (decay.currentY < minY) {
                // Guarantee bedrock and bottom fluids are completely gone
                carveChunkLayers(level, chunk, minY + 2, minY);
                data.markFinished(decay);
                it.remove();

                BlockPos rimCenter = chunk.getPos().getMiddleBlockPosition(64);
                level.playSound(null, rimCenter, SoundEvents.WITHER_BREAK_BLOCK, SoundSource.AMBIENT, 1.4F, 0.4F);
                maybeSpawnVoidManNearPit(level, chunk.getPos());
            }
        }
    }

    private static void carveChunkLayers(ServerLevel level, LevelChunk chunk, int topY, int bottomY) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int y = topY; y >= bottomY; y--) {
            for (int lx = 0; lx < 16; lx++) {
                for (int lz = 0; lz < 16; lz++) {
                    pos.set(minX + lx, y, minZ + lz);
                    BlockState existing = level.getBlockState(pos);
                    if (existing.isAir()) {
                        continue;
                    }
                    if (existing.hasBlockEntity()) {
                        level.removeBlockEntity(pos);
                    }
                    boolean isRim = (lx == 0 || lx == 15 || lz == 0 || lz == 15);
                    int flags = isRim ? Block.UPDATE_ALL : (Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    level.setBlock(pos, air, flags);
                }
            }
        }
        chunk.setUnsaved(true);
    }

    private static void maybeSpawnVoidManNearPit(ServerLevel level, ChunkPos pitChunk) {
        if (!VoidConfig.COMMON.enableOverworldVoidManSpawns.get()) {
            return;
        }
        if (level.random.nextFloat() > 0.55F) {
            return;
        }
        spawnVoidManNearChunk(level, pitChunk);
    }

    private static void processOverworldStalker(ServerLevel level, VoidDecaySavedData data, List<ServerPlayer> players) {
        if (!VoidConfig.COMMON.enableOverworldVoidManSpawns.get()) {
            return;
        }
        long next = data.getTicksUntilNextStalker() - 1;
        if (next > 0) {
            data.setTicksUntilNextStalker(next);
            return;
        }

        long cooldown = Math.max(300L, VoidConfig.COMMON.overworldStalkerCooldownSeconds.get() * 20L);
        data.setTicksUntilNextStalker(cooldown);

        if (data.getDecayedChunks().isEmpty() && level.isDay()) {
            return;
        }

        ServerPlayer target = players.get(level.random.nextInt(players.size()));
        if (level.getEntitiesOfClass(VoidManEntity.class, target.getBoundingBox().inflate(64)).isEmpty()) {
            spawnVoidManNearPlayer(level, target);
        }
    }

    public static boolean spawnVoidManNearChunk(ServerLevel level, ChunkPos pitChunk) {
        RandomSource random = level.random;
        int offsetX = random.nextBoolean() ? -4 : 19;
        int offsetZ = random.nextIntBetweenInclusive(-2, 17);
        int wx = pitChunk.getMinBlockX() + offsetX;
        int wz = pitChunk.getMinBlockZ() + offsetZ;
        int wy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, wx, wz);
        if (wy <= level.getMinBuildHeight() + 2) {
            return false;
        }

        VoidManEntity voidMan = ModEntities.VOID_MAN.get().create(level);
        if (voidMan == null) {
            return false;
        }
        voidMan.moveTo(wx + 0.5, wy, wz + 0.5, random.nextFloat() * 360.0F, 0.0F);
        level.addFreshEntity(voidMan);
        return true;
    }

    public static boolean spawnVoidManNearPlayer(ServerLevel level, ServerPlayer player) {
        RandomSource random = level.random;
        for (int i = 0; i < 12; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double dist = 20.0 + random.nextDouble() * 14.0;
            int wx = (int) Math.round(player.getX() + Math.cos(angle) * dist);
            int wz = (int) Math.round(player.getZ() + Math.sin(angle) * dist);
            int wy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, wx, wz);
            if (wy <= level.getMinBuildHeight() + 2) {
                continue;
            }
            BlockPos pos = new BlockPos(wx, wy, wz);
            if (level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above()) && level.isEmptyBlock(pos.above(2))) {
                VoidManEntity voidMan = ModEntities.VOID_MAN.get().create(level);
                if (voidMan != null) {
                    voidMan.moveTo(wx + 0.5, wy, wz + 0.5, 0.0F, 0.0F);
                    level.addFreshEntity(voidMan);
                    return true;
                }
            }
        }
        return false;
    }
}
