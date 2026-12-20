package org.kill.wpr;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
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
import org.kill.wpr.entities.FloralSpawner;
import org.kill.wpr.entities.ModEntities;
import org.kill.wpr.entities.OpticStalkSpawner;
import org.kill.wpr.entities.UndyingSpawner;
import org.kill.wpr.insanity.SanityTicker;
import org.kill.wpr.insanity.RateLoader;
import org.kill.wpr.locks.JumpInteractionLock;
import org.kill.wpr.sounds.ModSounds;
import org.kill.wpr.worldevents.DreamManager;
import org.kill.wpr.worldevents.FallTp;
import org.kill.wpr.worldevents.JumpEvent;
import org.kill.wpr.worldevents.SleepTeleporter;
import org.kill.wpr.worldgen.*;

import static net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE;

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
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new RateLoader());

        Registry.register(Registries.CHUNK_GENERATOR, Identifier.of("wpr", "never"), WorldGenerator.CODEC);

        ModBlocks.init();
        ModEntities.init();
        SleepTeleporter.register();
        ModSounds.init();

        ServerTickEvents.END_WORLD_TICK.register(new UndyingSpawner());
        ServerTickEvents.END_WORLD_TICK.register(new FloralSpawner());
        ServerTickEvents.END_WORLD_TICK.register(new OpticStalkSpawner());
        ServerTickEvents.END_WORLD_TICK.register(new UpdateInfestedLight());
        ServerTickEvents.END_WORLD_TICK.register(new JumpEvent());
        SanityTicker.register();

        JumpInteractionLock.register();

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            updateSpeed(handler.player);
        });

        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
            updateSpeed(player);
        });

        ALLOW_DAMAGE.register(new FallTp());

        WprCommand.register();

        DreamManager.register();

    }
}