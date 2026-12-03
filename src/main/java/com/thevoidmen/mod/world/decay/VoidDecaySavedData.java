package com.thevoidmen.mod.world.decay;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class VoidDecaySavedData extends SavedData {
    private static final String DATA_NAME = "thevoidmen_chunk_decay";

    public static class ActiveDecay {
        public final int chunkX;
        public final int chunkZ;
        public int currentY;
        public int tickCounter;

        public ActiveDecay(int chunkX, int chunkZ, int currentY, int tickCounter) {
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
            this.currentY = currentY;
            this.tickCounter = tickCounter;
        }

        public long asLong() {
            return ChunkPos.asLong(chunkX, chunkZ);
        }
    }

    private final Set<Long> decayedChunks = new HashSet<>();
    private final List<ActiveDecay> activeDecays = new ArrayList<>();
    private long ticksUntilNextPick = 200L;
    private long ticksUntilNextStalker = 600L;

    public VoidDecaySavedData() {
    }

    public static VoidDecaySavedData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(
                VoidDecaySavedData::load,
                VoidDecaySavedData::new,
                DATA_NAME
        );
    }

    public static VoidDecaySavedData load(CompoundTag tag) {
        VoidDecaySavedData data = new VoidDecaySavedData();
        for (long packed : tag.getLongArray("DecayedChunks")) {
            data.decayedChunks.add(packed);
        }

        ListTag activeList = tag.getList("ActiveDecays", Tag.TAG_COMPOUND);
        for (int i = 0; i < activeList.size(); i++) {
            CompoundTag entry = activeList.getCompound(i);
            data.activeDecays.add(new ActiveDecay(
                    entry.getInt("x"),
                    entry.getInt("z"),
                    entry.getInt("y"),
                    entry.getInt("t")
            ));
        }

        if (tag.contains("NextPick")) {
            data.ticksUntilNextPick = tag.getLong("NextPick");
        }
        if (tag.contains("NextStalker")) {
            data.ticksUntilNextStalker = tag.getLong("NextStalker");
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put("DecayedChunks", new LongArrayTag(decayedChunks.stream().toList()));

        ListTag activeList = new ListTag();
        for (ActiveDecay active : activeDecays) {
            CompoundTag entry = new CompoundTag();
            entry.putInt("x", active.chunkX);
            entry.putInt("z", active.chunkZ);
            entry.putInt("y", active.currentY);
            entry.putInt("t", active.tickCounter);
            activeList.add(entry);
        }
        tag.put("ActiveDecays", activeList);
        tag.putLong("NextPick", ticksUntilNextPick);
        tag.putLong("NextStalker", ticksUntilNextStalker);
        return tag;
    }

    public boolean isDecayedOrActive(ChunkPos pos) {
        long key = pos.toLong();
        if (decayedChunks.contains(key)) {
            return true;
        }
        for (ActiveDecay active : activeDecays) {
            if (active.chunkX == pos.x && active.chunkZ == pos.z) {
                return true;
            }
        }
        return false;
    }

    public Set<Long> getDecayedChunks() {
        return decayedChunks;
    }

    public List<ActiveDecay> getActiveDecays() {
        return activeDecays;
    }

    public void addActiveDecay(ActiveDecay decay) {
        activeDecays.add(decay);
        setDirty();
    }

    public void markFinished(ActiveDecay decay) {
        decayedChunks.add(decay.asLong());
        setDirty();
    }

    public long getTicksUntilNextPick() {
        return ticksUntilNextPick;
    }

    public void setTicksUntilNextPick(long ticks) {
        this.ticksUntilNextPick = ticks;
        setDirty();
    }

    public long getTicksUntilNextStalker() {
        return ticksUntilNextStalker;
    }

    public void setTicksUntilNextStalker(long ticks) {
        this.ticksUntilNextStalker = ticks;
        setDirty();
    }
}
