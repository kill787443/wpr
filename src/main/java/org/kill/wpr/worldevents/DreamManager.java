package org.kill.wpr.worldevents;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import org.kill.wpr.hallucination.Hallucination;
import org.kill.wpr.hallucination.HallucinationState;
import org.kill.wpr.insanity.SanityState;
import org.kill.wpr.worldgen.ModDimensions;

import java.util.*;

public class DreamManager {
    private static final Map<UUID, Integer> DREAMERS = new HashMap<>();
    private static final int DREAM_TICKS = 300; // 15 seconds

    public static boolean startDream(ServerPlayerEntity player) {
        if (Hallucination.enter(player, 0, ModDimensions.FOREST)) {DREAMERS.put(player.getUuid(), DREAM_TICKS); return true;} else {return false;}
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            List<UUID> finished = new ArrayList<>();

            for (UUID key : DREAMERS.keySet()) {
                 int ticksLeft = DREAMERS.get(key);

                 if (ticksLeft == 0) {finished.add(key); continue;}

                 ticksLeft--;
                 DREAMERS.put(key, ticksLeft);
            }

            for (UUID uuid : finished) {
                ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);
                if (player != null) {wake(player);} else DREAMERS.remove(uuid);
            }
        });

        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayerEntity player
                    && player.getWorld().getRegistryKey().equals(ModDimensions.FOREST)
                    && HallucinationState.get(player.getServer()).has(player.getUuid())) {
                SanityState state = SanityState.get(player.getServer());

                state.add(player.getUuid(), 1000);
                wake(player);
                return false;
            }
            return true;
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.player;
            if (player.getWorld().getRegistryKey().equals(ModDimensions.FOREST)
                    && HallucinationState.get(server).has(player.getUuid())) {
                DREAMERS.put(player.getUuid(), DREAM_TICKS);
            }
        });
    }

    private static void wake(ServerPlayerEntity player) {
        DREAMERS.remove(player.getUuid());
        Hallucination.exit(player);
        player.getServer().getOverworld().setTimeOfDay(1000);
    }
}