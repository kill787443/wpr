package org.kill.wpr.spawners;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import org.kill.wpr.entities.ModEntities;
import org.kill.wpr.entities.OpticStalkEntity;
import org.kill.wpr.insanity.SanityState;
import org.kill.wpr.util.SpawnUtil;

import java.util.List;

public class OpticStalkSpawner implements ServerTickEvents.EndWorldTick {
    private int tickCounter = 0;

    @Override
    public void onEndTick(ServerWorld world) {
        // if some dimensions work bad with this
        // ill just make a blacklist later

        /*final Set<Identifier> ALLOWED = Set.of(
                Identifier.of("minecraft", "overworld"),
                Identifier.of("wpr", "nostalgia"),
                Identifier.of("wpr", "raised")
        );
        if (!ALLOWED.contains(world.getRegistryKey().getValue())) return; */

        tickCounter++;
        if (tickCounter % 160 != 0) return;

        List<ServerPlayerEntity> players = world.getPlayers();
        if (players.isEmpty()) return;

        boolean entityExists = false;
        for (ServerPlayerEntity player : players) {
            Box hugeBox = new Box(-100, -100, -100, 100, 100, 100).offset(player.getBlockPos());
            List<OpticStalkEntity> existing = world.getEntitiesByClass(OpticStalkEntity.class, hugeBox, e -> true);
            if (!existing.isEmpty()) {
                entityExists = true;
                break;
            }
        }

        if (entityExists) return;

        ServerPlayerEntity targetPlayer = players.get(world.getRandom().nextBetween(0, players.size() - 1));
        Random random = world.getRandom();

        int insanity = SanityState.get(world.getServer()).getInt(targetPlayer.getUuid());
        if (insanity <= 1500) return;

        double chance = (insanity - 1500) / 8500.0 * 0.1;
        if (targetPlayer.getRandom().nextDouble() >= chance) return;

        for (int i = 0; i < 30; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double distance = 50;

            int x = (int) (targetPlayer.getX() + Math.cos(angle) * distance);
            int z = (int) (targetPlayer.getZ() + Math.sin(angle) * distance);

            int targetY = world.getRegistryKey().getValue().getNamespace().equals("minecraft")
                    ? world.getTopY(Heightmap.Type.WORLD_SURFACE, x, z)
                    : targetPlayer.getBlockY();

            BlockPos safePos = SpawnUtil.findSafeSpot(world, x, targetY, z, 5);

            if (safePos != null) {
                OpticStalkEntity entity = new OpticStalkEntity(ModEntities.OPTICSTALK, world);
                entity.refreshPositionAndAngles(safePos.getX() + 0.5, safePos.getY(), safePos.getZ() + 0.5, 0, 0);
                entity.initialize(world, world.getLocalDifficulty(safePos), SpawnReason.EVENT, null);
                world.spawnEntity(entity);
                break;
            }
        }
    }
}