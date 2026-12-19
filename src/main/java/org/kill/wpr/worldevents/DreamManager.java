package org.kill.wpr.worldevents;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import org.kill.wpr.hallucination.Hallucination;
import org.kill.wpr.worldgen.ModDimensions;

import java.util.*;

public class DreamManager {
    private static final Map<UUID, Integer> DREAMERS = new HashMap<>();
    private static final int DREAM_TICKS = 300; // 15 seconds

    public static boolean startDream(ServerPlayerEntity player) {
        if (Hallucination.enter(player, 0, ModDimensions.FOREST)) {DREAMERS.put(player.getUuid(), 300); return true;} else {return false;}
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
                if (player != null) {wake(player);}
                DREAMERS.remove(uuid);
            }
        });
    }

    private static void wake(ServerPlayerEntity player) {
        Hallucination.exit(player);
        player.getServer().getOverworld().setTimeOfDay(1000);
    }
}