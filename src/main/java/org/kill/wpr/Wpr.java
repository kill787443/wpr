package org.kill.wpr;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.ResourceType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.kill.wpr.blocks.ModBlocks;
import org.kill.wpr.entities.ModEntities;
import org.kill.wpr.entities.UndyingSpawner;
import org.kill.wpr.sounds.ModSounds;
import org.kill.wpr.util.SleepTeleporter;
import org.kill.wpr.worldgen.DestinationLoader;
import org.kill.wpr.worldgen.GeneratorLoader;
import org.kill.wpr.worldgen.ModDimensions;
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
    private static final Identifier SPEED_ID = Identifier.of("wpr", "speed");

    private static void updateSpeed(ServerPlayerEntity player) {
        EntityAttributeInstance speedAttr = player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (speedAttr == null) return;

        if (player.getWorld().getRegistryKey() == ModDimensions.INFESTED) {
            speedAttr.overwritePersistentModifier(new EntityAttributeModifier(
                    SPEED_ID,
                    0.3,
                    EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE
            ));
        } else {
            speedAttr.removeModifier(SPEED_ID);
        }
    }

    @Override
    public void onInitialize() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new GeneratorLoader());
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new DestinationLoader());
        Registry.register(Registries.CHUNK_GENERATOR, Identifier.of("wpr", "never"), WorldGenerator.CODEC);
        ModBlocks.init();
        ModEntities.init();
        SleepTeleporter.register();
        ModSounds.init();

        ServerTickEvents.END_WORLD_TICK.register(new UndyingSpawner());

        Map<UUID, BlockPos> playerLightBlocks = new HashMap<>();

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            updateSpeed(handler.player);
        });

        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
            updateSpeed(player);
        });

        ServerTickEvents.END_WORLD_TICK.register(world -> {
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
        });
    }
}