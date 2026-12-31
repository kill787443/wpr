package org.kill.wpr.dream;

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
    private static final Map<UUID, Session> DREAMERS = new HashMap<>();
    private record Session(Dream dream, int ticksLeft) {}

    public static boolean startDream(ServerPlayerEntity player, Dream dream) {
        if (Hallucination.enter(player, 0, dream.dimension)) {
            DREAMERS.put(player.getUuid(), new Session(dream, dream.durationTicks));
            return true;
        }
        return false;
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            List<UUID> finished = new ArrayList<>();

            for (UUID key : DREAMERS.keySet()) {
                Session session = DREAMERS.get(key);
                if (session.dream().durationTicks == -1) continue;
                if (session.ticksLeft() == 0) { finished.add(key); continue; }
                DREAMERS.put(key, new Session(session.dream(), session.ticksLeft() - 1));
            }

            for (UUID uuid : finished) {
                ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);
                if (player != null) {wake(player);} else DREAMERS.remove(uuid);
            }
        });

        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayerEntity player
                    && DREAMERS.containsKey(player.getUuid())
                    && HallucinationState.get(player.getServer()).has(player.getUuid())) {
                SanityState.get(player.getServer()).add(player.getUuid(), 1000);
                wake(player);
                return false;
            }
            return true;
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.player;
            for (Dream dream : Dream.values()) {
                if (player.getWorld().getRegistryKey().equals(dream.dimension)
                        && HallucinationState.get(server).has(player.getUuid())) {
                    DREAMERS.put(player.getUuid(), new Session(dream, dream.durationTicks));
                }
            }
        });
    }

    private static void wake(ServerPlayerEntity player) {
        DREAMERS.remove(player.getUuid());
        Hallucination.exit(player);
    }
}