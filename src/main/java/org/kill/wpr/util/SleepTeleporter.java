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

import java.util.Optional;

public class SleepTeleporter {
    private static final Identifier TARGET_DIM = Identifier.of("wpr", "infested");
    private static final RegistryKey<World> TARGET_KEY = RegistryKey.of(RegistryKeys.WORLD, TARGET_DIM);

    public static void register() {
        EntitySleepEvents.START_SLEEPING.register(SleepTeleporter::onSleep);
    }

    private static void onSleep(LivingEntity entity, BlockPos sleepingPos) {
        if (!(entity instanceof ServerPlayerEntity player)) return;
        if (player.getWorld().isClient) return;
        if (player.getWorld().getRegistryKey().getValue().equals(TARGET_DIM)) return;
        if (player.getWorld().getRandom().nextInt(10) != 0) return;

        ServerWorld destWorld = player.getServer().getWorld(TARGET_KEY);
        if (destWorld == null) return;

        Optional<Destination> dest = DestinationLoader.DESTINATIONS.stream()
                .filter(d -> d.dimension().equals(TARGET_DIM))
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