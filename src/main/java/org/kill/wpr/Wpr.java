package org.kill.wpr;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import org.kill.wpr.blocks.ModBlocks;
import org.kill.wpr.worldgen.DestinationLoader;
import org.kill.wpr.worldgen.GeneratorLoader;
import org.kill.wpr.worldgen.WorldGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.block.LightBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Wpr implements ModInitializer {

    @Override
    public void onInitialize() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new GeneratorLoader());
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new DestinationLoader());
        Registry.register(Registries.CHUNK_GENERATOR, Identifier.of("wpr", "never"), WorldGenerator.CODEC);
        ModBlocks.init();

        Map<UUID, BlockPos> playerLightBlocks = new HashMap<>();

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (world.getRegistryKey().getValue().equals(Identifier.of("wpr", "infested"))) {
                for (PlayerEntity player : world.getPlayers()) {
                    BlockPos currentPos = player.getBlockPos().up();
                    BlockPos oldPos = playerLightBlocks.get(player.getUuid());

                    if (!currentPos.equals(oldPos)) {
                        if (oldPos != null && world.getBlockState(oldPos).isOf(Blocks.LIGHT)) {
                            world.setBlockState(oldPos, Blocks.AIR.getDefaultState(), net.minecraft.block.Block.NOTIFY_ALL);
                        }

                        world.setBlockState(currentPos, Blocks.LIGHT.getDefaultState().with(LightBlock.LEVEL_15, 15), net.minecraft.block.Block.NOTIFY_ALL);

                        playerLightBlocks.put(player.getUuid(), currentPos);
                    }
                }
            }
        });
    }
}