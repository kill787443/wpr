package org.kill.wpr.util;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class SpawnUtil {

    public static BlockPos findSafeSpot(ServerWorld world, int startX, int targetY, int startZ, int maxRadius) {
        BlockPos safePos = null;

        for (int r = 0; r <= maxRadius; r++) {
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    if (Math.abs(x) == r || Math.abs(z) == r) {
                        BlockPos checkPos = new BlockPos(startX + x, targetY, startZ + z);
                        boolean feetAir = world.getBlockState(checkPos).isAir();
                        boolean headAir = world.getBlockState(checkPos.up()).isAir();

                        if (feetAir && headAir) {
                            safePos = checkPos;
                            break;
                        }
                    }
                }
                if (safePos != null) break;
            }
            if (safePos != null) break;
        }

        return safePos;
    }
}