package org.kill.wpr.insanity;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import org.kill.wpr.loaders.Rate;
import org.kill.wpr.loaders.RateLoader;

import java.util.Optional;

public class SanityTicker {

    static int counter;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            counter++;
            if (counter % 120 != 0) {return;}

            SanityState state = SanityState.get(server);

            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {

                Optional<Rate> dim = RateLoader.RATES.stream()
                        .filter(d -> d.dimension().equals(player.getWorld().getRegistryKey().getValue()))
                        .findFirst();

                if (dim.isEmpty()) {continue;}

                state.add(player.getUuid(), dim.get().rate() / 10);
            }
        });
    }
}
