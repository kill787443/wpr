package org.kill.wpr.worldgen;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.block.LightBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class UpdateInfestedLight implements ServerTickEvents.EndWorldTick {

    Map<UUID, BlockPos> playerLightBlocks = new HashMap<>();

    @Override
    public void onEndTick(ServerWorld world) {
        if (world.getRegistryKey().getValue().equals(Identifier.of("wpr", "infested"))) {
            for (PlayerEntity player : world.getPlayers()) {
                BlockPos oldPos = playerLightBlocks.get(player.getUuid());

                if (oldPos != null && world.getBlockState(oldPos).isOf(Blocks.LIGHT)) {
                    world.setBlockState(oldPos, Blocks.AIR.getDefaultState(), net.minecraft.block.Block.NOTIFY_ALL);
                }

                BlockPos headPos = player.getBlockPos().up(2);
                BlockPos chestPos = player.getBlockPos().up();

                BlockPos targetPos = null;

                if (world.getBlockState(headPos).isAir()) {
                    targetPos = headPos;
                } else if (world.getBlockState(chestPos).isAir()) {
                    targetPos = chestPos;
                }

                if (targetPos != null) {
                    world.setBlockState(targetPos, Blocks.LIGHT.getDefaultState().with(LightBlock.LEVEL_15, 15), net.minecraft.block.Block.NOTIFY_ALL);
                    playerLightBlocks.put(player.getUuid(), targetPos);
                } else {
                    playerLightBlocks.remove(player.getUuid());
                }
            }
        }
    }
}
