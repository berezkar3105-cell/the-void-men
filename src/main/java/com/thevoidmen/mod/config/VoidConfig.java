package com.thevoidmen.mod.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class VoidConfig {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final Common COMMON;

    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        ForgeConfigSpec.Builder commonBuilder = new ForgeConfigSpec.Builder();
        COMMON = new Common(commonBuilder);
        COMMON_SPEC = commonBuilder.build();

        ForgeConfigSpec.Builder clientBuilder = new ForgeConfigSpec.Builder();
        CLIENT = new Client(clientBuilder);
        CLIENT_SPEC = clientBuilder.build();
    }

    public static class Common {
        public final ForgeConfigSpec.BooleanValue enableChunkDecay;
        public final ForgeConfigSpec.IntValue gracePeriodSeconds;
        public final ForgeConfigSpec.IntValue decayIntervalSeconds;
        public final ForgeConfigSpec.IntValue layersPerStep;
        public final ForgeConfigSpec.IntValue stepTickDelay;
        public final ForgeConfigSpec.IntValue minChunkDistanceFromPlayer;
        public final ForgeConfigSpec.IntValue maxChunkDistanceFromPlayer;
        public final ForgeConfigSpec.IntValue spawnSafeRadiusChunks;
        public final ForgeConfigSpec.IntValue maxConcurrentDecayingChunks;
        public final ForgeConfigSpec.BooleanValue enableOverworldVoidManSpawns;
        public final ForgeConfigSpec.IntValue overworldStalkerCooldownSeconds;
        public final ForgeConfigSpec.BooleanValue voidManExtinguishesLights;

        public Common(ForgeConfigSpec.Builder builder) {
            builder.push("chunk_decay");
            enableChunkDecay = builder
                    .comment("If true, chunks in the Overworld gradually collapse down past bedrock into the Void.")
                    .define("enableChunkDecay", true);
            gracePeriodSeconds = builder
                    .comment("Seconds before chunk decay naturally starts in a new world.")
                    .defineInRange("gracePeriodSeconds", 90, 0, 36000);
            decayIntervalSeconds = builder
                    .comment("Average seconds between choosing a new chunk to start decaying.")
                    .defineInRange("decayIntervalSeconds", 45, 5, 3600);
            layersPerStep = builder
                    .comment("How many Y-layers of a chunk are erased per decay step.")
                    .defineInRange("layersPerStep", 3, 1, 32);
            stepTickDelay = builder
                    .comment("Ticks between each vertical decay step inside an actively collapsing chunk.")
                    .defineInRange("stepTickDelay", 4, 1, 100);
            minChunkDistanceFromPlayer = builder
                    .comment("Minimum chunk distance from a player when picking a new chunk to decay.")
                    .defineInRange("minChunkDistanceFromPlayer", 2, 1, 12);
            maxChunkDistanceFromPlayer = builder
                    .comment("Maximum chunk distance from a player when picking a new chunk to decay.")
                    .defineInRange("maxChunkDistanceFromPlayer", 7, 2, 16);
            spawnSafeRadiusChunks = builder
                    .comment("Radius (in chunks) around world spawn protected from automatic chunk decay.")
                    .defineInRange("spawnSafeRadiusChunks", 2, 0, 16);
            maxConcurrentDecayingChunks = builder
                    .comment("Maximum number of chunks actively collapsing at the same time.")
                    .defineInRange("maxConcurrentDecayingChunks", 3, 1, 12);
            builder.pop();

            builder.push("void_man");
            enableOverworldVoidManSpawns = builder
                    .comment("If true, Void Men can stalk players in the Overworld near decayed chunks or at night.")
                    .define("enableOverworldVoidManSpawns", true);
            overworldStalkerCooldownSeconds = builder
                    .comment("Minimum seconds between Overworld stalker spawn attempts.")
                    .defineInRange("overworldStalkerCooldownSeconds", 180, 15, 7200);
            voidManExtinguishesLights = builder
                    .comment("If true, Void Men snuff out nearby torches and lanterns.")
                    .define("voidManExtinguishesLights", true);
            builder.pop();
        }
    }

    public static class Client {
        public final ForgeConfigSpec.BooleanValue enableJumpscareOverlay;
        public final ForgeConfigSpec.BooleanValue enableCameraTremors;

        public Client(ForgeConfigSpec.Builder builder) {
            builder.push("horror_effects");
            enableJumpscareOverlay = builder
                    .comment("Show brief black-hole jumpscare flash when attacked or startled by a Void Man.")
                    .define("enableJumpscareOverlay", true);
            enableCameraTremors = builder
                    .comment("Shake the camera slightly when chunks collapse nearby or a Void Man screams.")
                    .define("enableCameraTremors", true);
            builder.pop();
        }
    }
}
