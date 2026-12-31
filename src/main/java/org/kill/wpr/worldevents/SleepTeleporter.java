package org.kill.wpr.worldevents;

import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.TeleportTarget;
import org.kill.wpr.dream.Dream;
import org.kill.wpr.dream.DreamManager;
import org.kill.wpr.hallucination.Hallucination;
import org.kill.wpr.insanity.SanityState;
import org.kill.wpr.util.SpawnUtil;
import org.kill.wpr.loaders.Destination;
import org.kill.wpr.loaders.DestinationLoader;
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


        MinecraftServer server = player.getServer();
        assert server != null;

        int insanity = SanityState.get(server).getInt(player.getUuid());
        double dreamChance = 0.01 + insanity * 0.00006;
        if (player.getRandom().nextDouble() < dreamChance) {
            player.wakeUp(true, true);
            if (player.getRandom().nextInt(6) != 5) {
                if (DreamManager.startDream(player, Dream.TRUTH)) return;
            }
        }

        if (player.getRandom().nextDouble() < dreamChance) {
            player.wakeUp(true, true);
            if (player.getRandom().nextInt(6) != 5) {
                if (DreamManager.startDream(player, Dream.SLEEP)) return;
            }
        }

        if (player.getRandom().nextDouble() < dreamChance) {
            player.wakeUp(true, true);
            if (player.getRandom().nextInt(6) != 5) {
                if (DreamManager.startDream(player, Dream.JUMP)) return;
            }
        }

        if (player.getRandom().nextDouble() < dreamChance) {
            player.wakeUp(true, true);
            if (player.getRandom().nextInt(6) != 5) {
                if (DreamManager.startDream(player, Dream.FOREST)) return;
            }
        }

        if (player.getWorld().getRandom().nextInt(10) != 0) return;

        player.wakeUp(true, true);

        ServerWorld destWorld;
        if (player.getRandom().nextInt(2) == 0) {
            destWorld = server.getWorld(ModDimensions.THREAD);
        } else {
            destWorld = server.getWorld(ModDimensions.GARDEN);
        }

        Optional<Destination> dest = DestinationLoader.DESTINATIONS.stream()
                .filter(d -> {
                    assert destWorld != null;
                    return d.dimension().equals(destWorld.getRegistryKey().getValue());
                })
                .findFirst();
        int targetY = dest.map(Destination::y).orElse(64);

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