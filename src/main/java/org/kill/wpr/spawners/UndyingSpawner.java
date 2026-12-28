package org.kill.wpr.spawners;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;
import org.kill.wpr.entities.ModEntities;
import org.kill.wpr.entities.UndyingEntity;
import org.kill.wpr.util.SpawnUtil;

import java.util.List;
import java.util.Objects;

public class UndyingSpawner implements ServerTickEvents.EndWorldTick {
    private int tickCounter = 0;

    @Override
    public void onEndTick(ServerWorld world) {
        if (!Objects.equals(world.getRegistryKey().getValue(), Identifier.of("wpr", "infested"))) return;

        tickCounter++;
        if (tickCounter % 20 != 0) return;

        List<ServerPlayerEntity> players = world.getPlayers();
        if (players.isEmpty()) return;

        boolean entityExists = false;
        for (ServerPlayerEntity player : players) {
            Box hugeBox = new Box(-500, -500, -500, 500, 500, 500).offset(player.getBlockPos());
            List<UndyingEntity> existing = world.getEntitiesByClass(UndyingEntity.class, hugeBox, e -> true);
            if (!existing.isEmpty()) {
                entityExists = true;
                break;
            }
        }

        if (entityExists) return;

        ServerPlayerEntity targetPlayer = players.get(world.getRandom().nextBetween(0, players.size() - 1));
        Random random = world.getRandom();

        for (int i = 0; i < 30; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double distance = 10;

            int x = (int) (targetPlayer.getX() + Math.cos(angle) * distance);
            int z = (int) (targetPlayer.getZ() + Math.sin(angle) * distance);

            BlockPos safePos = SpawnUtil.findSafeSpot(world, x, 42, z, 5);

            if (safePos != null) {
                UndyingEntity entity = new UndyingEntity(ModEntities.UNDYING, world);
                entity.refreshPositionAndAngles(safePos.getX() + 0.5, safePos.getY(), safePos.getZ() + 0.5, 0, 0);
                entity.initialize(world, world.getLocalDifficulty(safePos), SpawnReason.EVENT, null);
                world.spawnEntity(entity);
                break;
            }
        }
    }
}