package com.thevoidmen.mod.world.dimension;

import com.thevoidmen.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class VoidIslandHelper {

    public static int findOrCreateLandingY(ServerLevel voidLevel, int centerX, int centerZ) {
        int foundTop = findSolidSurfaceY(voidLevel, centerX, centerZ);
        if (foundTop != Integer.MIN_VALUE) {
            return foundTop + 2;
        }

        int platformY = 92;
        generateFloatingIsland(voidLevel, centerX, platformY, centerZ);
        return platformY + 2;
    }

    public static int findSolidSurfaceY(ServerLevel level, int x, int z) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(x, 150, z);
        for (int y = 150; y >= 40; y--) {
            cursor.setY(y);
            BlockState state = level.getBlockState(cursor);
            if (state.blocksMotion() && level.isEmptyBlock(cursor.above()) && level.isEmptyBlock(cursor.above(2))) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    public static void generateFloatingIsland(ServerLevel level, int cx, int cy, int cz) {
        RandomSource random = level.random;
        int radius = 7;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                double edgeNoise = (random.nextDouble() - 0.5) * 1.6;
                if (dist > radius + edgeNoise) {
                    continue;
                }

                double normalized = Math.max(0.0, 1.0 - dist / (radius + 0.5));
                int depth = Math.max(1, (int) Math.round(normalized * 6.0 + random.nextInt(3)));

                BlockPos topPos = new BlockPos(cx + dx, cy, cz + dz);
                level.setBlock(topPos, ModBlocks.VOID_TURF.get().defaultBlockState(), 3);
                level.setBlock(topPos.above(), Blocks.AIR.defaultBlockState(), 3);
                level.setBlock(topPos.above(2), Blocks.AIR.defaultBlockState(), 3);

                for (int d = 1; d <= depth; d++) {
                    BlockPos below = topPos.below(d);
                    level.setBlock(below, ModBlocks.VOID_STONE.get().defaultBlockState(), 3);
                }

                if (dist > 2.8 && dist < radius - 0.5 && random.nextFloat() < 0.08F) {
                    level.setBlock(topPos.above(), ModBlocks.VOID_CRYSTAL.get().defaultBlockState(), 3);
                }

                if (depth >= 2 && random.nextFloat() < 0.22F) {
                    int tendrilLen = 1 + random.nextInt(4);
                    for (int t = 1; t <= tendrilLen; t++) {
                        BlockPos tendrilPos = topPos.below(depth + t);
                        if (level.isEmptyBlock(tendrilPos)) {
                            level.setBlock(tendrilPos, ModBlocks.VOID_TENDRIL.get().defaultBlockState(), 3);
                        }
                    }
                }
            }
        }
    }
}
