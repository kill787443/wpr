package org.kill.wpr.util;

import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.TeleportTarget;
import net.minecraft.world.World;
import org.kill.wpr.worldgen.Destination;
import org.kill.wpr.worldgen.DestinationLoader;
import org.kill.wpr.worldgen.ModDimensions;

import java.util.Optional;

public class SleepTeleporter { ;
    public static void register() {
        EntitySleepEvents.START_SLEEPING.register(SleepTeleporter::onSleep);
    }

    private static void onSleep(LivingEntity entity, BlockPos sleepingPos) {
        if (!(entity instanceof ServerPlayerEntity player)) return;
        if (player.getWorld().isClient) return;
        if (player.getWorld().getRegistryKey().getValue().equals(ModDimensions.NOSTALGIA.getValue())) return;
        if (player.getWorld().getRandom().nextInt(10) != 0) return;

        ServerWorld destWorld = player.getServer().getWorld(ModDimensions.NOSTALGIA);
        if (destWorld == null) return;

        Optional<Destination> dest = DestinationLoader.DESTINATIONS.stream()
                .filter(d -> d.dimension().equals(ModDimensions.NOSTALGIA.getValue()))
                .findFirst();
        int targetY = dest.isPresent() ? dest.get().y() : 64;

        int startX = (int) player.getX();
        int startZ = (int) player.getZ();
        BlockPos safe = SpawnUtil.findSafeSpot(destWorld, startX, targetY, startZ, 10);
        BlockPos finalPos = safe != null ? safe : new BlockPos(startX, targetY, startZ);

        player.teleportTo(new TeleportTarget(
                destWorld,
                Vec3d.ofBottomCenter(finalPos),
                Vec3d.ZERO,
                player.getYaw(),
                player.getPitch(),
                TeleportTarget.NO_OP
        ));
    }
}