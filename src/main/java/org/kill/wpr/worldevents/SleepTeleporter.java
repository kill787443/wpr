package org.kill.wpr.worldevents;

import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.TeleportTarget;
import org.kill.wpr.util.SpawnUtil;
import org.kill.wpr.worldgen.Destination;
import org.kill.wpr.insanity.RateLoader;
import org.kill.wpr.worldgen.DestinationLoader;
import org.kill.wpr.worldgen.ModDimensions;

import java.util.Optional;

public class SleepTeleporter {
    public static void register() {
        EntitySleepEvents.START_SLEEPING.register(SleepTeleporter::onSleep);
    }

    private static void onSleep(LivingEntity entity, BlockPos sleepingPos) {
        if (!(entity instanceof ServerPlayerEntity player)) return;
        if (player.getWorld().isClient) return;
        if (!player.getWorld().getRegistryKey().getValue().equals(ServerWorld.OVERWORLD.getValue())) return;
        if (player.getWorld().getRandom().nextInt(10) != 0) return;

        var ref = new Object() {
            ServerWorld destWorld;

            {
                MinecraftServer server = player.getServer();
                assert server != null;
                destWorld = server.getWorld(ModDimensions.GARDEN);
            }
        };

        if (player.getRandom().nextInt(1) == 0) {
            MinecraftServer server = player.getServer();
            assert server != null;
            ref.destWorld = server.getWorld(ModDimensions.THREAD);}
        if (ref.destWorld == null) return;

        Optional<Destination> dest = DestinationLoader.DESTINATIONS.stream()
                .filter(d -> d.dimension().equals(ref.destWorld.getRegistryKey().getValue()))
                .findFirst();
        int targetY = dest.map(Destination::y).orElse(64);

        int startX = (int) player.getX();
        int startZ = (int) player.getZ();
        BlockPos safe = SpawnUtil.findSafeSpot(ref.destWorld, startX, targetY, startZ, 10);
        BlockPos finalPos = safe != null ? safe : new BlockPos(startX, targetY, startZ);

        player.teleportTo(new TeleportTarget(
                ref.destWorld,
                Vec3d.ofBottomCenter(finalPos),
                Vec3d.ZERO,
                player.getYaw(),
                player.getPitch(),
                TeleportTarget.NO_OP
        ));
    }
}