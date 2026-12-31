package org.kill.wpr;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import org.kill.wpr.blocks.ModBlocks;
import org.kill.wpr.dream.DreamManager;
import org.kill.wpr.dream.ExitTp;
import org.kill.wpr.entities.*;
import org.kill.wpr.loaders.RateLoader;
import org.kill.wpr.insanity.SanityTicker;
import org.kill.wpr.locks.JumpInteractionLock;
import org.kill.wpr.network.payloads.WindowEffectsPayload;
import org.kill.wpr.sounds.ModSounds;
import org.kill.wpr.spawners.FloralSpawner;
import org.kill.wpr.spawners.OpticStalkSpawner;
import org.kill.wpr.spawners.UndyingSpawner;
import org.kill.wpr.spawners.UntellingSpawner;
import org.kill.wpr.util.UpdateInfestedLight;
import org.kill.wpr.util.UpdateInfestedSpeed;
import org.kill.wpr.worldevents.*;
import org.kill.wpr.loaders.DestinationLoader;
import org.kill.wpr.loaders.GeneratorLoader;
import org.kill.wpr.worldgen.WorldGenerator;

import static net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE;

public class Wpr implements ModInitializer {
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
        ServerTickEvents.END_WORLD_TICK.register(new UntellingSpawner());
        ServerTickEvents.END_WORLD_TICK.register(new UpdateInfestedLight());
        ServerTickEvents.END_WORLD_TICK.register(new JumpEvent());
        SanityTicker.register();
        JumpInteractionLock.register();
        ALLOW_DAMAGE.register(new FallTp());
        ALLOW_DAMAGE.register(new ExitTp());
        WprCommand.register();
        DreamManager.register();
        UpdateInfestedSpeed.register();
        PayloadTypeRegistry.playS2C().register(WindowEffectsPayload.ID, WindowEffectsPayload.CODEC);
    }
}