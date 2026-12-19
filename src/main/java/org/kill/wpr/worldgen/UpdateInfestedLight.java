package org.kill.wpr.worldgen;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LightBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class UpdateInfestedLight implements ServerTickEvents.EndWorldTick {

    private static final Identifier INFESTED = Identifier.of("wpr", "infested");

    private final Map<UUID, BlockPos> playerLightBlocks = new HashMap<>();

    @Override
    public void onEndTick(ServerWorld world) {
        if (!world.getRegistryKey().getValue().equals(INFESTED)) {
            return;
        }

        Set<UUID> present = world.getPlayers().stream()
                .map(PlayerEntity::getUuid)
                .collect(Collectors.toSet());

        playerLightBlocks.entrySet().removeIf(entry -> {
            if (present.contains(entry.getKey())) {
                return false;
            }
            boolean shared = playerLightBlocks.entrySet().stream()
                    .anyMatch(other -> !other.getKey().equals(entry.getKey())
                            && other.getValue().equals(entry.getValue())
                            && present.contains(other.getKey()));
            if (!shared) {
                removeLight(world, entry.getValue());
            }
            return true;
        });

        for (PlayerEntity player : world.getPlayers()) {
            BlockPos targetPos = findTargetPos(world, player);
            BlockPos oldPos = playerLightBlocks.get(player.getUuid());

            boolean unchanged = targetPos == null ? oldPos == null : targetPos.equals(oldPos);
            if (unchanged) {
                if (targetPos != null && !world.getBlockState(targetPos).isOf(Blocks.LIGHT)
                        && world.getBlockState(targetPos).isAir()) {
                    placeLight(world, targetPos);
                }
                continue;
            }

            if (oldPos != null && !isSharedWithOther(oldPos, player.getUuid())) {
                removeLight(world, oldPos);
            }

            if (targetPos != null) {
                placeLight(world, targetPos);
                playerLightBlocks.put(player.getUuid(), targetPos);
            } else {
                playerLightBlocks.remove(player.getUuid());
            }
        }
    }

    private boolean isSharedWithOther(BlockPos pos, UUID self) {
        return playerLightBlocks.entrySet().stream()
                .anyMatch(entry -> !entry.getKey().equals(self)
                        && entry.getValue().equals(pos));
    }

    private BlockPos findTargetPos(ServerWorld world, PlayerEntity player) {
        BlockPos headPos = player.getBlockPos().up(2);
        if (isFree(world, headPos)) {
            return headPos;
        }
        BlockPos chestPos = player.getBlockPos().up();
        if (isFree(world, chestPos)) {
            return chestPos;
        }
        return null;
    }

    private boolean isFree(ServerWorld world, BlockPos pos) {
        var state = world.getBlockState(pos);
        return state.isAir() || state.isOf(Blocks.LIGHT);
    }

    private void placeLight(ServerWorld world, BlockPos pos) {
        world.setBlockState(pos,
                Blocks.LIGHT.getDefaultState().with(LightBlock.LEVEL_15, 15),
                Block.NOTIFY_ALL);
    }

    private void removeLight(ServerWorld world, BlockPos pos) {
        if (world.getBlockState(pos).isOf(Blocks.LIGHT)) {
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
        }
    }
}