package org.kill.wpr.entities;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;

import java.util.List;

public class UndyingSpawner implements ServerTickEvents.EndWorldTick {
    private int tickCounter = 0;

    @Override
    public void onEndTick(ServerWorld world) {
        tickCounter++;
        if (tickCounter % 200 != 0) return;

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

        for (int i = 0; i < 10; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double distance = 80 + random.nextDouble() * 40;

            int x = (int) (targetPlayer.getX() + Math.cos(angle) * distance);
            int z = (int) (targetPlayer.getZ() + Math.sin(angle) * distance);

            BlockPos groundPos = world.getTopPosition(Heightmap.Type.WORLD_SURFACE, new BlockPos(x, 0, z));
            BlockPos spawnPos = groundPos.up();

            if (world.getBlockState(spawnPos).isAir() && world.getBlockState(spawnPos.up()).isAir()) {
                UndyingEntity entity = new UndyingEntity(ModEntities.UNDYING, world);
                entity.refreshPositionAndAngles(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, 0, 0);
                world.spawnEntity(entity);
                break;
            }
        }
    }
}